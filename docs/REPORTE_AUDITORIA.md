# Reporte de auditoría — TiendaMiku-OOP

Revisión del proyecto contra los criterios de OOP, MVC/JavaFX, persistencia SQLite (DAO/Repository) y orden del repositorio.

## 1. Lo que ya cumplía

| Criterio | Evidencia |
|---|---|
| Atributos privados, tipados y encapsulados | Todas las clases del modelo (`ProductoMiku`, `FiguraMiku`, `MerchandisingMiku`, `Proveedor`) |
| Clase abstracta con subtipos | `ProductoMiku` abstracta; `FiguraMiku` y `MerchandisingMiku` heredan de ella |
| Mínimo 2 subtipos con atributos propios y listas cerradas | Figura: `escala` y `material`; Merchandising: `categoria` y `variante`. Validadas con `List.of(...)` |
| Interfaz de comportamiento común | `IEdicionLimitada`, implementada por `FiguraMiku` |
| Polimorfismo observable | `calcularPrecioFinal()`: Figura +10% (+20% en resina), Merchandising +19% IVA |
| Sobrecarga de constructores | Constructor de alta (sin estado ni oferta) y constructor completo (lectura desde BD) en ambos subtipos y en `Proveedor` |
| Relación 1:N | Un `Proveedor` tiene muchos `ProductoMiku`; cada producto referencia a un proveedor |
| Identificador inmutable con formato validado | `codigo` es `final`, valida con regex `MKU-(FIG|MER)-\d{4}` y se genera automáticamente |
| Máquina de estados | `EstadoProducto` (Ingresado → En Exhibición → Disponible → Vendido), avance manual solo hasta Disponible; `Vendido` se asigna automáticamente cuando el stock llega a 0 y vuelve a Disponible al reabastecer |
| Excepciones específicas | `ValidacionException` y `PersistenciaException` |
| Colecciones tipadas | `List<...>`, `ObservableList<ProductoMiku>`, `FilteredList<ProductoMiku>`. Compilación con `-Xlint:rawtypes,unchecked` sin advertencias |
| Separación MVC | El controlador solo usa `ProductoRepository`; no contiene SQL |
| Consultas parametrizadas | Todas las consultas de `ProductoSqliteDAO` y `ProveedorSqliteDAO` usan `PreparedStatement`; no hay concatenación con datos del usuario |
| Recursos cerrados | `try-with-resources` en todas las operaciones JDBC |
| Filas afectadas verificadas | Inserciones, actualizaciones y eliminaciones comprueban `executeUpdate()` |
| Esquema normalizado | `proveedores` y `productos_miku` con PK, FK y `CHECK` |
| Búsqueda + filtro combinados en tiempo real | `FilteredList` con predicado que combina texto y filtro por tipo (incluye "Todos") |
| KPIs actualizados tras cada operación | `actualizarIndicadores()` se ejecuta en cada recarga |
| Diferenciación visual por estado | Clases CSS por estado en tarjetas y en la tabla |
| Edición con código bloqueado y eliminación confirmada | `txtCodigo` deshabilitado al editar; `Alert` de confirmación antes de eliminar |
| Estética oscura y azul | `deluxe-miku.css` y fondo propio |

## 2. Lo que faltaba (y ya se corrigió)

| Hallazgo | Corrección |
|---|---|
| No había vista de **tabla**; solo tarjetas | Se agregó `TableView` respaldada por `ObservableList` con identificador, tipo, proveedor, estado, valor calculado, stock y nombre. Un selector alterna entre "Vista tienda" y "Vista tabla" |
| La selección de la tabla no se sincronizaba con el detalle | Selección en tabla y en tarjetas comparten el mismo producto seleccionado |
| No se podían registrar **proveedores** desde el flujo | Botón "+ Nuevo" junto al selector de proveedor, con diálogo. `ProveedorDAO` y `ProductoRepository.registrarProveedor` validan nombre, país y no repetir nombres |
| El controlador creaba directamente los DAO concretos | `ProductoRepository.crearSqlite()` es el único punto de creación. El controlador ya no importa `persistence` |
| No había documentación técnica | `docs/` con este reporte, MER, diagrama de clases y guía de defensa |

## 3. Decisiones de diseño (justificadas)

- **Imágenes en una carpeta del proyecto (`imagenes_productos/`), no en `resources/`.** Son archivos que sube el usuario en tiempo de ejecución. Si estuvieran en `resources/`, quedarían empaquetadas en el JAR y no se podrían actualizar desde la aplicación. Se valida que la ruta exista y, si no, se muestra un marcador "SIN IMAGEN" en lugar de fallar.
- **Herencia en una sola tabla (`productos_miku`).** Es la opción más simple para SQLite. Las columnas propias de cada subtipo quedan nulas para el otro tipo; la aplicación lo controla al mapear.
- **Formulario dentro de la vista principal.** La especificación admite "vista principal o secundaria". Un formulario aparte añadía navegación sin aportar más validación.
- **Stock y fuera de stock como dato derivado.** `isFueraDeStock()` se calcula de `stock == 0`, para no tener dos fuentes de verdad.

## 4. Pendiente o limitado (conviene saberlo antes de defender)

- **Sin pruebas automatizadas dentro del repositorio.** Las validaciones, el flujo de estados, las ofertas, la baja y la migración se probaron con programas de prueba fuera del proyecto. Se recomienda agregar JUnit 5 en `src/test/java` como siguiente paso.
- **Los diálogos (proveedor, oferta, confirmaciones) se probaron por su lógica, no con clics reales.** La validación que ejecutan sí está probada en el repositorio.
- **Las imágenes de ejemplo no vienen incluidas.** Los productos de ejemplo no tienen imagen asignada; se pueden agregar desde la aplicación.
- **Si el profesor exige que las vistas estén en archivos FXML separados**, la vista de formulario habría que moverla a su propio `.fxml`. Hoy todo está en `main-view.fxml`.
