// Validación de coordenadas y cálculo de distancias
import { z } from 'zod';

// En la URL todo llega como texto. Primero revisamos que no esté vacío, porque Number('') da 0
const numeroDeTexto = z.string().trim().min(1, 'Es obligatorio').transform(Number).pipe(z.number());

// Para rutas con ?lat=25.79&lng=-108.99
export const coordenadasQuery = {
  lat: numeroDeTexto.pipe(z.number().min(-90).max(90)),
  lng: numeroDeTexto.pipe(z.number().min(-180).max(180)),
};

export const enteroQuery = (minimo: number, maximo: number) =>
  numeroDeTexto.pipe(z.number().int().min(minimo).max(maximo));

// Fórmula de Haversine escrita en SQL: da la distancia en metros, en línea recta,
// entre la latitud y longitud de una tabla y un punto. Ejemplo: distanciaSql('g', '$1', '$2')
// 6371000 es el radio de la Tierra en metros. LEAST(1, ...) es para que asin no falle por redondeo.
export function distanciaSql(tabla: string, lat: string, lng: string): string {
  return `(2 * 6371000 * asin(sqrt(LEAST(1,
    power(sin(radians(${tabla}.latitud - ${lat}::float8) / 2), 2) +
    cos(radians(${lat}::float8)) * cos(radians(${tabla}.latitud)) *
    power(sin(radians(${tabla}.longitud - ${lng}::float8) / 2), 2)))))`;
}
