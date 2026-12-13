// Validación con Zod (tomada del POS). Revisa los params (/gasolineras/:id), el query (?radio=300)
// y el body (JSON) antes de llegar a la ruta.
// Uso: router.post('/puntos', validar({ body: esquemaPuntoNuevo }), (req, res) => {
//        const punto = datos<PuntoNuevo>(req, 'body');
//      });
import type { Request, RequestHandler } from 'express';
import type { z } from 'zod';
import { SolicitudInvalida } from './errores';

type Parte = 'body' | 'params' | 'query';
export type EsquemasDeRuta = Partial<Record<Parte, z.ZodType>>;

// Le agregamos a Request el campo "validado" para guardar los datos ya revisados
declare module 'express-serve-static-core' {
  interface Request {
    validado?: Partial<Record<Parte, unknown>>;
  }
}

// Si algún dato está mal se responde 400 con la lista de campos y qué tiene cada uno
export function validar(esquemas: EsquemasDeRuta): RequestHandler {
  return (req, _res, next) => {
    const validado: Partial<Record<Parte, unknown>> = {};
    const errores: { campo: string; mensaje: string }[] = [];

    for (const parte of ['params', 'query', 'body'] as const) {
      const esquema = esquemas[parte];
      if (!esquema) continue;

      const resultado = esquema.safeParse(req[parte] ?? {});
      if (resultado.success) {
        // data ya viene limpio: sin espacios de más y con los números convertidos
        validado[parte] = resultado.data;
      } else {
        // Cada error dice su campo, por ejemplo "body.latitud"
        for (const issue of resultado.error.issues) {
          errores.push({ campo: [parte, ...issue.path].join('.'), mensaje: mensajeDe(issue) });
        }
      }
    }

    if (errores.length) {
      return next(new SolicitudInvalida('Uno o más datos no son válidos', errores));
    }
    req.validado = validado;
    next();
  };
}

// Regresa los datos ya validados
export function datos<T>(req: Request, parte: Parte): T {
  return req.validado?.[parte] as T;
}

// Mensajes más claros para dos casos que salen seguido
function mensajeDe(issue: z.core.$ZodIssue): string {
  if (issue.code === 'invalid_type' && issue.input === undefined) return 'Es obligatorio';
  if (issue.code === 'unrecognized_keys') return `No se permite: ${issue.keys.join(', ')}`;
  return issue.message;
}
