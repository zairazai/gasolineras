// Datos de configuración. Se leen de variables de entorno: en la PC salen del archivo .env
// y en Render se ponen en Environment Variables. Así las contraseñas no quedan en el código.
export const configuracion = {
  puerto: Number(process.env.PORT ?? 8090),
  baseDatosUrl:
    process.env.DATABASE_URL ?? 'postgresql://gasolineras:gasolineras_local@127.0.0.1:5433/gasolineras',
};
