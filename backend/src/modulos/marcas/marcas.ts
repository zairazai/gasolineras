// Módulo marcas: sirve para clasificar las gasolineras (Sevafusa, Chevron, etc.)
import { Router } from 'express';
import type { OpenAPIRegistry } from '@asteasolutions/zod-to-openapi';
import { z } from 'zod';
import { documentar } from '../../comun/documentar';
import { responder } from '../../comun/respuesta';
import { fuenteDatos } from '../../infraestructura/fuente';
import { MarcaEntidad } from './marcas.tablas';

export const esquemaMarca = z.object({
  id: z.number(),
  nombre: z.string(),
  color: z.string(),
  logoUrl: z.string().nullable(),
});

// Dirección del logo en este servidor, o null si todavía no hay archivo
export const logoUrl = (logo: string | null) => (logo ? `/logos/${logo}` : null);

export function rutasMarcas(): Router {
  const router = Router();
  router.get('/marcas', async (_req, res) => {
    const marcas = await fuenteDatos.getRepository(MarcaEntidad).find({ order: { nombre: 'ASC' } });
    responder(
      res,
      marcas.map((m) => ({ id: m.id, nombre: m.nombre, color: m.color, logoUrl: logoUrl(m.logo) })),
      `${marcas.length} marcas`,
    );
  });
  return router;
}

export function documentarMarcas(registro: OpenAPIRegistry): void {
  documentar(registro, [
    {
      metodo: 'get',
      ruta: '/marcas',
      resumen: 'Listar marcas',
      etiqueta: 'Marcas',
      respuesta: z.array(esquemaMarca),
    },
  ]);
}
