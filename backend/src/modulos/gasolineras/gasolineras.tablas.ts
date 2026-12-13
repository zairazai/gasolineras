import { Column, Entity, PrimaryColumn } from 'typeorm';

// Tabla gasolinera. El id es el mismo place_id que trae el registro de la CRE
@Entity('gasolinera')
export class GasolineraEntidad {
  @PrimaryColumn('integer')
  id!: number;

  @Column({ name: 'permiso_cre', type: 'varchar', length: 40 })
  permisoCre!: string;

  // Razón social, tal como aparece en el registro.
  @Column({ type: 'varchar', length: 200 })
  nombre!: string;

  @Column({ name: 'marca_id', type: 'integer', nullable: true })
  marcaId!: number | null;

  // true solo si alguien del equipo revisó la marca de esa estación
  @Column({ name: 'marca_verificada', type: 'boolean', default: false })
  marcaVerificada!: boolean;

  @Column({ type: 'double precision' })
  latitud!: number;

  @Column({ type: 'double precision' })
  longitud!: number;

  // El registro de la CRE no trae dirección, por eso puede ir vacía
  @Column({ type: 'varchar', length: 250, nullable: true })
  direccion!: string | null;
}
