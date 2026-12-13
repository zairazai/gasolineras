# Backend de Gasolineras

API REST en TypeScript con Express y PostgreSQL. Reutiliza la base del POS de abarrotes: validación, errores, formato de respuesta, Swagger y migraciones.

## Ejecutarlo en la PC

Requisitos: Node 20 o superior y Docker Desktop encendido. Dentro de esta carpeta:

1. `npm install`
2. Copiar `.env.example` como `.env`.
3. `npm run bd:levantar` enciende PostgreSQL (puerto 5433, aparte del POS).
4. `npm run datos:importar` crea las tablas y carga las gasolineras.
5. `npm run dev` enciende la API.

Documentación interactiva: <http://localhost:8090/api-docs>. Pruebas: `npm test` (necesita el paso 3).

Desde el emulador de Android la PC se llama `10.0.2.2`, así que la API está en `http://10.0.2.2:8090`.

## Verificar las marcas

El registro de la CRE trae la razón social, no la marca. En `datos/marcas-por-estacion.csv` están las 75 estaciones de Los Mochis (12 km alrededor del centro):

1. Abrir el enlace de la última columna y ver qué marca tiene la estación. La foto puede ser antigua.
2. Escribir la marca igual que en `datos/marcas.json` y cambiar `no` por `si`.
3. Guardar como CSV separado por punto y coma, en UTF-8, y repetir `npm run datos:importar`.

Ya hay marcas puestas, todas **sin verificar**: Sevafusa (14) y Mesa Seca (3) por el parecido con la razón social, y 16 estaciones más (Pemex, Chevron, SmartGas, Mobil y ARCO) según OpenStreetMap, por cercanía de 80 m o menos. Datos © colaboradores de [OpenStreetMap](https://www.openstreetmap.org/copyright), licencia ODbL; pueden estar desactualizados.

Para agregar una marca se añade a `datos/marcas.json` con un `id` nuevo. El logo oficial se copia en `publico/logos/` y su nombre de archivo se escribe en `logo`.

## Publicarlo en Railway

Se publica como un servicio aparte, en el mismo proyecto de Railway que el POS. El POS no se toca.

1. En el proyecto de Railway: **+ Create > Database > PostgreSQL**. Esta base es solo de Gasolineras.
2. **+ Create** otra vez y subir esta carpeta `backend` (desde GitHub o con `railway up`). Railway encuentra el `Dockerfile` solo.
3. En el servicio nuevo, pestaña **Variables**: `DATABASE_URL` = `${{Postgres.DATABASE_URL}}` (la referencia a la base del paso 1).
4. Pestaña **Settings > Networking > Generate Domain** para obtener la dirección pública.
5. Ruta de salud (**Settings > Healthcheck Path**): `/api/v1/salud`.

La primera vez que arranca, la base está vacía y el servidor carga las gasolineras solo (tarda unos segundos). Si después cambian las marcas en el CSV, se vuelve a publicar y se corre `npm run datos:importar` con la `DATABASE_URL` pública de Railway en el `.env`.

## Variables de entorno

| Variable | Uso |
|---|---|
| `PORT` | Puerto. Railway lo asigna solo |
| `DATABASE_URL` | Conexión a PostgreSQL |

## Limitaciones

- De 15,053 estaciones del registro se importan 14,963; las otras 90 no tienen coordenadas útiles.
- El registro no incluye dirección.
- La distancia es en línea recta, no por calle.
- Street View se abre en Google Maps desde la app; el backend no lo usa.
- Los puntos se separan por un código del teléfono, sin inicio de sesión.
