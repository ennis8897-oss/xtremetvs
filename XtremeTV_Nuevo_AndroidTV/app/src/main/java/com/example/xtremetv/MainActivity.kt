package com.example.xtremetv

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.setPadding
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.json.JSONArray

data class Channel(val category: String, val name: String, val icon: String?)

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var list: LinearLayout
    private var player: ExoPlayer? = null
    private var playerView: PlayerView? = null
    private val channels = mutableListOf<Channel>()

    private val importFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) loadJson(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildHome()
    }

    private fun buildHome() {
        stopPlayer()
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28)
            setBackgroundColor(0xFF090D18.toInt())
        }
        val title = TextView(this).apply {
            text = "XTREME TV"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(8)
        }
        val subtitle = TextView(this).apply {
            text = "Tu reproductor de listas"
            textSize = 15f
            setTextColor(0xFF9AAAC4.toInt())
            setPadding(8)
        }
        val import = Button(this).apply {
            text = "IMPORTAR TB.json"
            setOnClickListener { importFile.launch(arrayOf("application/json", "text/*", "application/octet-stream")) }
        }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(list) }
        root.addView(title)
        root.addView(subtitle)
        root.addView(import)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        renderChannels()
    }

    private fun loadJson(uri: Uri) {
        try {
            contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                val array = JSONArray(reader.readText())
                channels.clear()
                for (i in 0 until array.length()) {
                    val categoryObj = array.optJSONObject(i) ?: continue
                    val category = categoryObj.optString("name", "OTROS")
                    // La categoría para adultos se excluye por seguridad.
                    if (category.contains("ADULT", ignoreCase = true) ||
                        category.contains("XXX", ignoreCase = true)) continue
                    val entries = categoryObj.optJSONArray("lista") ?: continue
                    for (j in 0 until entries.length()) {
                        val item = entries.optJSONObject(j) ?: continue
                        // Solo importamos el catálogo visual: no copiamos URI, datos DRM ni headers.
                        val name = item.optString("name", "").trim()
                        if (name.isNotEmpty()) {
                            channels.add(Channel(category, name, item.optString("icon").takeIf { it.isNotBlank() }))
                        }
                    }
                }
            }
            renderChannels()
            Toast.makeText(this, "Canales importados: ${channels.size}. Agregá tus URLs autorizadas para reproducir.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo leer el JSON: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun renderChannels() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        if (channels.isEmpty()) {
            val hint = TextView(this).apply {
                text = "Importá tu archivo TB.json para cargar categorías y nombres de canales.\\n\\nPor seguridad, la app no importa credenciales, datos DRM ni enlaces protegidos."
                textSize = 17f
                setTextColor(0xFFCAD5E6.toInt())
                setPadding(16)
            }
            list.addView(hint)
            return
        }
        var currentCategory = ""
        channels.forEach { channel ->
            if (channel.category != currentCategory) {
                currentCategory = channel.category
                val header = TextView(this).apply {
                    text = currentCategory
                    textSize = 19f
                    setTextColor(0xFF56C7FF.toInt())
                    setPadding(12, 24, 12, 8)
                }
                list.addView(header)
            }
            val button = Button(this).apply {
                text = channel.name + "   ·   CONFIGURAR URL"
                textSize = 15f
                isFocusable = true
                setOnClickListener { askForUrl(channel) }
            }
            list.addView(button, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
    }

    private fun askForUrl(channel: Channel) {
        val input = EditText(this).apply {
            hint = "https://servidor/stream.m3u8"
            setSingleLine(true)
            setTextColor(0xFFFFFFFF.toInt())
        }
        AlertDialog.Builder(this)
            .setTitle(channel.name)
            .setMessage("Ingresá una URL de streaming que tengas autorización para reproducir (HLS .m3u8 o DASH .mpd). No se admiten claves ni saltos de DRM.")
            .setView(input)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Reproducir") { _, _ ->
                val url = input.text.toString().trim()
                if (url.startsWith("https://") || url.startsWith("http://")) play(url, channel.name)
                else Toast.makeText(this, "Ingresá una URL válida", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun play(url: String, channelName: String) {
        stopPlayer()
        val frame = FrameLayout(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        val exo = ExoPlayer.Builder(this).build()
        player = exo
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
        val pv = PlayerView(this).apply {
            useController = true
            this.player = exo
        }
        playerView = pv
        frame.addView(pv, FrameLayout.LayoutParams(-1, -1))
        val back = Button(this).apply {
            text = "VOLVER"
            setOnClickListener { buildHome() }
        }
        frame.addView(back, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START))
        setContentView(frame)
        title = channelName
    }

    private fun stopPlayer() {
        player?.release()
        player = null
        playerView = null
    }

    override fun onStop() {
        super.onStop()
        stopPlayer()
    }

    override fun onDestroy() {
        stopPlayer()
        super.onDestroy()
    }
}
