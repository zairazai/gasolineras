Backend de Gasolineras

Es la API que usa la app. Está hecha en TypeScript con Express y la base de datos es PostgreSQL.
Tomamos como base el backend del POS de abarrotes que hicimos en otra materia: la validación con Zod,
el manejo de errores, el formato de las respuestas, la documentación con Swagger y las migraciones.


Cómo correrlo en la PC

Se necesita Node 20 o más nuevo y Docker Desktop abierto. Dentro de esta carpeta:

1. npm install
2. Copiar el archivo .env.example y llamarlo .env
3. npm run bd:levantar      (enciende PostgreSQL en el puerto 5433, para no chocar con el del POS)
4. npm run dev              (enciende la API y carga los datos de la carpeta datos)

La documentación de las rutas queda en http://localhost:8090/api-docs
Las pruebas se corren con npm test (con la base encendida).

Desde el emulador de Android, la PC se llama 10.0.2.2, o sea que la API está en http://10.0.2.2:8090


Rutas principales (todas empiezan con /api/v1)

- GET /salud: dice si la API y la base responden.
- GET /marcas: las marcas con su color y logo.
- GET /gasolineras: las gasolineras más cercanas a un punto, se puede filtrar por marca.
- GET /gasolineras/cercanas: la más cercana y las que quedan dentro del radio.
- GET /gasolineras/:id: el detalle de una gasolinera.
- GET, POST /puntos y DELETE /puntos/:id: ver, guardar y borrar los puntos del teléfono.


De dónde salen los datos

Las gasolineras vienen del registro público de la CRE (datos/cre-estaciones.xml). Ese registro trae
el nombre de la empresa, el permiso y las coordenadas, pero no la marca ni la dirección.

La marca de cada estación la ponemos nosotros en datos/marcas-por-estacion.csv. Para cambiarla:
se abre el enlace de la estación, se ve qué marca tiene, se escribe igual que en datos/marcas.json
y se cambia "no" por "si" en la columna de verificada. Después se sube a GitHub y Render lo carga solo
(en la PC basta con volver a encender la API, o correr npm run datos:importar).

Algunas marcas las sacamos de OpenStreetMap (© colaboradores de OpenStreetMap, licencia ODbL).

Los logos van en la carpeta publico/logos y el nombre del archivo se escribe en datos/marcas.json.


Cómo está publicado

La API está en Render y la base de datos en Neon, los dos con plan gratuito.
Dirección: https://gasolineras-x310.onrender.com  (documentación en /api-docs)

1. En Neon se creó un proyecto con PostgreSQL (región AWS US West 2, Oregon) y se copió su cadena de conexión.
2. En Render: New > Web Service, con este repositorio, carpeta raíz backend, Docker, plan Free y región Oregon.
3. En Environment Variables se puso DATABASE_URL con la cadena de conexión de Neon.
4. Health Check Path: /api/v1/salud

Cada vez que arranca, el servidor carga los datos de la carpeta datos sin duplicar nada.
Cada vez que se sube un cambio a GitHub, Render vuelve a publicar solo.

El plan gratuito de Render apaga el servidor después de 15 minutos sin uso.
La primera petición después de eso tarda alrededor de un minuto mientras se enciende.


Variables de entorno

- PORT: el puerto (Render lo pone solo).
- DATABASE_URL: la conexión a PostgreSQL.


Limitaciones

- Del registro de la CRE se usan 14,963 de 15,053 estaciones. Las otras 90 no traen coordenadas.
- No hay direcciones porque el registro no las trae.
- La distancia es en línea recta, no por calle.
- Los puntos guardados se separan por un código de cada teléfono, no hay inicio de sesión.
