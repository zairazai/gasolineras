// Ayuda para documentar en Swagger (tomada del POS, sin la parte de usuarios y permisos).
// Cada módulo pone sus rutas en una lista corta y aquí se completa lo demás.
// Usa los mismos esquemas de Zod que la validación, así la documentación no se queda atrás.
import type { OpenAPIRegistry, ResponseConfig } from '@asteasolutions/zod-to-openapi';
import { z } from 'zod';

export interface DocumentoRuta {
  metodo: 'get' | 'post' | 'delete';
  ruta: string; // como en Express, por ejemplo "/puntos/:id"
  resumen: string;
  etiqueta: string;
  params?: z.ZodObject;
  query?: z.ZodObject;
  cabeceras?: z.ZodObject;
  body?: z.ZodType;
  respuesta?: z.ZodType;
  estado?: 200 | 201;
  errores?: (404 | 409 | 503)[];
}

const problema = z.object({
  type: z.string(),
  title: z.string(),
  status: z.number(),
  detail: z.string(),
  instance: z.string(),
  errores: z.array(z.object({ campo: z.string(), mensaje: z.string() })).optional(),
});

const DESCRIPCION_ERROR: Record<number, string> = {
  400: 'Datos inválidos; indica el campo exacto',
  404: 'No encontrado',
  409: 'Conflicto con datos existentes',
  500: 'Error interno',
  503: 'Un servicio del que depende la API no responde',
};

export function documentar(registro: OpenAPIRegistry, rutas: DocumentoRuta[]): void {
  for (const r of rutas) {
    const cuerpo = z.object({
      success: z.literal(true),
      data: r.respuesta ?? z.null(),
      message: z.string(),
    });
    const responses: Record<string, ResponseConfig> = {
      [r.estado ?? 200]: {
        description: 'Correcto',
        content: { 'application/json': { schema: cuerpo } },
      },
    };
    const validaDatos = r.params || r.query || r.body || r.cabeceras;
    for (const codigo of [...(validaDatos ? [400] : []), ...(r.errores ?? []), 500]) {
      responses[codigo] = {
        description: DESCRIPCION_ERROR[codigo]!,
        content: { 'application/problem+json': { schema: problema } },
      };
    }
    registro.registerPath({
      method: r.metodo,
      path: '/api/v1' + r.ruta.replace(/:(\w+)/g, '{$1}'),
      summary: r.resumen,
      tags: [r.etiqueta],
      request: {
        ...(r.params ? { params: r.params } : {}),
        ...(r.query ? { query: r.query } : {}),
        ...(r.cabeceras ? { headers: r.cabeceras } : {}),
        ...(r.body ? { body: { content: { 'application/json': { schema: r.body } }, required: true } } : {}),
      },
      responses,
    });
  }
}
