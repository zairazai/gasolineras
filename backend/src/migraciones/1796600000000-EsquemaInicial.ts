import type { MigrationInterface, QueryRunner } from 'typeorm';

// Crea las tres tablas: marca, gasolinera y punto_guardado
export class EsquemaInicial1796600000000 implements MigrationInterface {
  name = 'EsquemaInicial1796600000000';

  async up(q: QueryRunner): Promise<void> {
    await q.query(`
      CREATE TABLE marca (
        id     integer     PRIMARY KEY,
        nombre varchar(60) NOT NULL UNIQUE,
        color  char(7)     NOT NULL,
        logo   varchar(80)
      )`);
    await q.query(`
      CREATE TABLE gasolinera (
        id               integer          PRIMARY KEY,
        permiso_cre      varchar(40)      NOT NULL,
        nombre           varchar(200)     NOT NULL,
        marca_id         integer          REFERENCES marca (id),
        marca_verificada boolean          NOT NULL DEFAULT false,
        latitud          double precision NOT NULL CHECK (latitud BETWEEN -90 AND 90),
        longitud         double precision NOT NULL CHECK (longitud BETWEEN -180 AND 180),
        direccion        varchar(250)
      )`);
    await q.query(`CREATE INDEX gasolinera_marca ON gasolinera (marca_id)`);
    await q.query(`
      CREATE TABLE punto_guardado (
        id             uuid             PRIMARY KEY,
        dispositivo_id uuid             NOT NULL,
        nombre         varchar(80)      NOT NULL CHECK (btrim(nombre) <> ''),
        descripcion    varchar(250)     NOT NULL DEFAULT '',
        latitud        double precision NOT NULL CHECK (latitud BETWEEN -90 AND 90),
        longitud       double precision NOT NULL CHECK (longitud BETWEEN -180 AND 180),
        fecha_registro timestamptz      NOT NULL DEFAULT now()
      )`);
    await q.query(`CREATE INDEX punto_dispositivo ON punto_guardado (dispositivo_id)`);
  }

  async down(q: QueryRunner): Promise<void> {
    await q.query(`DROP TABLE punto_guardado, gasolinera, marca`);
  }
}
