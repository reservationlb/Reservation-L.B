-- =====================================================================
-- migracion_v3.sql  (ejecutar UNA vez, después de migracion_v1 y v2)
--  1) Disponibilidad por DÍA: el administrador habilita días y el cliente elige la hora.
--  2) Sabor elegido en los platos con opciones (jugos, malteadas...).
--  3) Referencia/comprobante del abono.
-- =====================================================================
USE reservation_lb;

SET SQL_SAFE_UPDATES = 0;

ALTER TABLE disponibilidad MODIFY hora TIME NULL;

-- Una sola fila por fecha: las reservas existentes pasan a la fila que se conserva
UPDATE reserva r
  JOIN disponibilidad d ON r.disponibilidad_id_disponibilidad = d.id_disponibilidad
  JOIN (SELECT fecha, MIN(id_disponibilidad) AS id_ok FROM disponibilidad GROUP BY fecha) k ON k.fecha = d.fecha
   SET r.disponibilidad_id_disponibilidad = k.id_ok;

DELETE d FROM disponibilidad d
  JOIN (SELECT fecha, MIN(id_disponibilidad) AS id_ok FROM disponibilidad GROUP BY fecha) k ON k.fecha = d.fecha
 WHERE d.id_disponibilidad <> k.id_ok;

-- Los días ya no pasan a "Ocupado": quedan abiertos (Disponible) o cerrados (Inactivo)
UPDATE disponibilidad SET hora = NULL;
UPDATE disponibilidad SET estado = 'Disponible' WHERE estado = 'Ocupado';

SET SQL_SAFE_UPDATES = 1;

ALTER TABLE reserva_producto ADD COLUMN sabor VARCHAR(60) NULL AFTER precio_unitario;
ALTER TABLE abono ADD COLUMN referencia VARCHAR(60) NULL AFTER estado;
