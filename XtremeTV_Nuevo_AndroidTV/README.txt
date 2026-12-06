XTREME TV NUEVO - PROYECTO ANDROID TV

Qué incluye:
- Proyecto Android Studio en Kotlin.
- Interfaz horizontal compatible con control remoto (D-pad).
- Categoría y nombres de canales importados desde TB.json.
- Reproductor ExoPlayer/Media3 para URLs HLS (.m3u8) y DASH (.mpd) autorizadas.
- La app NO importa ni almacena campos drm_license_url, headers ni URLs protegidas del archivo.
- La categoría ADULTOS / XXX se excluye.

Importante:
Este ZIP contiene el CÓDIGO FUENTE del proyecto, no un APK ya compilado.
Para compilar:
1. Instalá Android Studio.
2. Abrí la carpeta XtremeTV_Nuevo.
3. Esperá a que Gradle sincronice y descargue dependencias.
4. Conectá un dispositivo Android TV o elegí Build > Build APK(s).
5. El APK se genera en app/build/outputs/apk/debug/app-debug.apk

Requisitos:
- Android Studio reciente.
- JDK 17.
- Android TV / Android 6.0 o superior (API 23+).

Uso:
1. Abrí la app.
2. Elegí IMPORTAR TB.json.
3. Seleccioná tu archivo.
4. Los nombres y categorías se cargan en pantalla.
5. Elegí un canal e ingresá una URL propia/autorizada para reproducir.

Limitación:
No se implementa DRM ni se extraen claves, tokens o credenciales. Para contenido protegido necesitás integración oficial con el proveedor y licencias válidas.


COMPILACION EN GITHUB (SIN ANDROID STUDIO):
1. Creá un repositorio nuevo en GitHub.
2. Descomprimí este ZIP en tu PC.
3. Subí TODOS los archivos y carpetas del proyecto al repositorio (incluida la carpeta oculta .github).
4. Entrá en la pestaña Actions del repositorio.
5. Abrí "Compilar APK Android TV" y esperá a que termine en verde.
6. Entrá al resultado de la ejecución y descargá el artefacto "XtremeTV-AndroidTV-APK".
7. Descomprimí el artefacto: adentro está app-debug.apk.

Si subís el ZIP como un único archivo al repositorio, GitHub no ejecutará el flujo: primero tenés que descomprimirlo y subir el contenido.
