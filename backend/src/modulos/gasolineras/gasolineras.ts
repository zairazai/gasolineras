// Módulo gasolineras: lista por marca, detalle y búsqueda alrededor de un punto.
// Las distancias las calcula PostgreSQL con la fórmula de Haversine (ver comun/geo.ts).
import { Router } from 'express';
import type { OpenAPIRegistry } from '@asteasolutions/zod-to-openapi';
import { z } from 'zod';
import { documentar } from '../../comun/documentar';
import { NoEncontrado } from '../../comun/errores';
import { coordenadasQuery, distanciaSql, enteroQuery } from '../../comun/geo';
import { responder } from '../../comun/respuesta';
import { datos, validar } from '../../comun/validar';
import { fuenteDatos } from '../../infraestructura/fuente';
import { esquemaMarca, logoUrl } from '../marcas/marcas';

// --- Esquemas ---

const marca = enteroQuery(1, 1_000_000).optional();
const queryLista = z.object({ ...coordenadasQuery, marca, limite: enteroQuery(1, 300).default(100) });
const queryCercanas = z.object({ ...coordenadasQuery, marca, radio: enteroQuery(50, 5000).default(300) });
const queryDetalle = z.object({
  lat: coordenadasQuery.lat.optional(),
  lng: coordenadasQuery.lng.optional(),
});
const paramsId = z.object({ id: enteroQuery(1, 2_147_483_647) });

const esquemaGasolinera = z.object({
  id: z.number(),
  permisoCre: z.string(),
  nombre: z.string(),
  marca: esquemaMarca.nullable(),
  marcaVerificada: z.boolean(),
  latitud: z.number(),
  longitud: z.number(),
  direccion: z.string().nullable(),
  distanciaMetros: z.number().nullable(),
});
const esquemaCercanas = z.object({
  radio: z.number(),
  masCercana: esquemaGasolinera.nullable(),
  dentroDelRadio: z.array(esquemaGasolinera),
});
type Gasolinera = z.infer<typeof esquemaGasolinera>;

// --- Consultas ---

interface Fila {
  id: number;
  permiso_cre: string;
  nombre: string;
  marca_id: number | null;
  marca_nombre: string;
  color: string;
  logo: string | null;
  marca_verificada: boolean;
  latitud: number;
  longitud: number;
  direccion: string | null;
  distancia: number | null;
}

function aGasolinera(f: Fila): Gasolinera {
  return {
    id: f.id,
    permisoCre: f.permiso_cre,
    nombre: f.nombre,
    marca:
      f.marca_id === null
        ? null
        : { id: f.marca_id, nombre: f.marca_nombre, color: f.color, logoUrl: logoUrl(f.logo) },
    marcaVerificada: f.marca_verificada,
    latitud: f.latitud,
    longitud: f.longitud,
    direccion: f.direccion,
    distanciaMetros: f.distancia === null ? null : Math.round(f.distancia),
  };
}

const SELECCION = `
  SELECT g.*, m.nombre AS marca_nombre, m.color, m.logo, ${distanciaSql('g', '$1', '$2')} AS distancia
  FROM gasolinera g LEFT JOIN marca m ON m.id = g.marca_id`;

// Las más cercanas al punto, ordenadas por distancia y sin importar el radio
async function masProximas(
  lat: number,
  lng: number,
  marcaId: number | undefined,
  limite: number,
): Promise<Gasolinera[]> {
  const filas: Fila[] = await fuenteDatos.query(
    `${SELECCION} WHERE ($3::int IS NULL OR g.marca_id = $3) ORDER BY distancia, g.id LIMIT $4`,
    [lat, lng, marcaId ?? null, limite],
  );
  return filas.map(aGasolinera);
}

// Solo las que quedan dentro del radio
async function dentroDelRadio(
  lat: number,
  lng: number,
  marcaId: number | undefined,
  radio: number,
): Promise<Gasolinera[]> {
  const filas: Fila[] = await fuenteDatos.query(
    `SELECT * FROM (${SELECCION} WHERE ($3::int IS NULL OR g.marca_id = $3)) c
     WHERE c.distancia <= $4 ORDER BY c.distancia, c.id`,
    [lat, lng, marcaId ?? null, radio],
  );
  return filas.map(aGasolinera);
}

// --- Rutas ---

export function rutasGasolineras(): Router {
  const router = Router();

  // Para dibujar los marcadores del mapa y la lista por marca
  router.get('/gasolineras', validar({ query: queryLista }), async (req, res) => {
    const q = datos<z.infer<typeof queryLista>>(req, 'query');
    const lista = await masProximas(q.lat, q.lng, q.marca, q.limite);
    responder(res, lista, `${lista.length} gasolineras`);
  });

  // La más cercana se busca aparte del radio, así siempre se puede decir cuál es aunque esté lejos
  router.get('/gasolineras/cercanas', validar({ query: queryCercanas }), async (req, res) => {
    const q = datos<z.infer<typeof queryCercanas>>(req, 'query');
    const [proximas, dentro] = await Promise.all([
      masProximas(q.lat, q.lng, q.marca, 1),
      dentroDelRadio(q.lat, q.lng, q.marca, q.radio),
    ]);
    responder(
      res,
      { radio: q.radio, masCercana: proximas[0] ?? null, dentroDelRadio: dentro },
      dentro.length ? `${dentro.length} en ${q.radio} m` : `No hay gasolineras en ${q.radio} m`,
    );
  });

  router.get('/gasolineras/:id', validar({ params: paramsId, query: queryDetalle }), async (req, res) => {
    const { id } = datos<z.infer<typeof paramsId>>(req, 'params');
    const { lat, lng } = datos<z.infer<typeof queryDetalle>>(req, 'query');
    // Si no mandan lat y lng no hay distancia que calcular
    const filas: Fila[] = await fuenteDatos.query(`${SELECCION} WHERE g.id = $3`, [
      lat ?? null,
      lng ?? null,
      id,
    ]);
    if (!filas[0]) throw new NoEncontrado('No existe esa gasolinera');
    const conPunto = lat !== undefined && lng !== undefined;
    responder(res, aGasolinera({ ...filas[0], distancia: conPunto ? filas[0].distancia : null }), 'Detalle');
  });

  return router;
}

// --- Swagger ---

export function documentarGasolineras(registro: OpenAPIRegistry): void {
  const etiqueta = 'Gasolineras';
  documentar(registro, [
    {
      metodo: 'get',
      ruta: '/gasolineras',
      resumen: 'Listar las más próximas a un punto, con filtro por marca',
      etiqueta,
      query: queryLista,
      respuesta: z.array(esquemaGasolinera),
    },
    {
      metodo: 'get',
      ruta: '/gasolineras/cercanas',
      resumen: 'La más cercana y las que están dentro del radio (50 a 5000 m)',
      etiqueta,
      query: queryCercanas,
      respuesta: esquemaCercanas,
    },
    {
      metodo: 'get',
      ruta: '/gasolineras/:id',
      resumen: 'Detalle; con lat y lng incluye la distancia',
      etiqueta,
      params: paramsId,
      query: queryDetalle,
      respuesta: esquemaGasolinera,
      errores: [404],
    },
  ]);
}
