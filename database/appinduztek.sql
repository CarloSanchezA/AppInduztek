-- ============================================================================
--  AppInduztek - Base de datos del backend Spring Boot
-- ============================================================================
--  Este script deja la base lista para que el backend arranque:
--    * crea la base "appinduztek" (utf8mb4)
--    * crea las 4 tablas (usuarios, pruebas, mediciones, protocolos)
--    * siembra el administrador inicial (admin / Admin1234)
--
--  Como importarlo:
--    * Laragon: boton derecho en "Database" -> importar este archivo,
--      o por consola:
--        mysql -u root appinduztek < database/appinduztek.sql
--    * phpMyAdmin: pestana "Importar" -> seleccionar el archivo.
--
--  El backend tambien crea todo esto solo (ddl-auto=update + data.sql), asi que
--  importar el script es opcional: sirve para preparar la base de antemano, para
--  revisar el esquema o para restaurar un entorno limpio.
--
--  OJO: vuelve a crear las tablas desde cero (las borra si existen).
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `appinduztek`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE `appinduztek`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `mediciones`;
DROP TABLE IF EXISTS `pruebas`;
DROP TABLE IF EXISTS `protocolos`;
DROP TABLE IF EXISTS `usuarios`;

-- ---------------------------------------------------------------------------
-- usuarios
-- ---------------------------------------------------------------------------
CREATE TABLE `usuarios` (
    `id`      int          NOT NULL AUTO_INCREMENT,
    `activo`  bit(1)       NOT NULL,
    `clave`   varchar(255) NOT NULL,
    `nombre`  varchar(255) NOT NULL,
    `rol`     varchar(255) NOT NULL,
    `usuario` varchar(255) NOT NULL,
    `uuid`    varchar(36)  NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK3m5n1w5trapxlbo2s42ugwdmd` (`usuario`),
    UNIQUE KEY `UKn030l6hv3nrwm3cqklvuyeopv` (`uuid`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- pruebas
-- ---------------------------------------------------------------------------
CREATE TABLE `pruebas` (
    `id`                  int          NOT NULL AUTO_INCREMENT,
    `cliente`             varchar(255) NOT NULL,
    `codigo_equipo`       varchar(255) NOT NULL,
    `estado`              varchar(255) NOT NULL,
    `fecha`               varchar(255) NOT NULL,
    `hora`                varchar(255) NOT NULL,
    `instalacion`         varchar(255) NOT NULL,
    `marca_equipo`        varchar(255) NOT NULL,
    `modelo_equipo`       varchar(255) NOT NULL,
    `numero_serie_equipo` varchar(255) NOT NULL,
    `observaciones`       varchar(2000) NOT NULL,
    `tecnico_responsable` varchar(255) NOT NULL,
    `tipo_equipo`         varchar(255) NOT NULL,
    `ubicacion`           varchar(255) NOT NULL,
    `uuid`                varchar(36)  NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKjvoh65liq2la2r2e472icm567` (`uuid`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- mediciones
-- Una medicion pertenece a una prueba por "prueba_uuid" (no por id: los ids
-- autoincrementales son distintos en el telefono y en el servidor).
-- ---------------------------------------------------------------------------
CREATE TABLE `mediciones` (
    `id`            int           NOT NULL AUTO_INCREMENT,
    `foto_ruta`     varchar(1000) DEFAULT NULL,
    `observaciones` varchar(2000) NOT NULL,
    `prueba_uuid`   varchar(36)   NOT NULL,
    `tipo`          varchar(255)  NOT NULL,
    `unidad`        varchar(255)  NOT NULL,
    `uuid`          varchar(36)   NOT NULL,
    `valor`         double        NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKcmk9235h1hw78bqpauva3yl3x` (`uuid`),
    KEY `idx_mediciones_prueba_uuid` (`prueba_uuid`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- protocolos
-- ---------------------------------------------------------------------------
CREATE TABLE `protocolos` (
    `id`                 int           NOT NULL AUTO_INCREMENT,
    `descripcion`        varchar(2000) NOT NULL,
    `fecha_modificacion` varchar(255)  NOT NULL,
    `nombre`             varchar(255)  NOT NULL,
    `uuid`               varchar(36)   NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK7ubsjddeuih69hgowf69lpta8` (`uuid`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------------
-- Administrador inicial (mismas credenciales que la app Android)
-- La misma sentencia que ejecuta backend/src/main/resources/data.sql.
-- ---------------------------------------------------------------------------
INSERT INTO `usuarios` (`uuid`, `nombre`, `usuario`, `clave`, `rol`, `activo`)
SELECT '00000000-0000-0000-0000-000000000001', 'Administrador', 'admin', 'Admin1234', 'Administrador', TRUE
WHERE NOT EXISTS (SELECT 1 FROM `usuarios` WHERE `usuario` = 'admin');

-- ---------------------------------------------------------------------------
-- Comprobacion
-- ---------------------------------------------------------------------------
SELECT 'usuarios' AS tabla, COUNT(*) AS filas FROM `usuarios`
UNION ALL SELECT 'pruebas',    COUNT(*) FROM `pruebas`
UNION ALL SELECT 'mediciones', COUNT(*) FROM `mediciones`
UNION ALL SELECT 'protocolos', COUNT(*) FROM `protocolos`;
