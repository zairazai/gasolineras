Backend de Gasolineras

Es la API que usa la app. Está hecha en TypeScript con Express y la base de datos es PostgreSQL.
Tomamos como base el backend del POS de abarrotes que hicimos en otra materia: la validación con Zod,
el manejo de errores, el formato de las respuestas, la documentación con Swagger y las migraciones.


Cómo correrlo en la PC

Se necesita Node 20 o más nuevo y Docker Desktop abierto. Dentro de esta carpeta:

1. npm install
2. Copiar el archivo .env.example y llamarlo .env
3. npm run bd:levantar      (enciende PostgreSQL en el puerto 5433, para no chocar con el del POS)
4. npm run dev              (enciende la API; la primera vez carga las gasolineras)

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
y se cambia "no" por "si" en la columna de verificada. Después se corre npm run datos:importar.

Algunas marcas las sacamos de OpenStreetMap (© colaboradores de OpenStreetMap, licencia ODbL).

Los logos van en la carpeta publico/logos y el nombre del archivo se escribe en datos/marcas.json.


Cómo publicarlo en Railway

Va como un servicio aparte dentro del mismo proyecto de Railway que el POS, para no mover el POS.

1. En el proyecto: + Create > Database > PostgreSQL (una base solo para Gasolineras).
2. + Create > GitHub Repo, elegir este repositorio y poner backend como carpeta raíz. Railway usa el Dockerfile.
3. En Variables del servicio: DATABASE_URL = ${{Postgres.DATABASE_URL}}
4. En Settings > Networking > Generate Domain, para tener la dirección pública.

La primera vez que arranca la base está vacía, y el servidor carga las gasolineras solo.


Variables de entorno

- PORT: el puerto (Railway lo pone solo).
- DATABASE_URL: la conexión a PostgreSQL.


Limitaciones

- Del registro de la CRE se usan 14,963 de 15,053 estaciones. Las otras 90 no traen coordenadas.
- No hay direcciones porque el registro no las trae.
- La distancia es en línea recta, no por calle.
- Los puntos guardados se separan por un código de cada teléfono, no hay inicio de sesión.
