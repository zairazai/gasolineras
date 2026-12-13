App Android de Gasolineras

La app está hecha en Kotlin con Jetpack Compose y funciona desde Android 7.0.


Cómo abrirla

1. Abrir Android Studio, ir a File > Open y elegir esta carpeta.
2. Esperar a que termine de sincronizar.
3. Elegir un emulador o conectar el teléfono y darle a Run.

Para probar en el emulador con una ubicación de Los Mochis se puede usar 25.7930, -108.9945
(en Extended controls > Location).


Dirección del backend

La dirección de la API está en el archivo gradle.properties, en la línea apiUrl.
Si se cambia esa dirección hay que volver a generar el APK.


Cómo generar el APK

En Android Studio: Build > Generate App Bundles or APKs > Generate APKs.
El archivo queda en app/build/outputs/apk/debug/


Cómo está organizado el código (app/src/main/java/com/example/gasolineras)

- data: los modelos, las rutas de la API con Retrofit, el repositorio y las preferencias.
- presentation: las pantallas y el ViewModel.
- components: el mapa, los marcadores, el logo de cada marca y el botón de Street View.
- ui/theme: los colores de la app.


Librerías que usamos

- Jetpack Compose y Material 3, para la interfaz.
- Navigation Compose, para cambiar de pantalla (práctica 01).
- Retrofit con Gson, para conectarse a la API (práctica 12).
- Coil, para cargar los logos (práctica 09).
- osmdroid, para el mapa (práctica 14). Las imágenes del mapa son de OpenTopoMap.
- JUnit, para las pruebas.

Street View se abre en la app de Google Maps con su enlace oficial, así que no se necesita ninguna clave de Google.


Permisos

La app pide internet y ubicación. Si no se da permiso de ubicación, igual funciona: solo hay que tocar el mapa.
