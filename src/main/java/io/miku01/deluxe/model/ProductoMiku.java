package io.miku01.deluxe.model;

import io.miku01.deluxe.exception.ValidacionException;

import java.util.regex.Pattern;

/** Entidad base de todo producto del catálogo. */
public abstract class ProductoMiku {

    private static final Pattern PATRON_CODIGO = Pattern.compile("MKU-(FIG|MER)-\\d{4}");

    private final String codigo;
    private String nombre;
    private String linea;
    private double precioBase;
    private EstadoProducto estado;
    private Proveedor proveedor;
    private String rutaImagen;
    private int stock;
    private int porcentajeOferta;
    private boolean activo;

    protected ProductoMiku(String codigo, String nombre, String linea, double precioBase,
                           EstadoProducto estado, Proveedor proveedor, String rutaImagen,
                           int stock, int porcentajeOferta, boolean activo) {
        this.codigo = validarCodigo(codigo);
        this.nombre = Validar.texto(nombre, "nombre");
        this.linea = Validar.texto(linea, "línea");
        this.precioBase = Validar.precio(precioBase);
        if (estado == null) {
            throw new ValidacionException("El estado del producto es obligatorio.");
        }
        this.estado = estado;
        this.proveedor = validarProveedor(proveedor);
        this.rutaImagen = rutaImagen == null ? "" : rutaImagen.trim();
        this.stock = Validar.stock(stock);
        this.porcentajeOferta = Validar.oferta(porcentajeOferta);
        this.activo = activo;
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new ValidacionException("El código debe tener formato MKU-FIG-0001 o MKU-MER-0001.");
        }
        return codigo.trim();
    }

    private static Proveedor validarProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new ValidacionException("Debes asociar un proveedor al producto.");
        }
        return proveedor;
    }

    /**
     * Solo permite avanzar manualmente de Ingresado a En Exhibición y de En Exhibición a Disponible.
     * El paso a Vendido lo hace el sistema cuando el stock llega a 0.
     */
    public boolean puedeAvanzarEstado() {
        return estado == EstadoProducto.INGRESADO || estado == EstadoProducto.EN_EXHIBICION;
    }

    public void avanzarEstado() {
        if (estado == EstadoProducto.VENDIDO) {
            throw new ValidacionException("El producto está vendido. Reabastécelo (edítalo con stock) para volver a exhibirlo.");
        }
        if (estado == EstadoProducto.DISPONIBLE) {
            throw new ValidacionException("Un producto disponible pasa a vendido solo cuando se agota su stock.");
        }
        EstadoProducto siguiente = estado.siguiente();
        if (siguiente == EstadoProducto.DISPONIBLE && stock == 0) {
            throw new ValidacionException("Agrega stock antes de marcar " + codigo + " como disponible.");
        }
        this.estado = siguiente;
    }

    /**
     * Cambio manual de estado (para corregir o gestionar el estado sin depender del avance automático).
     * Se respetan las dos reglas de coherencia: VENDIDO solo con stock 0; DISPONIBLE solo con stock mayor a 0.
     */
    public void cambiarEstado(EstadoProducto nuevo) {
        if (nuevo == null) {
            throw new ValidacionException("Elige un estado.");
        }
        if (nuevo == EstadoProducto.VENDIDO && stock > 0) {
            throw new ValidacionException("Para marcar como vendido, el stock debe estar en 0 (tiene " + stock + ").");
        }
        if (nuevo == EstadoProducto.DISPONIBLE && stock == 0) {
            throw new ValidacionException("Para marcar como disponible, el producto necesita stock.");
        }
        this.estado = nuevo;
    }

    /**
     * Regla de stock y estado:
     * - si el stock llega a 0 desde un valor mayor, el producto pasa a VENDIDO;
     * - si un producto VENDIDO recibe stock, vuelve a DISPONIBLE (reabastecimiento).
     */
    public void aplicarReglaStock(int stockAnterior) {
        if (stock == 0 && (stockAnterior > 0 || estado == EstadoProducto.DISPONIBLE)) {
            this.estado = EstadoProducto.VENDIDO;
        } else if (stock > 0 && estado == EstadoProducto.VENDIDO) {
            this.estado = EstadoProducto.DISPONIBLE;
        }
    }

    /** Aplica un descuento entre 1% y 90% sobre el precio final. */
    public void aplicarOferta(int porcentaje) {
        if (porcentaje < 1 || porcentaje > Validar.OFERTA_MAXIMA) {
            throw new ValidacionException("El descuento debe estar entre 1% y " + Validar.OFERTA_MAXIMA + "%.");
        }
        this.porcentajeOferta = porcentaje;
    }

    public void quitarOferta() {
        this.porcentajeOferta = 0;
    }

    /** Descuenta una unidad. Si el stock llega a 0, el producto pasa a VENDIDO automáticamente. */
    public void venderUnidad() {
        if (!activo) {
            throw new ValidacionException("El producto " + codigo + " está dado de baja y no se puede vender.");
        }
        if (stock == 0) {
            throw new ValidacionException("No quedan unidades de " + codigo + ".");
        }
        int anterior = stock;
        stock--;
        aplicarReglaStock(anterior);
    }

    public void darDeBaja() {
        if (!activo) {
            throw new ValidacionException("El producto " + codigo + " ya está dado de baja.");
        }
        this.activo = false;
    }

    public void reactivar() {
        this.activo = true;
    }

    public abstract String getTipo();

    /** Cada subtipo aplica su propia regla de precio. */
    public abstract double calcularPrecioFinal();

    public abstract String getResumenAtributos();

    /** Precio final después de aplicar la oferta vigente (si la hay). */
    public double getPrecioConOferta() {
        return calcularPrecioFinal() * (100 - porcentajeOferta) / 100.0;
    }

    public boolean isEnOferta() {
        return porcentajeOferta > 0;
    }

    /** Derivado automáticamente: no hay unidades disponibles. */
    public boolean isFueraDeStock() {
        return stock == 0;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validar.texto(nombre, "nombre");
    }

    public String getLinea() {
        return linea;
    }

    public void setLinea(String linea) {
        this.linea = Validar.texto(linea, "línea");
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = Validar.precio(precioBase);
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = validarProveedor(proveedor);
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen == null ? "" : rutaImagen.trim();
    }

    public int getStock() {
        return stock;
    }

    /** Cambia el stock validando que no sea negativo y aplicando la regla de estado. */
    public void setStock(int nuevoStock) {
        int anterior = this.stock;
        this.stock = Validar.stock(nuevoStock);
        aplicarReglaStock(anterior);
    }

    public int getPorcentajeOferta() {
        return porcentajeOferta;
    }

    public boolean isActivo() {
        return activo;
    }
}
