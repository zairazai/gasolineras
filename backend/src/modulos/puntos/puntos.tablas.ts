import { Column, Entity, PrimaryColumn } from 'typeorm';

// Tabla punto_guardado: lugares que guarda el usuario y que no son gasolineras
@Entity('punto_guardado')
export class PuntoEntidad {
  @PrimaryColumn('uuid')
  id!: string;

  // Código al azar que crea la app la primera vez; sirve para separar los puntos de cada teléfono
  @Column({ name: 'dispositivo_id', type: 'uuid' })
  dispositivoId!: string;

  @Column({ type: 'varchar', length: 80 })
  nombre!: string;

  @Column({ type: 'varchar', length: 250 })
  descripcion!: string;

  @Column({ type: 'double precision' })
  latitud!: number;

  @Column({ type: 'double precision' })
  longitud!: number;

  @Column({ name: 'fecha_registro', type: 'timestamptz' })
  fechaRegistro!: Date;
}
