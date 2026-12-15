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

    /** Avanza al siguiente estado. Lanza excepción si ya está en 'Vendido'. */
    public void avanzarEstado() {
        this.estado = estado.siguiente();
    }

    /** Aplica un descuento entre 1% y 90% sobre el precio final. */
    public void aplicarOferta(int porcentaje) {
        if (estado == EstadoProducto.VENDIDO) {
            throw new ValidacionException("No se puede ofertar un producto vendido.");
        }
        if (porcentaje < 1 || porcentaje > Validar.OFERTA_MAXIMA) {
            throw new ValidacionException("El descuento debe estar entre 1% y " + Validar.OFERTA_MAXIMA + "%.");
        }
        this.porcentajeOferta = porcentaje;
    }

    public void quitarOferta() {
        this.porcentajeOferta = 0;
    }

    /** Descuenta una unidad del stock. Si llega a 0, el producto queda fuera de stock automáticamente. */
    public void venderUnidad() {
        if (!activo) {
            throw new ValidacionException("El producto " + codigo + " está dado de baja y no se puede vender.");
        }
        if (stock == 0) {
            throw new ValidacionException("No quedan unidades de " + codigo + ".");
        }
        stock--;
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

    public void setStock(int stock) {
        this.stock = Validar.stock(stock);
    }

    public int getPorcentajeOferta() {
        return porcentajeOferta;
    }

    public boolean isActivo() {
        return activo;
    }
}
