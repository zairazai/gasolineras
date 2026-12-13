// Errores de la API (tomado del POS).
// En las rutas solo hacemos throw new NoEncontrado('...') y el manejador de abajo arma la respuesta.
// Todas las respuestas de error tienen la misma forma:
//   { "type": "about:blank", "title": "...", "status": 404, "detail": "...", "instance": "/api/v1/..." }
import type { ErrorRequestHandler, RequestHandler } from 'express';

// Campo que vino mal y el motivo
export interface ErrorDeCampo {
  campo: string;
  mensaje: string;
}

// Error base; los demás solo cambian el código HTTP y el título
export class ErrorAplicacion extends Error {
  constructor(
    readonly status: number,
    readonly titulo: string,
    detalle: string,
    readonly errores?: ErrorDeCampo[],
  ) {
    super(detalle);
  }
}

export class SolicitudInvalida extends ErrorAplicacion {
  constructor(detalle: string, errores?: ErrorDeCampo[]) {
    super(400, 'Solicitud inválida', detalle, errores);
  }
}

export class NoEncontrado extends ErrorAplicacion {
  constructor(detalle: string) {
    super(404, 'Recurso no encontrado', detalle);
  }
}

export class Conflicto extends ErrorAplicacion {
  constructor(detalle: string) {
    super(409, 'Conflicto con datos existentes', detalle);
  }
}

// Se usa cuando la base de datos no responde
export class ServicioNoDisponible extends ErrorAplicacion {
  constructor(detalle: string) {
    super(503, 'Servicio no disponible', detalle);
  }
}

// Si ninguna ruta coincidió, se responde 404
export const rutaNoEncontrada: RequestHandler = (req, _res, next) => {
  next(new NoEncontrado(`No existe la ruta ${req.method} ${req.originalUrl}`));
};

// Manejador de errores. Express sabe que es de errores porque recibe 4 parámetros
export const manejadorDeErrores: ErrorRequestHandler = (error, req, res, _next) => {
  let problema: ErrorAplicacion;

  if (error instanceof ErrorAplicacion) {
    problema = error;
  } else if (error?.type === 'entity.parse.failed') {
    problema = new SolicitudInvalida('El cuerpo de la solicitud no es un JSON válido');
  } else if (error?.type === 'entity.too.large') {
    problema = new ErrorAplicacion(
      413,
      'Solicitud demasiado grande',
      'El cuerpo de la solicitud excede el límite',
    );
  } else {
    // Error que no esperábamos: se muestra en la consola del servidor y al usuario
    // solo le llega un mensaje general
    console.error(error);
    problema = new ErrorAplicacion(500, 'Error interno', 'Ocurrió un error inesperado; intente de nuevo');
  }

  res
    .status(problema.status)
    .type('application/problem+json')
    .json({
      type: 'about:blank',
      title: problema.titulo,
      status: problema.status,
      detail: problema.message,
      instance: req.originalUrl,
      ...(problema.errores ? { errores: problema.errores } : {}),
    });
};
