// Carga los datos en la base:
//   - datos/cre-estaciones.xml: registro público de la CRE (nombre, permiso y coordenadas)
//   - datos/marcas.json: las marcas con su color y logo
//   - datos/marcas-por-estacion.csv: qué marca tiene cada estación (lo llenamos nosotros)
// Se puede correr varias veces: actualiza sin duplicar.
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { fuenteDatos } from './infraestructura/fuente';
import { GasolineraEntidad } from './modulos/gasolineras/gasolineras.tablas';
import { MarcaEntidad } from './modulos/marcas/marcas.tablas';

const leer = (archivo: string) =>
  readFileSync(join(process.cwd(), 'datos', archivo), 'utf8').replace(/^﻿/, '');

export type Estacion = Pick<GasolineraEntidad, 'id' | 'permisoCre' | 'nombre' | 'latitud' | 'longitud'>;

// Todas las estaciones del XML tienen la misma forma, así que basta con una expresión regular.
// Se descartan las que tienen coordenadas fuera de México (algunas vienen en 0,0).
export function leerRegistro(xml: string): Estacion[] {
  const patron =
    /<place place_id="(\d+)">\s*<name>(.*?)<\/name>\s*<cre_id>(.*?)<\/cre_id>\s*<location>\s*<x>(.*?)<\/x>\s*<y>(.*?)<\/y>/g;
  return [...xml.matchAll(patron)]
    .map((m) => ({
      id: Number(m[1]),
      nombre: m[2]!.replace(/&amp;/g, '&').trim(),
      permisoCre: m[3]!.trim(),
      longitud: Number(m[4]),
      latitud: Number(m[5]),
    }))
    .filter((e) => e.latitud > 14 && e.latitud < 33 && e.longitud > -119 && e.longitud < -86);
}

// Columnas: id;marca;verificada;... (las demás solo nos ayudan a llenar la tabla)
export function leerMarcasPorEstacion(csv: string, marcas: { id: number; nombre: string }[]) {
  const porNombre = new Map(marcas.map((m) => [m.nombre.toLowerCase(), m.id]));
  const resultado = new Map<number, { marcaId: number; marcaVerificada: boolean }>();
  for (const [i, linea] of csv.split(/\r?\n/).slice(1).entries()) {
    if (!linea.trim()) continue;
    const [id, marca, verificada] = linea.split(';').map((c) => c.trim());
    if (!marca) continue;
    const marcaId = porNombre.get(marca.toLowerCase());
    if (!marcaId) throw new Error(`Línea ${i + 2}: la marca "${marca}" no está en marcas.json`);
    resultado.set(Number(id), { marcaId, marcaVerificada: verificada?.toLowerCase() === 'si' });
  }
  return resultado;
}

export async function importar(): Promise<{ marcas: number; estaciones: number; conMarca: number }> {
  const marcas = JSON.parse(leer('marcas.json')) as MarcaEntidad[];
  const asignadas = leerMarcasPorEstacion(leer('marcas-por-estacion.csv'), marcas);
  const estaciones = leerRegistro(leer('cre-estaciones.xml')).map((e) => ({
    ...e,
    marcaId: asignadas.get(e.id)?.marcaId ?? null,
    marcaVerificada: asignadas.get(e.id)?.marcaVerificada ?? false,
  }));
  if (!estaciones.length) throw new Error('El registro de la CRE no trae estaciones');

  await fuenteDatos.transaction(async (manager) => {
    await manager.upsert(MarcaEntidad, marcas, ['id']);
    for (let i = 0; i < estaciones.length; i += 1000) {
      await manager.upsert(GasolineraEntidad, estaciones.slice(i, i + 1000), ['id']);
    }
  });
  return { marcas: marcas.length, estaciones: estaciones.length, conMarca: asignadas.size };
}
