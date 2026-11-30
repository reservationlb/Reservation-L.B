
USE `reservation_lb`;

ALTER TABLE `tipo_evento`
    ADD COLUMN `imagen` VARCHAR(255) NULL AFTER `valor_evento`,
    ADD COLUMN `activo` TINYINT(1) NOT NULL DEFAULT 1 AFTER `imagen`;

ALTER TABLE `tipo_decoracion`
    ADD COLUMN `imagen` VARCHAR(255) NULL AFTER `valor_decoracion`,
    ADD COLUMN `activo` TINYINT(1) NOT NULL DEFAULT 1 AFTER `imagen`;

CREATE TABLE IF NOT EXISTS `reservation_lb`.`color_evento` (
  `id_color` INT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(45) NOT NULL,
  `codigo_hex` VARCHAR(7) NOT NULL,
  `imagen` VARCHAR(255) NULL,
  `activo` TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id_color`)
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8;

INSERT INTO `color_evento` (`nombre`, `codigo_hex`) VALUES
('Rojo', '#C0392B'),
('Azul', '#2E5C99'),
('Amarillo', '#E8C547'),
('Verde', '#3F7D45'),
('Negro', '#222222'),
('Blanco', '#FFFFFF');
