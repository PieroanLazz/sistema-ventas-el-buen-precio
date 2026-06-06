-- ============================================================
-- DATOS INICIALES - Sistema de Gestión de Ventas e Inventario
-- Distribuidora "El Buen Precio" S.A.C.
-- ============================================================

USE elbuen_precio_db;

-- ============================================================
-- USUARIO ADMINISTRADOR POR DEFECTO
-- Password: Admin1234 (hasheada con BCrypt costo 12)
-- Hash generado con jBCrypt
-- ============================================================
INSERT INTO usuarios (nombre, usuario, password_hash, rol) VALUES
('Administrador', 'admin', '$2a$12$L580hUJpdz9ieSsFv.Dwv.BJRsGoN57qddwmjd83PYhPtXQKUrOGa', 'admin');

-- ============================================================
-- VENDEDORES (4)
-- Password: Vendedor123
-- ============================================================
INSERT INTO usuarios (nombre, usuario, password_hash, rol) VALUES
('Carlos Mendoza', 'vendedor1', '$2a$12$C6TbiRtqa4U1ZfP6ienN9eafEHH3kuo8fops2twu1hQVrVry1/3Dy', 'vendedor'),
('María García', 'vendedor2', '$2a$12$C6TbiRtqa4U1ZfP6ienN9eafEHH3kuo8fops2twu1hQVrVry1/3Dy', 'vendedor'),
('José Torres', 'vendedor3', '$2a$12$C6TbiRtqa4U1ZfP6ienN9eafEHH3kuo8fops2twu1hQVrVry1/3Dy', 'vendedor'),
('Ana Castillo', 'vendedor4', '$2a$12$C6TbiRtqa4U1ZfP6ienN9eafEHH3kuo8fops2twu1hQVrVry1/3Dy', 'vendedor');

-- ============================================================
-- ALMACENEROS (3)
-- Password: Almacenero123
-- ============================================================
INSERT INTO usuarios (nombre, usuario, password_hash, rol) VALUES
('Pedro Sánchez', 'almacenero1', '$2a$12$Ee6dH3BueHw.UzEKJfj1hekl3dQx6KbwlQ3logSJQz7N5EEhmWvQa', 'almacenero'),
('Lucía Fernández', 'almacenero2', '$2a$12$Ee6dH3BueHw.UzEKJfj1hekl3dQx6KbwlQ3logSJQz7N5EEhmWvQa', 'almacenero'),
('Miguel Ramos', 'almacenero3', '$2a$12$Ee6dH3BueHw.UzEKJfj1hekl3dQx6KbwlQ3logSJQz7N5EEhmWvQa', 'almacenero');

-- ============================================================
-- CATEGORÍAS
-- ============================================================
INSERT INTO categorias (nombre, descripcion) VALUES
('Abarrotes', 'Productos alimenticios no perecibles, granos, conservas y enlatados'),
('Bebidas', 'Gaseosas, jugos, aguas, cervezas y bebidas rehidratantes'),
('Artículos del Hogar', 'Utensilios de cocina, limpieza, organización y menaje');

-- ============================================================
-- PROVEEDORES
-- ============================================================
INSERT INTO proveedores (razon_social, ruc, telefono, email, direccion) VALUES
('Distribuidora Los Andes S.A.C.', '20123456789', '01-4567890', 'ventas@losandes.com.pe', 'Av. Argentina 1234, Lima'),
('Corporación del Pacífico E.I.R.L.', '20987654321', '01-7894561', 'contacto@corppacifico.pe', 'Jr. Junín 567, Cercado de Lima');

-- ============================================================
-- PRODUCTOS DE PRUEBA
-- ============================================================
INSERT INTO productos (nombre, precio_compra, precio_venta, stock, stock_min, id_categoria, id_proveedor) VALUES
('Arroz Costeño 1kg', 3.20, 4.50, 200, 20, 1, 1),
('Aceite Vegetal Primor 1L', 8.50, 11.90, 80, 10, 1, 1),
('Gaseosa Coca-Cola 3L', 6.80, 9.50, 150, 15, 2, 2),
('Detergente Bolívar 1kg', 4.20, 6.30, 60, 8, 3, 2),
('Fideos Don Vittorio 500g', 2.50, 3.80, 300, 25, 1, 1);

-- ============================================================
-- CLIENTE DE PRUEBA
-- ============================================================
INSERT INTO clientes (nombre, apellido, dni, telefono, email, direccion) VALUES
('Juan', 'Pérez López', '12345678', '999888777', 'juan.perez@email.com', 'Av. Los Olivos 456, San Martín de Porres');
