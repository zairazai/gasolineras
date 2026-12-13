// Módulo puntos: lugares que el usuario guarda en la nube.
// Cada teléfono manda su código en la cabecera X-Dispositivo-Id y solo ve sus puntos.
// No es un inicio de sesión, solo una forma sencilla de separar los puntos de cada quien.
import { randomUUID } from 'node:crypto';
import { Router, type Request } from 'express';
import type { OpenAPIRegistry } from '@asteasolutions/zod-to-openapi';
import { z } from 'zod';
import { documentar } from '../../comun/documentar';
import { Conflicto, NoEncontrado, SolicitudInvalida } from '../../comun/errores';
import { distanciaSql } from '../../comun/geo';
import { responder } from '../../comun/respuesta';
import { datos, validar } from '../../comun/validar';
import { fuenteDatos } from '../../infraestructura/fuente';
import { PuntoEntidad } from './puntos.tablas';

// A 10 metros o menos lo tomamos como el mismo lugar
const METROS_MISMO_LUGAR = 10;

const esquemaPuntoNuevo = z.strictObject({
  nombre: z.string().trim().min(1, 'Es obligatorio').max(80),
  descripcion: z.string().trim().max(250).default(''),
  latitud: z.number().min(-90).max(90),
  longitud: z.number().min(-180).max(180),
});
type PuntoNuevo = z.infer<typeof esquemaPuntoNuevo>;

const esquemaPunto = z.object({
  id: z.string(),
  nombre: z.string(),
  descripcion: z.string(),
  latitud: z.number(),
  longitud: z.number(),
  fechaRegistro: z.string(),
});
const paramsId = z.object({ id: z.uuid() });
const cabeceras = z.object({ 'x-dispositivo-id': z.uuid() });

function dispositivoDe(req: Request): string {
  const resultado = z.uuid().safeParse(req.get('x-dispositivo-id'));
  if (!resultado.success) {
    throw new SolicitudInvalida('Falta la cabecera X-Dispositivo-Id o no es un UUID');
  }
  return resultado.data;
}

const aPunto = (p: PuntoEntidad) => ({
  id: p.id,
  nombre: p.nombre,
  descripcion: p.descripcion,
  latitud: p.latitud,
  longitud: p.longitud,
  fechaRegistro: p.fechaRegistro.toISOString(),
});

// La consigna pide guardar puntos "no registrados": revisamos que no haya una gasolinera ni otro punto ahí
async function comprobarQueNoExiste(p: PuntoNuevo, dispositivoId: string): Promise<void> {
  const existentes: { nombre: string }[] = await fuenteDatos.query(
    `SELECT g.nombre FROM gasolinera g WHERE ${distanciaSql('g', '$1', '$2')} <= $3
     UNION ALL
     SELECT p.nombre FROM punto_guardado p
     WHERE p.dispositivo_id = $4 AND ${distanciaSql('p', '$1', '$2')} <= $3
     LIMIT 1`,
    [p.latitud, p.longitud, METROS_MISMO_LUGAR, dispositivoId],
  );
  if (existentes[0]) throw new Conflicto(`Ese lugar ya está registrado: ${existentes[0].nombre}`);
}

export function rutasPuntos(): Router {
  const router = Router();
  const puntos = fuenteDatos.getRepository(PuntoEntidad);

  router.get('/puntos', async (req, res) => {
    const lista = await puntos.find({
      where: { dispositivoId: dispositivoDe(req) },
      order: { fechaRegistro: 'DESC' },
    });
    responder(res, lista.map(aPunto), `${lista.length} puntos guardados`);
  });

  router.post('/puntos', validar({ body: esquemaPuntoNuevo }), async (req, res) => {
    const dispositivoId = dispositivoDe(req);
    const nuevo = datos<PuntoNuevo>(req, 'body');
    await comprobarQueNoExiste(nuevo, dispositivoId);
    const punto = puntos.create({ ...nuevo, id: randomUUID(), dispositivoId, fechaRegistro: new Date() });
    await puntos.insert(punto);
    responder(res, aPunto(punto), 'Punto guardado', 201);
  });

  router.delete('/puntos/:id', validar({ params: paramsId }), async (req, res) => {
    const { id } = datos<{ id: string }>(req, 'params');
    const borrado = await puntos.delete({ id, dispositivoId: dispositivoDe(req) });
    if (!borrado.affected) throw new NoEncontrado('No existe ese punto guardado');
    responder(res, null, 'Punto borrado');
  });

  return router;
}

export function documentarPuntos(registro: OpenAPIRegistry): void {
  const etiqueta = 'Puntos guardados';
  documentar(registro, [
    {
      metodo: 'get',
      ruta: '/puntos',
      resumen: 'Puntos del dispositivo',
      etiqueta,
      cabeceras,
      respuesta: z.array(esquemaPunto),
    },
    {
      metodo: 'post',
      ruta: '/puntos',
      resumen: 'Guardar un punto que no está registrado',
      etiqueta,
      cabeceras,
      body: esquemaPuntoNuevo,
      respuesta: esquemaPunto,
      estado: 201,
      errores: [409],
    },
    {
      metodo: 'delete',
      ruta: '/puntos/:id',
      resumen: 'Borrar un punto propio',
      etiqueta,
      cabeceras,
      params: paramsId,
      errores: [404],
    },
  ]);
}
