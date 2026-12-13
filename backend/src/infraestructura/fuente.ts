// Conexión a PostgreSQL con TypeORM (igual que en el POS).
// synchronize está en false: las tablas solo se crean o cambian con migraciones.
import 'reflect-metadata';
import { DataSource } from 'typeorm';
import { configuracion } from '../config';
import { EsquemaInicial1796600000000 } from '../migraciones/1796600000000-EsquemaInicial';
import { GasolineraEntidad } from '../modulos/gasolineras/gasolineras.tablas';
import { MarcaEntidad } from '../modulos/marcas/marcas.tablas';
import { PuntoEntidad } from '../modulos/puntos/puntos.tablas';

export const fuenteDatos = new DataSource({
  type: 'postgres',
  url: configuracion.baseDatosUrl,
  entities: [MarcaEntidad, GasolineraEntidad, PuntoEntidad],
  migrations: [EsquemaInicial1796600000000],
  migrationsTableName: 'migracion',
  synchronize: false,
  logging: ['error'],
});
