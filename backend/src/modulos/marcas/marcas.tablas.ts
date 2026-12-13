import { Column, Entity, PrimaryColumn } from 'typeorm';

// Tabla marca. Para agregar una marca nueva basta con otra fila
@Entity('marca')
export class MarcaEntidad {
  @PrimaryColumn('integer')
  id!: number;

  @Column({ type: 'varchar', length: 60, unique: true })
  nombre!: string;

  @Column({ type: 'char', length: 7 })
  color!: string;

  // Nombre del archivo en publico/logos; null mientras no tengamos el logo
  @Column({ type: 'varchar', length: 80, nullable: true })
  logo!: string | null;
}
