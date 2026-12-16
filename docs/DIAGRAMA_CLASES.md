# Diagrama de clases — modelo

```mermaid
classDiagram
    class ProductoMiku {
        <<abstract>>
        -String codigo
        -String nombre
        -String linea
        -double precioBase
        -EstadoProducto estado
        -Proveedor proveedor
        -String rutaImagen
        -int stock
        -int porcentajeOferta
        -boolean activo
        +avanzarEstado()
        +aplicarOferta(int)
        +quitarOferta()
        +venderUnidad()
        +darDeBaja()
        +reactivar()
        +getPrecioConOferta() double
        +isFueraDeStock() boolean
        +getTipo()* String
        +calcularPrecioFinal()* double
        +getResumenAtributos()* String
    }
    class FiguraMiku {
        -String escala
        -String material
        +calcularPrecioFinal() double
        +esEdicionLimitada() boolean
    }
    class MerchandisingMiku {
        -String categoria
        -String variante
        +calcularPrecioFinal() double
    }
    class IEdicionLimitada {
        <<interface>>
        +esEdicionLimitada() boolean
    }
    class Proveedor {
        -int id
        -String nombre
        -String pais
        -String contacto
    }
    class EstadoProducto {
        <<enumeration>>
        INGRESADO
        EN_EXHIBICION
        DISPONIBLE
        VENDIDO
    }

    ProductoMiku <|-- FiguraMiku
    ProductoMiku <|-- MerchandisingMiku
    IEdicionLimitada <|.. FiguraMiku
    ProductoMiku "*" --> "1" Proveedor
    ProductoMiku --> EstadoProducto
```
