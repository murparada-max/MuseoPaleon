-- ============================================================================
-- Script de Base de Datos: Museo Prehistórico Paleon
-- Motor: MySQL 8.0+ | Normalización: 3FN
-- ============================================================================

DROP DATABASE IF EXISTS museo_paleon;
CREATE DATABASE museo_paleon CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE museo_paleon;

-- ----------------------------------------------------------------------------
-- 1. Tabla Paleontologo (Entidad relacionada 1:N - Condición C4)
-- ----------------------------------------------------------------------------
CREATE TABLE paleontologo (
                              rut VARCHAR(12) NOT NULL,
                              nombre_completo VARCHAR(60) NOT NULL,
                              especialidad ENUM('Vertebrados', 'Invertebrados', 'Paleobotánica', 'Geología') NOT NULL,
                              correo_institucional VARCHAR(100) NOT NULL,
                              CONSTRAINT pk_paleontologo PRIMARY KEY (rut),
                              CONSTRAINT chk_paleontologo_nombre CHECK (CHAR_LENGTH(nombre_completo) BETWEEN 5 AND 60)
);

-- ----------------------------------------------------------------------------
-- 2. Tabla Fosil (Elemento principal + Especialización por tipo - C1, C5, C6)
-- ----------------------------------------------------------------------------
CREATE TABLE fosil (
                       id_catalogo VARCHAR(8) NOT NULL,
                       tipo_fosil ENUM('Vertebrado', 'Invertebrado', 'Icnofosil') NOT NULL,
                       especie VARCHAR(50) NOT NULL,
                       antiguedad INT NOT NULL,
                       peso DECIMAL(7,2) NOT NULL,
                       estado ENUM('En limpieza', 'En estudio', 'En vitrina', 'En bóveda') NOT NULL DEFAULT 'En limpieza',
                       rut_paleontologo VARCHAR(12) NOT NULL,

    -- Atributos propios de FosilVertebrado
                       tipo_estructura ENUM('Cráneo', 'Esqueleto parcial', 'Vértebra', 'Extremidad') NULL,
                       porcentaje_completitud INT NULL,

    -- Atributos propios de FosilInvertebrado
                       tipo_fosilizacion ENUM('Molde', 'Mineralización', 'Ámbar', 'Impresión') NULL,
                       calidad_detalle ENUM('Baja', 'Media', 'Alta') NULL,

    -- Atributos propios de Icnofosil
                       tipo_rastro ENUM('Huella', 'Madriguera', 'Coprolito') NULL,
                       largo_muestra DECIMAL(6,2) NULL,

                       CONSTRAINT pk_fosil PRIMARY KEY (id_catalogo),
                       CONSTRAINT fk_fosil_paleontologo
                           FOREIGN KEY (rut_paleontologo) REFERENCES paleontologo(rut)
                               ON UPDATE CASCADE
                               ON DELETE RESTRICT,

    -- Restricciones de integridad y rangos (Condición C7)
                       CONSTRAINT chk_fosil_especie CHECK (CHAR_LENGTH(especie) BETWEEN 3 AND 50),
                       CONSTRAINT chk_fosil_antiguedad CHECK (antiguedad BETWEEN 1 AND 600),
                       CONSTRAINT chk_fosil_peso CHECK (peso > 0.0 AND peso <= 5000.0),
                       CONSTRAINT chk_vertebrado_completitud CHECK (porcentaje_completitud IS NULL OR (porcentaje_completitud BETWEEN 1 AND 100)),
                       CONSTRAINT chk_icnofosil_largo CHECK (largo_muestra IS NULL OR (largo_muestra >= 0.1 AND largo_muestra <= 500.0))
);

-- ----------------------------------------------------------------------------
-- 3. Datos ficticios iniciales de prueba (Condición C8)
-- ----------------------------------------------------------------------------
INSERT INTO paleontologo (rut, nombre_completo, especialidad, correo_institucional) VALUES
                                                                                        ('15432876-5', 'Elena Valdivia Torres', 'Vertebrados', 'e.valdivia@paleon.cl'),
                                                                                        ('17890234-K', 'Matias Arancibia Soto', 'Invertebrados', 'm.arancibia@paleon.cl'),
                                                                                        ('14221987-3', 'Camila Rojas Fuentes', 'Geología', 'c.rojas@paleon.cl');

INSERT INTO fosil (
    id_catalogo, tipo_fosil, especie, antiguedad, peso, estado, rut_paleontologo,
    tipo_estructura, porcentaje_completitud
) VALUES
      ('FOS-0142', 'Vertebrado', 'Chilesaurus diegosuarezi', 145, 18.50, 'En vitrina', '15432876-5', 'Esqueleto parcial', 75),
      ('FOS-0215', 'Vertebrado', 'Pelagornis chilensis', 7, 12.40, 'En estudio', '15432876-5', 'Cráneo', 88);

INSERT INTO fosil (
    id_catalogo, tipo_fosil, especie, antiguedad, peso, estado, rut_paleontologo,
    tipo_fosilizacion, calidad_detalle
) VALUES
      ('FOS-2089', 'Invertebrado', 'Ammonites chilensis', 110, 2.30, 'En estudio', '17890234-K', 'Mineralización', 'Alta'),
      ('FOS-2110', 'Invertebrado', 'Mesoscorpionidae', 95, 0.25, 'En bóveda', '17890234-K', 'Ámbar', 'Media');

INSERT INTO fosil (
    id_catalogo, tipo_fosil, especie, antiguedad, peso, estado, rut_paleontologo,
    tipo_rastro, largo_muestra
) VALUES
    ('FOS-3010', 'Icnofosil', 'Iguanodontipus', 120, 45.00, 'En limpieza', '14221987-3', 'Huella', 42.50);