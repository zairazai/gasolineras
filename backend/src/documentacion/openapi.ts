// Datos generales de la documentación de Swagger (/api-docs)
import { OpenAPIRegistry, OpenApiGeneratorV3, extendZodWithOpenApi } from '@asteasolutions/zod-to-openapi';
import { z } from 'zod';

extendZodWithOpenApi(z);

export const crearRegistro = () => new OpenAPIRegistry();

export function generarEspecificacion(registro: OpenAPIRegistry) {
  return new OpenApiGeneratorV3(registro.definitions).generateDocument({
    openapi: '3.0.3',
    info: {
      title: 'API de Gasolineras',
      version: '1.0.0',
      description: 'Estaciones del registro público de la CRE. Distancias en metros y en línea recta.',
    },
    servers: [{ url: '/' }],
  });
}
