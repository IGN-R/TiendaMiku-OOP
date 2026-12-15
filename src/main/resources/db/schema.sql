CREATE TABLE IF NOT EXISTS proveedores (
    id INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL,
    pais TEXT NOT NULL,
    contacto TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS productos_miku (
    codigo TEXT PRIMARY KEY,
    tipo TEXT NOT NULL CHECK (tipo IN ('Figura', 'Merchandising')),
    nombre TEXT NOT NULL,
    linea TEXT NOT NULL,
    precio_base REAL NOT NULL CHECK (precio_base > 0),
    estado TEXT NOT NULL CHECK (estado IN ('Ingresado', 'En Exhibición', 'Disponible', 'Vendido')),
    proveedor_id INTEGER NOT NULL REFERENCES proveedores(id),
    ruta_imagen TEXT,
    stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    porcentaje_oferta INTEGER NOT NULL DEFAULT 0 CHECK (porcentaje_oferta BETWEEN 0 AND 90),
    activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)),
    escala TEXT,
    material TEXT,
    categoria TEXT,
    variante TEXT
);
INSERT OR IGNORE INTO proveedores (id, nombre, pais, contacto) VALUES
    (1, 'Good Smile Company', 'Japón', 'Sin contacto registrado'),
    (2, 'SEGA Prize', 'Japón', 'Sin contacto registrado'),
    (3, 'Max Factory', 'Japón', 'Sin contacto registrado'),
    (4, 'Taito', 'Japón', 'Sin contacto registrado');
INSERT OR IGNORE INTO productos_miku (codigo, tipo, nombre, linea, precio_base, estado, proveedor_id, ruta_imagen, stock, porcentaje_oferta, activo, escala, material, categoria, variante) VALUES
    ('MKU-FIG-0001', 'Figura', 'Hatsune Miku Nendoroid', 'Vocaloid Series', 45000, 'Disponible', 1, '', 5, 0, 1, 'Nendoroid', 'PVC', NULL, NULL),
    ('MKU-FIG-0002', 'Figura', 'Hatsune Miku Racing 2024', 'Racing Miku', 189000, 'En Exhibición', 1, '', 2, 15, 1, '1/7', 'ABS', NULL, NULL),
    ('MKU-FIG-0003', 'Figura', 'Hatsune Miku Symphony', 'Symphony', 120000, 'Ingresado', 3, '', 0, 0, 1, '1/8', 'Resina', NULL, NULL),
    ('MKU-MER-0001', 'Merchandising', 'Peluche Miku 30 cm', 'Peluches Oficiales', 25000, 'Disponible', 2, '', 10, 0, 1, NULL, NULL, 'Peluche', '30 cm'),
    ('MKU-MER-0002', 'Merchandising', 'Polera Miku Logo', 'Ropa Oficial', 19990, 'Vendido', 4, '', 0, 0, 1, NULL, NULL, 'Ropa', 'M');
