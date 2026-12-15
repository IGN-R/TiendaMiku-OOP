package io.miku01.deluxe.model;

import io.miku01.deluxe.exception.ValidacionException;

import java.util.List;

/** Merchandising oficial: peluches, ropa, llaveros, etc. */
public class MerchandisingMiku extends ProductoMiku {

    public static final List<String> CATEGORIAS = List.of("Peluche", "Llavero", "Ropa", "Accesorio", "Papelería");

    private String categoria;
    private String variante;

    /** Producto recién ingresado: estado inicial, sin oferta y publicado. */
    public MerchandisingMiku(String codigo, String nombre, String linea, double precioBase,
                             Proveedor proveedor, String rutaImagen, int stock, String categoria, String variante) {
        this(codigo, nombre, linea, precioBase, EstadoProducto.INGRESADO, proveedor, rutaImagen,
                stock, 0, true, categoria, variante);
    }

    /** Constructor completo, usado al leer desde la base de datos. */
    public MerchandisingMiku(String codigo, String nombre, String linea, double precioBase,
                             EstadoProducto estado, Proveedor proveedor, String rutaImagen, int stock,
                             int porcentajeOferta, boolean activo, String categoria, String variante) {
        super(codigo, nombre, linea, precioBase, estado, proveedor, rutaImagen, stock, porcentajeOferta, activo);
        if (!codigo.trim().startsWith("MKU-MER-")) {
            throw new ValidacionException("El código de merchandising debe empezar con MKU-MER-.");
        }
        this.categoria = Validar.enLista(categoria, CATEGORIAS, "La categoría");
        this.variante = Validar.texto(variante, "variante o talla");
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = Validar.enLista(categoria, CATEGORIAS, "La categoría");
    }

    public String getVariante() {
        return variante;
    }

    public void setVariante(String variante) {
        this.variante = Validar.texto(variante, "variante o talla");
    }

    @Override
    public String getTipo() {
        return "Merchandising";
    }

    /** Regla: el merchandising se vende con IVA del 19% incluido. */
    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() * 1.19;
    }

    @Override
    public String getResumenAtributos() {
        return categoria + " · " + variante;
    }
}
