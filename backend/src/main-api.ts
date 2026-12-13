// Arranque del servidor: se conecta a la base, crea las tablas si faltan y abre el puerto.
import 'dotenv/config';
import { crearApp } from './app';
import { configuracion } from './config';
import { importar } from './importar';
import { fuenteDatos } from './infraestructura/fuente';

async function iniciar() {
  await fuenteDatos.initialize();
  await fuenteDatos.runMigrations();

  // La primera vez que arranca en la nube la base está vacía, así que cargamos las gasolineras.
  const [{ total }] = await fuenteDatos.query('SELECT count(*)::int AS total FROM gasolinera');
  if (total === 0) {
    console.log('La base está vacía, importando gasolineras...');
    await importar();
  }

  // '0.0.0.0' para aceptar conexiones de fuera (Railway, el emulador o un teléfono)
  crearApp().listen(configuracion.puerto, '0.0.0.0', () => {
    console.log(`API de Gasolineras en el puerto ${configuracion.puerto} (documentación en /api-docs)`);
  });
}

iniciar().catch((error: Error) => {
  console.error(`No se pudo iniciar la API: ${error.message}`);
  process.exit(1);
});
