# App Android de Gasolineras

Aplicación nativa en Kotlin con Jetpack Compose. Funciona desde Android 7.0 (API 24).

## Abrirla en Android Studio

1. Encender el backend en la PC (ver [su README](../backend/README.md)).
2. Copiar esta carpeta `android` a una ruta corta, por ejemplo `AndroidStudioProjects/Gasolineras`. Las rutas muy largas pueden dar errores de compilación en Windows.
3. En Android Studio: **File > Open** y elegir esa carpeta. Esperar a que termine la sincronización.
4. Elegir un emulador y presionar **Run**.

En el emulador, la ubicación se cambia en **Extended controls > Location**. Para la demostración: 25.7930, -108.9945.

## Dirección del backend

Está en `gradle.properties`:

```
apiUrl=http://10.0.2.2:8090/
```

`10.0.2.2` es la PC vista desde el emulador, así que **este valor no sirve en un teléfono**. Al publicar el backend se cambia por su dirección `https://.../` (con la diagonal final) y se vuelve a generar el APK.

## Generar el APK

Menú **Build** de Android Studio, opción para generar APK. También desde la terminal, en esta carpeta: `./gradlew assembleDebug`. Queda en `app/build/outputs/apk/debug/`.

Es un APK de depuración: se puede instalar directamente, pero no sirve para Google Play.

## Carpetas

En `app/src/main/java/com/example/gasolineras/`:

| Carpeta | Contenido |
|---|---|
| `data/` | Modelos, rutas de la API, repositorio y preferencias |
| `presentation/` | Pantallas y `GasolinerasViewModel` |
| `components/` | Mapa, marcadores, logos y Street View |
| `ui/theme/` | Colores |

## Librerías

| Librería | Versión | Para qué | Práctica |
|---|---|---|---|
| Jetpack Compose (BOM) y Material 3 | 2026.02.01 | Interfaz | Varias |
| Material Icons Extended | 1.6.0 | Iconos | Varias |
| Navigation Compose | 2.9.5 | Cambiar de pantalla | 01 y 12 |
| Retrofit y conversor Gson | 2.9.0 | Consumir la API | 12 |
| Coil | 2.5.0 | Cargar logos e imágenes | 09 |
| osmdroid | 6.1.18 | Mapa, con imágenes de OpenTopoMap | 14 |
| Activity Compose, Core KTX, Lifecycle | 1.13.0, 1.19.1, 2.11.1 | Base de Android | Varias |
| JUnit | 4.13.2 | Pruebas | |

El mapa no necesita clave de Google. **Ver en Street View** abre el lugar en Google Maps o en el navegador.

## Permisos

Internet y ubicación. Si se niega la ubicación, la app sigue funcionando: basta con tocar el mapa.
