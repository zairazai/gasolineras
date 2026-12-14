import { randomUUID } from 'node:crypto';
import { expect } from 'chai';
import type { Express } from 'express';
import request from 'supertest';
import { crearApp } from '../src/app';
import { importar, leerMarcasPorEstacion, leerRegistro } from '../src/importar';
import { fuenteDatos } from '../src/infraestructura/fuente';

// Punto de Los Mochis que usamos en las pruebas; los resultados salen del registro real de la CRE
const PUNTO = 'lat=25.793&lng=-108.9945';
const CERCANAS = `/api/v1/gasolineras/cercanas?${PUNTO}`;
interface G {
  id: number;
  nombre: string;
  distanciaMetros: number;
  latitud: number;
  longitud: number;
  marca: { nombre: string } | null;
}

describe('API de Gasolineras', () => {
  let app: Express;

  before(async () => {
    await fuenteDatos.initialize();
    await fuenteDatos.runMigrations();
    await importar();
  });
  beforeEach(async () => {
    await fuenteDatos.query('TRUNCATE punto_guardado');
    app = crearApp();
  });
  after(() => fuenteDatos.destroy());

  describe('Importación', () => {
    it('se puede repetir sin duplicar', async () => {
      const contar = async () => (await request(app).get('/api/v1/salud').expect(200)).body.data.gasolineras;
      const antes = await contar();
      await importar();
      expect(antes).to.equal(14963); // 15,053 del registro menos 90 sin coordenadas
      expect(await contar()).to.equal(antes);
    });
    it('descarta coordenadas fuera de México', () => {
      const xml = (x: number, y: number) =>
        `<place place_id="1"><name>A &amp; B</name><cre_id>P</cre_id><location><x>${x}</x><y>${y}</y></location></place>`;
      expect(leerRegistro(xml(0, 0))).to.have.length(0);
      expect(leerRegistro(xml(-109, 25.8))[0]).to.include({ nombre: 'A & B', latitud: 25.8, longitud: -109 });
    });
    it('avisa si una marca está mal escrita', () => {
      expect(() =>
        leerMarcasPorEstacion('id;marca;v\n1;Sebafusa;si', [{ id: 1, nombre: 'Sevafusa' }]),
      ).to.throw(/Línea 2.*Sebafusa/);
    });
  });

  describe('Cercanas y radio', () => {
    for (const [radio, total] of [
      [200, 1],
      [300, 2],
      [400, 5],
    ]) {
      it(`con ${radio} m encuentra ${total}`, async () => {
        const { data } = (await request(app).get(`${CERCANAS}&radio=${radio}`).expect(200)).body;
        const distancias = data.dentroDelRadio.map((g: G) => g.distanciaMetros);
        expect(distancias).to.have.length(total!);
        expect(distancias).to.deep.equal([...distancias].sort((a, b) => a - b));
        expect(Math.max(...distancias)).to.be.at.most(radio!);
        expect(data.masCercana.id).to.equal(data.dentroDelRadio[0].id);
        expect(data.masCercana.distanciaMetros).to.equal(123);
      });
    }
    it('sin gasolineras en el radio, de todos modos dice cuál es la más cercana', async () => {
      const { data } = (
        await request(app).get('/api/v1/gasolineras/cercanas?lat=25.5&lng=-109.6&radio=200').expect(200)
      ).body;
      expect(data.dentroDelRadio).to.deep.equal([]);
      expect(data.masCercana.distanciaMetros).to.be.greaterThan(200);
    });
    it('un grado de latitud mide unos 111.2 km', async () => {
      const { data } = (await request(app).get(CERCANAS)).body;
      const g: G = data.masCercana;
      const res = await request(app).get(
        `/api/v1/gasolineras/${g.id}?lat=${g.latitud - 1}&lng=${g.longitud}`,
      );
      expect(res.body.data.distanciaMetros).to.be.closeTo(111195, 2);
    });
    for (const q of ['lat=95&lng=0', 'lat=&lng=-108', 'lat=abc&lng=-108', `${PUNTO}&radio=10`, 'lng=-108']) {
      it(`rechaza "${q}"`, async () => {
        const res = await request(app).get(`/api/v1/gasolineras/cercanas?${q}`).expect(400);
        expect(res.body.errores).to.have.length(1);
      });
    }
  });

  describe('Marcas', () => {
    it('lista las cinco marcas de la consigna', async () => {
      const { data } = (await request(app).get('/api/v1/marcas').expect(200)).body;
      expect(data.map((m: { nombre: string }) => m.nombre)).to.include.members([
        'Sevafusa',
        'SmartGas',
        'Chevron',
        'Excel',
        'Mesa Seca',
      ]);
    });
    it('filtra por marca', async () => {
      const { data } = (await request(app).get(`/api/v1/gasolineras?${PUNTO}&marca=5`).expect(200)).body;
      expect(data.length).to.be.greaterThan(0);
      expect(data.every((g: G) => g.marca?.nombre === 'Mesa Seca')).to.equal(true);
    });
    it('una gasolinera que no existe da 404', () =>
      request(app).get('/api/v1/gasolineras/2000000000').expect(404));
  });

  describe('Puntos guardados', () => {
    const casa = { nombre: 'Casa', descripcion: 'Mi casa', latitud: 25.793, longitud: -108.9945 };
    const ruta = '/api/v1/puntos';
    const guardar = (id: string, p: object = casa) =>
      request(app).post(ruta).set('X-Dispositivo-Id', id).send(p);

    it('guarda, lista y borra', async () => {
      const id = randomUUID();
      const punto = (await guardar(id).expect(201)).body.data;
      expect(punto).to.include(casa);
      const lista = await request(app).get(ruta).set('X-Dispositivo-Id', id).expect(200);
      expect(lista.body.data).to.deep.equal([punto]);
      await request(app).delete(`${ruta}/${punto.id}`).set('X-Dispositivo-Id', id).expect(200);
      await request(app).delete(`${ruta}/${punto.id}`).set('X-Dispositivo-Id', id).expect(404);
    });
    it('un teléfono no ve ni borra los puntos de otro', async () => {
      const punto = (await guardar(randomUUID()).expect(201)).body.data;
      const otro = randomUUID();
      expect((await request(app).get(ruta).set('X-Dispositivo-Id', otro)).body.data).to.deep.equal([]);
      await request(app).delete(`${ruta}/${punto.id}`).set('X-Dispositivo-Id', otro).expect(404);
    });
    it('no guarda dos veces el mismo lugar ni una gasolinera ya registrada', async () => {
      const id = randomUUID();
      await guardar(id).expect(201);
      await guardar(id).expect(409);
      const g: G = (await request(app).get(CERCANAS)).body.data.masCercana;
      const res = await guardar(id, { ...casa, latitud: g.latitud, longitud: g.longitud }).expect(409);
      expect(res.body.detail).to.include(g.nombre);
    });
    it('exige nombre, coordenadas válidas e identificador', async () => {
      const id = randomUUID();
      await guardar(id, { ...casa, nombre: '  ' }).expect(400);
      await guardar(id, { ...casa, latitud: 91 }).expect(400);
      await request(app).post(ruta).send(casa).expect(400);
    });
  });
});
