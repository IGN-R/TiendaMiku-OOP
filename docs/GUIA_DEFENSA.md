# Guía de defensa técnica — TiendaMiku

## 1. La idea en una frase
Es una tienda de escritorio para figuras y merchandising de Hatsune Miku. Los productos se guardan en SQLite, se muestran en una interfaz JavaFX y las reglas de negocio viven en el modelo, no en la pantalla.

## 2. OOP: cómo lo explico
- **Encapsulamiento:** todos los atributos son `private`. Se cambian solo con setters que validan (por ejemplo, `setStock` rechaza valores negativos).
- **Herencia:** `ProductoMiku` es abstracta y define lo común: código, nombre, precio, estado, proveedor, stock, oferta y baja. `FiguraMiku` y `MerchandisingMiku` agregan lo propio.
- **Polimorfismo:** `calcularPrecioFinal()` se redefine en cada subtipo. La lista `List<ProductoMiku>` puede contener ambos y cada uno calcula su precio con su regla. La vista llama al mismo método sin preguntar el tipo.
- **Interfaz:** `IEdicionLimitada` expresa un comportamiento que puede tener cualquier producto. Hoy solo la implementa `FiguraMiku`, para figuras de resina.
- **Sobrecarga:** los constructores de alta (sin estado) y completo (desde la base de datos) tienen firmas distintas.
- **Enumeración con reglas:** `EstadoProducto.siguiente()` solo avanza. La transición a `Vendido` la hace el sistema cuando el stock llega a 0, y vuelve a `Disponible` cuando se reabastece.
- **Excepciones propias:** `ValidacionException` para datos incorrectos del usuario y `PersistenciaException` para fallas de la base de datos. Así la interfaz puede mostrar mensajes distintos.

## 3. MVC: cómo lo explico
- **Modelo:** las clases de `model/`. No saben nada de pantallas ni de SQL.
- **Vista:** `main-view.fxml` (estructura) y `deluxe-miku.css` (estilo). No contienen lógica.
- **Controlador:** `MainController`. Recibe eventos de la vista, llama al repositorio y actualiza la pantalla. No contiene SQL.

## 4. Capas de persistencia: DAO y Repository
- **DAO** (`ProductoDAO`, `ProveedorDAO`): definen *qué* operaciones de datos existen. Las implementaciones SQLite (`ProductoSqliteDAO`, `ProveedorSqliteDAO`) son las únicas que escriben SQL.
- **Repository** (`ProductoRepository`): es la puerta de entrada para el controlador. Aplica reglas de negocio antes de guardar: código único, regla de stock (no negativo, vendido al llegar a 0), baja antes de eliminar, oferta solo en productos publicados.
- **ConexionBD:** centraliza la URL de SQLite y abre las conexiones con claves foráneas activas. Las migraciones de bases antiguas también están ahí.

## 5. Flujo completo de una acción (ejemplo: "Agregar producto")
1. El usuario elige FIGURA. El controlador llama a `repo.siguienteCodigo("Figura")`, que devuelve `MKU-FIG-0004`.
2. Escribe los datos y pulsa "Agregar producto". `onGuardar()` llama a `construirDesdeFormulario()`.
3. Se crea un `FiguraMiku`. Su constructor valida el código, el nombre, el precio, el stock, la escala y el material. Si algo falla, lanza `ValidacionException`.
4. El controlador llama a `repo.registrar(producto)`. El repositorio verifica que el código no exista y llama a `productoDAO.insertar(producto)`.
5. `ProductoSqliteDAO.insertar` abre una conexión, ejecuta un `PreparedStatement` con parámetros y verifica que se insertó una fila.
6. El controlador recarga la lista desde la base de datos y actualiza tarjetas, tabla, KPIs y detalle.
7. Si hubo un error en cualquier paso, `ejecutarSeguro` muestra una ventana con el mensaje exacto.

**Frase para cerrar la explicación:** "La interfaz nunca toca la base de datos. Pasa por el controlador, luego por el repositorio, luego por el DAO, y solo el DAO escribe SQL con sentencias parametrizadas."

## 6. Preguntas probables y respuestas cortas
- **¿Por qué SQLite?** Por las restricciones de red del laboratorio: no requiere servidor y el archivo viaja con el proyecto.
- **¿Por qué un solo archivo de tabla para los dos tipos?** Es más simple para SQLite. Las columnas de cada tipo quedan nulas para el otro, y el mapeo al objeto correcto se hace en un solo lugar.
- **¿Qué pasa si alguien intenta escribir `' OR 1=1 --` en el nombre?** Se guarda como texto. Las consultas usan parámetros, así que nunca se ejecutan como SQL.
- **¿Por qué "fuera de stock" no es un campo guardado?** Se calcula de `stock == 0`, así no puede quedar desincronizado.
- **¿Qué significa "dar de baja"?** Pone `activo = 0`. El registro y su código se conservan; solo se borra físicamente si ya está dado de baja.
