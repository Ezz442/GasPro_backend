-- =====================================================
-- GasPro - Script de base de datos (MySQL 8)
-- Tablas: CATEGORIA, PRODUCTO, USUARIO, BOLETA, DETALLE_BOLETA
-- =====================================================

DROP DATABASE IF EXISTS gaspro;
CREATE DATABASE gaspro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gaspro;

-- ---------- 1. CATEGORIA ----------
CREATE TABLE categoria (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    icono       VARCHAR(10)
);

-- ---------- 2. PRODUCTO ----------
CREATE TABLE producto (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo             VARCHAR(10)  NOT NULL UNIQUE,
    nombre             VARCHAR(150) NOT NULL,
    descripcion        VARCHAR(500),
    unidad             VARCHAR(20)  NOT NULL DEFAULT 'Unidad',
    precio_residencial INT NOT NULL,
    precio_comercial   INT NOT NULL,
    stock              INT NOT NULL DEFAULT 0,
    stock_critico      INT NOT NULL DEFAULT 0,
    descuento          INT NOT NULL DEFAULT 0,
    imagen             VARCHAR(100),
    categoria_id       BIGINT NOT NULL,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id)
        REFERENCES categoria(id) ON DELETE RESTRICT
);

-- ---------- 3. USUARIO ----------
CREATE TABLE usuario (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    run       VARCHAR(9)   NOT NULL UNIQUE,
    nombre    VARCHAR(50)  NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    correo    VARCHAR(100) NOT NULL UNIQUE,
    clave     VARCHAR(60)  NOT NULL,            -- hash BCrypt
    rol       ENUM('ADMINISTRADOR','VENDEDOR','CLIENTE') NOT NULL DEFAULT 'CLIENTE',
    region    VARCHAR(100),
    comuna    VARCHAR(100),
    direccion VARCHAR(300),
    fecha_nacimiento DATE                        -- opcional
);

-- ---------- 4. BOLETA ----------
CREATE TABLE boleta (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_orden     VARCHAR(20) NOT NULL UNIQUE,
    fecha            DATETIME NOT NULL,
    usuario_id       BIGINT NULL,               -- NULL = compra sin sesion
    cliente_nombre    VARCHAR(100) NOT NULL,
    cliente_apellidos VARCHAR(100) NOT NULL,
    cliente_correo    VARCHAR(150) NOT NULL,
    entrega          VARCHAR(30) NOT NULL,      -- 'Despacho a domicilio' | 'Retiro en tienda'
    calle            VARCHAR(200) NULL,         -- NULL si es retiro en tienda
    departamento     VARCHAR(50)  NULL,
    region           VARCHAR(100) NULL,
    comuna           VARCHAR(100) NULL,
    indicaciones     VARCHAR(255) NULL,
    metodo_pago      VARCHAR(30) NOT NULL,
    estado           VARCHAR(30) NOT NULL,      -- 'Pagada' | 'Pago fallido'
    total            INT NOT NULL,
    CONSTRAINT fk_boleta_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario(id) ON DELETE SET NULL
);

-- ---------- 5. DETALLE_BOLETA ----------
CREATE TABLE detalle_boleta (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    boleta_id       BIGINT NOT NULL,
    producto_id     BIGINT NOT NULL,
    nombre_producto VARCHAR(150) NOT NULL,      -- copia al momento de la compra
    precio_unitario INT NOT NULL,               -- precio pagado (ya con descuento)
    cantidad        INT NOT NULL,
    CONSTRAINT fk_detalle_boleta   FOREIGN KEY (boleta_id)
        REFERENCES boleta(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id)
        REFERENCES producto(id) ON DELETE RESTRICT
);

-- =====================================================
-- DATOS DE PRUEBA
-- =====================================================

INSERT INTO categoria (nombre, descripcion, icono) VALUES
('Cilindros de Gas',       'Cilindros GLP de 5, 11, 15 y 45 kg.',            '🛢️'),
('Reguladores',            'Reguladores domésticos, de alta presión y duales.', '🎛️'),
('Mangueras y Conexiones', 'Mangueras, abrazaderas y kits de conexión.',     '🔗'),
('Accesorios',             'Carros, tapas protectoras y detectores de gas.', '🧰');

