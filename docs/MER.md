# Modelo Entidad-Relación — TiendaMiku

Coherente con `src/main/resources/db/schema.sql`.

```mermaid
erDiagram
    PROVEEDORES ||--o{ PRODUCTOS_MIKU : "suministra"

    PROVEEDORES {
        INTEGER id PK
        TEXT nombre "NOT NULL"
        TEXT pais "NOT NULL"
        TEXT contacto "NOT NULL"
    }

    PRODUCTOS_MIKU {
        TEXT codigo PK "formato MKU-FIG-0000 / MKU-MER-0000"
        TEXT tipo "CHECK: Figura | Merchandising"
        TEXT nombre "NOT NULL"
        TEXT linea "NOT NULL"
        REAL precio_base "CHECK > 0"
        TEXT estado "CHECK: Ingresado | En Exhibición | Disponible | Vendido"
        INTEGER proveedor_id FK "REFERENCES proveedores(id)"
        TEXT ruta_imagen
        INTEGER stock "CHECK >= 0"
        INTEGER porcentaje_oferta "CHECK 0 a 90"
        INTEGER activo "CHECK 0 o 1 (1 = publicado, 0 = dado de baja)"
        TEXT escala "solo Figura"
        TEXT material "solo Figura"
        TEXT categoria "solo Merchandising"
        TEXT variante "solo Merchandising"
    }
```

## Notas de diseño

- **Relación 1:N:** un proveedor puede tener muchos productos; cada producto pertenece a un solo proveedor. La clave foránea `proveedor_id` garantiza la integridad referencial (con `PRAGMA foreign_keys = ON`).
- **Herencia en una tabla:** `FiguraMiku` y `MerchandisingMiku` comparten `productos_miku`. Las columnas propias de cada subtipo son nulas para el otro tipo. Es la opción más simple para SQLite y evita JOIN adicionales.
- **Identificador inmutable:** `codigo` es clave primaria y la aplicación nunca lo modifica después del registro.
- **Baja lógica:** `activo = 0` conserva el registro y su código; solo se borra físicamente si ya está dado de baja y no vendido.
- **Stock y estado de fuera de stock:** no se guarda como columna. Se deriva de `stock = 0`, así nunca queda desincronizado.
- **Normalización (3FN):** los datos del proveedor (nombre, país, contacto) están en su tabla y no se repiten en cada producto.
