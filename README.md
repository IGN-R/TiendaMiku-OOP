# Miku Deluxe Official Store

Tienda de escritorio en Java 21 + JavaFX + SQLite, con arquitectura MVC y capas DAO / Repository.

## Ejecutar
    mvn clean javafx:run

Al arrancar se crean solos:
- `miku_deluxe.db`: la base de datos, con datos de ejemplo.
- `imagenes_productos/`: las imágenes que asignas a cada producto (se copian ahí con su código).

## Crear el instalador (Windows)
Requisitos: Maven en el PATH, JDK 21 e [Inno Setup 6](https://jrsoftware.org/isinfo.php).

    installer\build-installer.bat

Genera `target\setup\MikuDeluxe-Setup-1.0.2.exe`. La app instalada guarda sus datos en
`%LOCALAPPDATA%\MikuDeluxe` (base de datos e imágenes), porque Program Files no permite escribir.

Si ya usabas la versión de desarrollo, copia `miku_deluxe.db` y la carpeta `imagenes_productos`
a esa carpeta una sola vez para conservar tus productos.

## Uso
1. **Tipo**: elige FIGURA o MERCHANDISING. El código se genera solo (MKU-FIG-0004, MKU-MER-0003...).
2. **Datos**: completa nombre, línea, precio, stock, proveedor y los campos propios del tipo.
3. **Imagen**: pulsa "Seleccionar imagen" (requiere haber elegido el tipo).
4. **Agregar producto**: lo publica en la tienda.
5. Haz clic en una tarjeta para ver su detalle y usar las acciones:
   - **Editar**: el código no cambia.
   - **Avanzar estado**: Ingresado → En Exhibición → Disponible. El paso a Vendido lo hace el sistema al agotarse el stock.
   - **Cambiar estado manualmente**: elige cualquier estado en el selector del detalle. Se respeta que Vendido requiere stock 0 y Disponible requiere stock mayor a 0.
   - **Registrar venta**: descuenta 1 de stock. Al llegar a 0 queda **fuera de stock** automáticamente.
   - **Aplicar oferta**: descuento de 1% a 90% sobre un producto ya publicado. 0 la quita.
   - **Dar de baja**: lo oculta de la tienda, pero conserva el registro y su código. Se puede reactivar.
   - **Eliminar definitivamente**: solo para productos dados de baja.

## Documentación técnica
- `docs/REPORTE_AUDITORIA.md`: qué cumple el proyecto, qué se corrigió y qué queda pendiente.
- `docs/MER.md`: modelo entidad-relación de la base de datos.
- `docs/DIAGRAMA_CLASES.md`: diagrama de clases del modelo.
- `docs/GUIA_DEFENSA.md`: explicación de OOP, MVC y del flujo completo UI → Controlador → Repositorio → DAO → SQLite.

## Estructura
- `model`: `ProductoMiku` (abstracta), `FiguraMiku`, `MerchandisingMiku`, `Proveedor`, `EstadoProducto`, interfaz `IEdicionLimitada`.
- `exception`: `ValidacionException` y `PersistenciaException`.
- `persistence`: `ConexionBD` (incluye migración de bases antiguas), DAOs e implementaciones SQLite.
- `repository`: `ProductoRepository`, puerta de entrada de los controladores.
- `controller`: `MainController` (JavaFX). No contiene SQL.
- `resources/db/schema.sql`: tablas `proveedores` y `productos_miku`, con datos de ejemplo.
- `resources/io/miku01/deluxe/`: vista FXML, hoja de estilos e imagen de fondo.
