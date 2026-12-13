// Se ejecuta con: npm run datos:importar
// Sirve para volver a cargar los datos después de cambiar las marcas en datos/marcas-por-estacion.csv
import 'dotenv/config';
import { importar } from './importar';
import { fuenteDatos } from './infraestructura/fuente';

async function ejecutar() {
  await fuenteDatos.initialize();
  await fuenteDatos.runMigrations();
  const r = await importar();
  console.log(`${r.estaciones} gasolineras, ${r.marcas} marcas, ${r.conMarca} estaciones con marca asignada`);
  await fuenteDatos.destroy();
}

ejecutar().catch((error: Error) => {
  console.error(`No se pudo importar: ${error.message}`);
  process.exit(1);
});
