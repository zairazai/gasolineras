// Arranque del servidor: se conecta a la base, crea las tablas si faltan y abre el puerto.
import 'dotenv/config';
import { crearApp } from './app';
import { configuracion } from './config';
import { importar } from './importar';
import { fuenteDatos } from './infraestructura/fuente';

async function iniciar() {
  await fuenteDatos.initialize();
  await fuenteDatos.runMigrations();

  // Cada vez que arranca carga los datos de la carpeta datos (gasolineras, marcas y logos).
  // No duplica nada: si ya existen, los actualiza. Así, al subir un cambio a GitHub, Render lo aplica solo.
  const r = await importar();
  console.log(`Datos cargados: ${r.estaciones} gasolineras, ${r.marcas} marcas`);

  // '0.0.0.0' para aceptar conexiones de fuera (Render, el emulador o un teléfono)
  crearApp().listen(configuracion.puerto, '0.0.0.0', () => {
    console.log(`API de Gasolineras en el puerto ${configuracion.puerto} (documentación en /api-docs)`);
  });
}

iniciar().catch((error: Error) => {
  console.error(`No se pudo iniciar la API: ${error.message}`);
  process.exit(1);
});
