// GET /salud: dice si la API y la base de datos responden. Railway la usa para saber si el servicio sirve
import { Router } from 'express';
import type { OpenAPIRegistry } from '@asteasolutions/zod-to-openapi';
import { z } from 'zod';
import { documentar } from '../../comun/documentar';
import { ServicioNoDisponible } from '../../comun/errores';
import { responder } from '../../comun/respuesta';
import { fuenteDatos } from '../../infraestructura/fuente';

export function rutasSalud(): Router {
  const router = Router();
  router.get('/salud', async (_req, res) => {
    const filas: { total: number }[] = await fuenteDatos
      .query('SELECT count(*)::int AS total FROM gasolinera')
      .catch(() => {
        throw new ServicioNoDisponible('La base de datos no responde');
      });
    responder(res, { estado: 'ok', gasolineras: filas[0]!.total }, 'Servicio disponible');
  });
  return router;
}

export function documentarSalud(registro: OpenAPIRegistry): void {
  documentar(registro, [
    {
      metodo: 'get',
      ruta: '/salud',
      resumen: 'Estado de la API y de la base de datos',
      etiqueta: 'Salud',
      respuesta: z.object({ estado: z.literal('ok'), gasolineras: z.number() }),
      errores: [503],
    },
  ]);
}