-- categoria_id: 1=Cilindros, 2=Reguladores, 3=Mangueras, 4=Accesorios
INSERT INTO producto
(codigo, nombre, descripcion, unidad, precio_residencial, precio_comercial, stock, stock_critico, descuento, imagen, categoria_id) VALUES
('CL001','Cilindro GLP 5 kg','Cilindro de gas licuado de petróleo 5 kg. Para uso residencial (cocina, calefacción pequeña).','Unidad',6500,6000,80,10,0,'CL001.jpg',1),
('CL002','Cilindro GLP 11 kg','Cilindro estándar doméstico. El más utilizado en hogares chilenos. Compatible con reguladores estándar.','Unidad',12000,11000,200,20,10,'CL002.jpg',1),
('CL003','Cilindro GLP 15 kg','Cilindro de mayor capacidad para hogares de alto consumo o locales pequeños.','Unidad',16000,14500,90,15,0,'CL003.jpg',1),
('CL004','Cilindro GLP 45 kg','Cilindro industrial. Uso comercial: restaurantes, talleres, calefacción de locales.','Unidad',45000,40000,30,5,0,'CL004.jpg',1),
('RG001','Regulador doméstico estándar','Regulador de 1 etapa para cilindros 5, 11 y 15 kg. Presión de salida 28 mbar.','Unidad',8990,8200,45,8,15,'RG001.jpg',2),
('RG002','Regulador de alta presión','Regulador para cocinas industriales o equipos de mayor consumo. Presión regulable.','Unidad',18990,17000,12,5,0,'RG002.jpeg',2),
('RG003','Regulador dual (2 salidas)','Permite conectar dos artefactos simultáneamente al mismo cilindro.','Unidad',14990,13500,18,5,0,'RG003.webp',2),
('MG001','Manguera gas 1.5 m','Manguera flexible homologada. Diámetro interior 9mm. Compatible con reguladores estándar.','Unidad',3990,3500,80,10,0,'MG001.webp',3),
('MG002','Manguera gas 3 m','Manguera larga para instalaciones donde el artefacto está alejado del cilindro.','Unidad',6990,6200,50,10,0,'MG002.webp',3),
('MG003','Abrazadera metálica','Abrazadera de acero para asegurar la conexión manguera-regulador y manguera-artefacto.','Unidad',990,800,200,30,0,'MG003.webp',3),
('MG004','Kit conexión completo','Todo lo necesario para instalar un cilindro nuevo (regulador + manguera 1.5m + abrazaderas).','Kit',12990,11500,25,5,20,'MG004.webp',3),
('AC001','Carro porta cilindro 11/15 kg','Carro metálico con ruedas para transportar cilindros dentro del hogar con seguridad.','Unidad',12990,11000,20,5,0,'AC001.jpg',4),
('AC002','Tapa protectora para válvula','Tapa de plástico ABS para proteger la válvula del cilindro durante el transporte.','Unidad',1490,1200,60,10,0,'AC002.jpg',4),
('AC003','Detector de gas a batería','Sensor electroquímico. Alarma sonora y visual ante fuga de gas GLP o metano.','Unidad',19990,17000,8,3,10,'AC003.jpg',4);

-- Claves de prueba (hash BCrypt):
--   marcela.fuentes@gmail.com / admin123
--   pedro.salazar@duoc.cl     / vendedor1
--   fer.nunez@gmail.com       / cliente1
INSERT INTO usuario (run, nombre, apellidos, correo, clave, rol, region, comuna, direccion) VALUES
('191234561','Marcela','Fuentes Rojas','marcela.fuentes@gmail.com','$2a$10$SZKLRhFzGJVVDBFhFh7otelbu9C6FI003TOGyMfSEqkqCx3QKtBiK','ADMINISTRADOR','Región de Ñuble','Chillán','Av. Libertad 450'),
('182345679','Pedro','Salazar Ibáñez','pedro.salazar@duoc.cl','$2a$10$T4biOaWxc1Txkscbd2l.d.hI3TQX/KFQ/mWHsTXkw8XJ0NlS9adya','VENDEDOR','Región de Ñuble','Chillán Viejo','Los Aromos 120'),
('201122333','Fernanda','Núñez Soto','fer.nunez@gmail.com','$2a$10$eq1e2A3qBSYlJtD3J3.ZruC2z8fALEURcBkyL2r8gZbrrx58HGE02','CLIENTE','Región de Ñuble','Bulnes','Camino Real 890');

-- Boleta 1: de Fernanda (usuario_id = 3). Boleta 2: compra sin sesion (usuario_id NULL)
INSERT INTO boleta
(id, codigo_orden, fecha, usuario_id, cliente_nombre, cliente_apellidos, cliente_correo,
 entrega, calle, departamento, region, comuna, indicaciones, metodo_pago, estado, total) VALUES
(20260001,'ORDER20260001','2026-09-28 15:20:00',3,'Fernanda','Núñez Soto','fer.nunez@gmail.com',
 'Despacho a domicilio','Camino Real 890','','Región de Ñuble','Bulnes','Dejar con el conserje','tarjeta','Pagada',22432),
(20260002,'ORDER20260002','2026-10-03 11:05:00',NULL,'Luis','Pérez Mora','luis.perez@gmail.com',
 'Despacho a domicilio','Los Aromos 55','','Región de Ñuble','Chillán','','tarjeta','Pagada',45000);

-- producto_id: CL002=2, RG001=5, MG001=8, CL004=4
INSERT INTO detalle_boleta (boleta_id, producto_id, nombre_producto, precio_unitario, cantidad) VALUES
(20260001,2,'Cilindro GLP 11 kg',10800,1),
(20260001,5,'Regulador doméstico estándar',7642,1),
(20260001,8,'Manguera gas 1.5 m',3990,1),
(20260002,4,'Cilindro GLP 45 kg',45000,1);

-- Verificacion rapida
SELECT 'categorias' AS tabla, COUNT(*) AS filas FROM categoria
UNION ALL SELECT 'productos', COUNT(*) FROM producto
UNION ALL SELECT 'usuarios', COUNT(*) FROM usuario
UNION ALL SELECT 'boletas', COUNT(*) FROM boleta
UNION ALL SELECT 'detalles', COUNT(*) FROM detalle_boleta;
