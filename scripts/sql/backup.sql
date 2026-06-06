-- ============================================================
-- SCRIPT DE RESPALDO - Sistema de Gestión de Ventas e Inventario
-- Distribuidora "El Buen Precio" S.A.C.
-- ============================================================
-- Este script genera un respaldo completo de la base de datos.
-- Ejecutar: mysqldump -u app_elbuen_precio -p elbuen_precio_db > backup.sql
-- Para Windows: scripts\backup.bat
-- Para Linux/Mac: scripts/backup.sh
-- ============================================================

-- Respaldo generado el: 2026-05-13

USE elbuen_precio_db;

-- Volcado de la estructura de tablas
-- (Las tablas se crean en schema.sql)

-- Volcado de datos: usuarios
INSERT INTO usuarios (id, nombre, usuario, password_hash, rol, activo, fecha_creacion) VALUES
(1, 'Administrador', 'admin', '$2a$12$L580hUJpdz9ieSsFv.Dwv.BJRsGoN57qddwmjd83PYhPtXQKUrOGa', 'admin', 1, '2026-05-13 00:00:00');

-- Volcado de datos: categorias
INSERT INTO categorias (id, nombre, descripcion, activo) VALUES
(1, 'Abarrotes', 'Productos alimenticios no perecibles', 1),
(2, 'Bebidas', 'Gaseosas, jugos, aguas', 1),
(3, 'Artículos del Hogar', 'Utensilios de cocina, limpieza', 1);

-- Volcado de datos: proveedores
INSERT INTO proveedores (id, razon_social, ruc, telefono, email, direccion, activo) VALUES
(1, 'Distribuidora Los Andes S.A.C.', '20123456789', '01-4567890', 'ventas@losandes.com.pe', 'Av. Argentina 1234, Lima', 1),
(2, 'Corporación del Pacífico E.I.R.L.', '20987654321', '01-7894561', 'contacto@corppacifico.pe', 'Jr. Junín 567, Cercado de Lima', 1);

-- Volcado de datos: productos
INSERT INTO productos (id, nombre, precio_compra, precio_venta, stock, stock_min, id_categoria, id_proveedor, activo) VALUES
(1, 'Arroz Costeño 1kg', 3.20, 4.50, 200, 20, 1, 1, 1),
(2, 'Aceite Vegetal Primor 1L', 8.50, 11.90, 80, 10, 1, 1, 1),
(3, 'Gaseosa Coca-Cola 3L', 6.80, 9.50, 150, 15, 2, 2, 1),
(4, 'Detergente Bolívar 1kg', 4.20, 6.30, 60, 8, 3, 2, 1),
(5, 'Fideos Don Vittorio 500g', 2.50, 3.80, 300, 25, 1, 1, 1);

-- Volcado de datos: clientes
INSERT INTO clientes (id, nombre, apellido, dni, telefono, email, direccion, activo) VALUES
(1, 'Juan', 'Pérez López', '12345678', '999888777', 'juan.perez@email.com', 'Av. Los Olivos 456, San Martín de Porres', 1);
