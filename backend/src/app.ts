// Aquí se arma la API: las rutas, la documentación de Swagger y el manejo de errores.
// El puerto se abre en main-api.ts; así las pruebas pueden usar la app sin encender el servidor.
import { join } from 'node:path';
import express, { type Express } from 'express';
import swaggerUi from 'swagger-ui-express';
import { z } from 'zod';
import { manejadorDeErrores, rutaNoEncontrada } from './comun/errores';
import { crearRegistro, generarEspecificacion } from './documentacion/openapi';
import { documentarGasolineras, rutasGasolineras } from './modulos/gasolineras/gasolineras';
import { documentarMarcas, rutasMarcas } from './modulos/marcas/marcas';
import { documentarPuntos, rutasPuntos } from './modulos/puntos/puntos';
import { documentarSalud, rutasSalud } from './modulos/salud/salud';

// Para que los mensajes de validación salgan en español
z.config(z.locales.es());

export function crearApp(): Express {
  const app = express();
  app.use(express.json());

  // Los logos de las marcas son imágenes que se sirven tal cual desde la carpeta publico/logos
  app.use('/logos', express.static(join(process.cwd(), 'publico', 'logos')));

  // Todas las rutas empiezan con /api/v1, igual que en el POS
  const api = express.Router();
  api.use(rutasSalud());
  api.use(rutasMarcas());
  api.use(rutasGasolineras());
  api.use(rutasPuntos());
  app.use('/api/v1', api);

  // Documentación en /api-docs
  const registro = crearRegistro();
  documentarSalud(registro);
  documentarMarcas(registro);
  documentarGasolineras(registro);
  documentarPuntos(registro);
  app.use('/api-docs', swaggerUi.serve, swaggerUi.setup(generarEspecificacion(registro)));

  // Esto va al final: si ninguna ruta respondió, es un 404; y cualquier error termina en el manejador
  app.use(rutaNoEncontrada);
  app.use(manejadorDeErrores);
  return app;
}
