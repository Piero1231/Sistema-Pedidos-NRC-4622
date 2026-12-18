
-- =====================================================
-- PROYECTO: SISTEMA DE PEDIDOS
-- BASE DE DATOS: InventarioDB
-- MOTOR: SQL Server 2022
-- DESCRIPCION: Creacion de tabla de inventario
-- =====================================================

USE master;
GO

IF DB_ID('InventarioDB') IS NULL
BEGIN
    CREATE DATABASE InventarioDB;
END;
GO

USE InventarioDB;
GO

-- =====================================================
-- 1. TABLA PRODUCTO_INVENTARIO
-- =====================================================

IF OBJECT_ID('dbo.producto_inventario', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.producto_inventario
    (
        id BIGINT IDENTITY(1,1) NOT NULL,

        codigo VARCHAR(30)
            COLLATE Modern_Spanish_CI_AS NOT NULL,

        nombre VARCHAR(120)
            COLLATE Modern_Spanish_CI_AS NOT NULL,

        precio DECIMAL(12,2) NOT NULL,

        stock INT NOT NULL,

        version BIGINT NOT NULL,

        CONSTRAINT PK_producto_inventario
            PRIMARY KEY CLUSTERED (id),

        CONSTRAINT UQ_producto_inventario_codigo
            UNIQUE NONCLUSTERED (codigo)
    );
END;
GO

-- =====================================================
-- 2. VERIFICACION DE ESTRUCTURA
-- =====================================================

EXEC sp_help 'dbo.producto_inventario';
GO

EXEC sp_helpindex 'dbo.producto_inventario';
GO

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================
