
-- =====================================================
-- PROYECTO: SISTEMA DE PEDIDOS
-- BASE DE DATOS: pedidosdb
-- MOTOR: MySQL 8
-- DESCRIPCION: Creacion de tablas y relaciones
-- =====================================================

CREATE DATABASE IF NOT EXISTS pedidosdb
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE pedidosdb;

-- =====================================================
-- 1. TABLA PEDIDO
-- =====================================================

CREATE TABLE IF NOT EXISTS pedido (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cantidad INT NOT NULL,
    cliente VARCHAR(120) NOT NULL,
    fecha DATETIME(6) NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    producto_codigo VARCHAR(30) NOT NULL,
    producto_nombre VARCHAR(120) NOT NULL,
    total DECIMAL(12,2) NOT NULL,
    revisado TINYINT(1) NOT NULL DEFAULT 0,

    PRIMARY KEY (id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;

-- =====================================================
-- 2. TABLA PEDIDO_REVISION
-- =====================================================

CREATE TABLE IF NOT EXISTS pedido_revision (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pedido_id BIGINT NOT NULL,
    observacion VARCHAR(500) NOT NULL,
    fecha_revision DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    UNIQUE KEY uk_pedido_revision (pedido_id),

    CONSTRAINT fk_revision_pedido
        FOREIGN KEY (pedido_id)
        REFERENCES pedido (id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;

-- =====================================================
-- 3. VERIFICACION DE TABLAS
-- =====================================================

SHOW TABLES;

DESCRIBE pedido;

DESCRIBE pedido_revision;

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================
