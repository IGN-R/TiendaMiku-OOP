package io.miku01.deluxe.model;

import io.miku01.deluxe.exception.ValidacionException;

import java.util.List;

/** Figura coleccionable de Hatsune Miku. */
public class FiguraMiku extends ProductoMiku implements IEdicionLimitada {

    public static final List<String> ESCALAS = List.of("Nendoroid", "1/4", "1/7", "1/8");
    public static final List<String> MATERIALES = List.of("PVC", "ABS", "Resina");

    private String escala;
    private String material;

    /** Producto recién ingresado: estado inicial, sin oferta y publicado. */
    public FiguraMiku(String codigo, String nombre, String linea, double precioBase,
                      Proveedor proveedor, String rutaImagen, int stock, String escala, String material) {
        this(codigo, nombre, linea, precioBase, EstadoProducto.INGRESADO, proveedor, rutaImagen,
                stock, 0, true, escala, material);
    }

    /** Constructor completo, usado al leer desde la base de datos. */
    public FiguraMiku(String codigo, String nombre, String linea, double precioBase,
                      EstadoProducto estado, Proveedor proveedor, String rutaImagen, int stock,
                      int porcentajeOferta, boolean activo, String escala, String material) {
        super(codigo, nombre, linea, precioBase, estado, proveedor, rutaImagen, stock, porcentajeOferta, activo);
        if (!codigo.trim().startsWith("MKU-FIG-")) {
            throw new ValidacionException("El código de una figura debe empezar con MKU-FIG-.");
        }
        this.escala = Validar.enLista(escala, ESCALAS, "La escala");
        this.material = Validar.enLista(material, MATERIALES, "El material");
    }

    public String getEscala() {
        return escala;
    }

    public void setEscala(String escala) {
        this.escala = Validar.enLista(escala, ESCALAS, "La escala");
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = Validar.enLista(material, MATERIALES, "El material");
    }

    @Override
    public String getTipo() {
        return "Figura";
    }

    /** Regla: recargo de coleccionista de 10%, o 20% si es de resina (edición limitada). */
    @Override
    public double calcularPrecioFinal() {
        double recargo = esEdicionLimitada() ? 0.20 : 0.10;
        return getPrecioBase() * (1 + recargo);
    }

    @Override
    public String getResumenAtributos() {
        return "Escala " + escala + " · " + material;
    }

    @Override
    public boolean esEdicionLimitada() {
        return "Resina".equals(material);
    }
}
