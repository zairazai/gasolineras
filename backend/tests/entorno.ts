// Las pruebas usan otra base de datos para no borrar los datos de desarrollo
process.env.DATABASE_URL =
  process.env.DATABASE_URL_PRUEBAS ??
  'postgresql://gasolineras:gasolineras_local@127.0.0.1:5433/gasolineras_pruebas';
