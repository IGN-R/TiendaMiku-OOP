package io.miku01.deluxe.repository;

import io.miku01.deluxe.exception.ValidacionException;
import io.miku01.deluxe.model.EstadoProducto;
import io.miku01.deluxe.model.ProductoMiku;
import io.miku01.deluxe.model.Proveedor;
import io.miku01.deluxe.persistence.ProductoDAO;
import io.miku01.deluxe.persistence.ProductoSqliteDAO;
import io.miku01.deluxe.persistence.ProveedorDAO;
import io.miku01.deluxe.persistence.ProveedorSqliteDAO;

import java.util.List;

/** Punto de acceso que usan los controladores. Aplica reglas de negocio antes de persistir. */
public class ProductoRepository {

    private static final String PREFIJO_FIGURA = "MKU-FIG-";
    private static final String PREFIJO_MERCH = "MKU-MER-";

    private final ProductoDAO productoDAO;
    private final ProveedorDAO proveedorDAO;

    /** Repositorio con la implementación SQLite. Es el único punto que conoce los DAO concretos. */
    public static ProductoRepository crearSqlite() {
        return new ProductoRepository(new ProductoSqliteDAO(), new ProveedorSqliteDAO());
    }

    public ProductoRepository(ProductoDAO productoDAO, ProveedorDAO proveedorDAO) {
        this.productoDAO = productoDAO;
        this.proveedorDAO = proveedorDAO;
    }

    public List<ProductoMiku> listar() {
        return productoDAO.listarTodos();
    }

    public List<Proveedor> listarProveedores() {
        return proveedorDAO.listarTodos();
    }

    /** Genera el siguiente código de la secuencia: MKU-FIG-0004, MKU-MER-0003, etc. */
    public String siguienteCodigo(String tipo) {
        String prefijo = prefijoPara(tipo);
        return prefijo + String.format("%04d", productoDAO.maxNumeroPorPrefijo(prefijo) + 1);
    }

    /** Registra un proveedor nuevo. No se permiten dos proveedores con el mismo nombre. */
    public Proveedor registrarProveedor(String nombre, String pais, String contacto) {
        boolean repetido = proveedorDAO.listarTodos().stream()
                .anyMatch(pr -> pr.getNombre().equalsIgnoreCase(nombre == null ? "" : nombre.trim()));
        if (repetido) {
            throw new ValidacionException("Ya existe un proveedor llamado " + nombre.trim() + ".");
        }
        Proveedor nuevo = new Proveedor(proveedorDAO.siguienteId(), nombre, pais, contacto);
        proveedorDAO.insertar(nuevo);
        return nuevo;
    }

    public void registrar(ProductoMiku producto) {
        if (productoDAO.buscarPorCodigo(producto.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
        productoDAO.insertar(producto);
    }

    public void actualizar(ProductoMiku producto) {
        ProductoMiku existente = existente(producto.getCodigo());
        if (existente.getEstado() == EstadoProducto.VENDIDO) {
            throw new ValidacionException("Un producto vendido no puede editarse.");
        }
        productoDAO.actualizar(producto);
    }

    /** Solo se elimina definitivamente un producto ya dado de baja y no vendido. */
    public void eliminar(ProductoMiku producto) {
        ProductoMiku existente = existente(producto.getCodigo());
        if (existente.isActivo()) {
            throw new ValidacionException("Da de baja el producto antes de eliminarlo definitivamente.");
        }
        if (existente.getEstado() == EstadoProducto.VENDIDO) {
            throw new ValidacionException("Un producto vendido no puede eliminarse.");
        }
        productoDAO.eliminar(producto.getCodigo());
    }

    public void avanzarEstado(ProductoMiku producto) {
        producto.avanzarEstado();
        productoDAO.actualizar(producto);
    }

    public void aplicarOferta(ProductoMiku producto, int porcentaje) {
        if (!producto.isActivo()) {
            throw new ValidacionException("Reactiva el producto antes de aplicarle una oferta.");
        }
        producto.aplicarOferta(porcentaje);
        productoDAO.actualizar(producto);
    }

    public void quitarOferta(ProductoMiku producto) {
        producto.quitarOferta();
        productoDAO.actualizar(producto);
    }

    public void registrarVenta(ProductoMiku producto) {
        producto.venderUnidad();
        productoDAO.actualizar(producto);
    }

    /** Dar de baja conserva el registro y su código (UID) en la base de datos. */
    public void darDeBaja(ProductoMiku producto) {
        producto.darDeBaja();
        productoDAO.actualizar(producto);
    }

    public void reactivar(ProductoMiku producto) {
        producto.reactivar();
        productoDAO.actualizar(producto);
    }

    private ProductoMiku existente(String codigo) {
        return productoDAO.buscarPorCodigo(codigo)
                .orElseThrow(() -> new ValidacionException("El producto " + codigo + " ya no existe."));
    }

    private static String prefijoPara(String tipo) {
        if ("Figura".equals(tipo)) {
            return PREFIJO_FIGURA;
        }
        if ("Merchandising".equals(tipo)) {
            return PREFIJO_MERCH;
        }
        throw new ValidacionException("Tipo de producto desconocido: " + tipo);
    }
}
