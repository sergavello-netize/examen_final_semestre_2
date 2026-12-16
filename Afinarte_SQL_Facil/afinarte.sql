CREATE DATABASE IF NOT EXISTS afinarte CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE afinarte;

CREATE TABLE IF NOT EXISTS propietario (
    codigo VARCHAR(30) COLLATE utf8mb4_bin PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    CHECK (CHAR_LENGTH(TRIM(codigo)) > 0),
    CHECK (CHAR_LENGTH(TRIM(nombre)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reparacion (
    codigo VARCHAR(8) COLLATE utf8mb4_bin PRIMARY KEY,
    descripcion VARCHAR(200) NOT NULL,
    fecha_registro DATE NOT NULL,
    propietario_codigo VARCHAR(30) COLLATE utf8mb4_bin NOT NULL,
    estado VARCHAR(15) COLLATE utf8mb4_bin NOT NULL DEFAULT 'REGISTRADO',
    tipo VARCHAR(10) COLLATE utf8mb4_bin NOT NULL,
    familia VARCHAR(10) COLLATE utf8mb4_bin NULL,
    piezas_reemplazadas INT NULL,
    material VARCHAR(10) COLLATE utf8mb4_bin NULL,
    llaves_revisadas INT NULL,
    CONSTRAINT fk_reparacion_propietario FOREIGN KEY (propietario_codigo)
        REFERENCES propietario(codigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CHECK (codigo REGEXP '^MUS-[0-9]{4}$'),
    CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CHECK (estado IN ('REGISTRADO','EN_PROCESO','LISTO','CERRADO')),
    CHECK (
        (tipo = 'CUERDA' AND familia IS NOT NULL
         AND familia IN ('GUITARRA','VIOLIN','CELLO')
         AND piezas_reemplazadas IS NOT NULL AND piezas_reemplazadas BETWEEN 0 AND 5
         AND material IS NULL AND llaves_revisadas IS NULL)
        OR
        (tipo = 'VIENTO' AND material IS NOT NULL AND material IN ('MADERA','METAL')
         AND llaves_revisadas IS NOT NULL AND llaves_revisadas BETWEEN 1 AND 24
         AND familia IS NULL AND piezas_reemplazadas IS NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
