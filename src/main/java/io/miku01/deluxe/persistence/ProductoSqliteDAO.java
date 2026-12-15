package io.miku01.deluxe.persistence;

import io.miku01.deluxe.exception.PersistenciaException;
import io.miku01.deluxe.model.EstadoProducto;
import io.miku01.deluxe.model.FiguraMiku;
import io.miku01.deluxe.model.MerchandisingMiku;
import io.miku01.deluxe.model.ProductoMiku;
import io.miku01.deluxe.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación SQLite de ProductoDAO. Todas las consultas usan PreparedStatement. */
public class ProductoSqliteDAO implements ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT p.codigo, p.tipo, p.nombre, p.linea, p.precio_base, p.estado, p.ruta_imagen, "
            + "p.stock, p.porcentaje_oferta, p.activo, p.escala, p.material, p.categoria, p.variante, "
            + "pr.id AS prov_id, pr.nombre AS prov_nombre, pr.pais AS prov_pais, pr.contacto AS prov_contacto "
            + "FROM productos_miku p JOIN proveedores pr ON pr.id = p.proveedor_id ";

    @Override
    public List<ProductoMiku> listarTodos() {
        String sql = SELECT_BASE + "ORDER BY p.codigo";
        List<ProductoMiku> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar productos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<ProductoMiku> buscarPorCodigo(String codigo) {
        String sql = SELECT_BASE + "WHERE p.codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el producto " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public int maxNumeroPorPrefijo(String prefijo) {
        String sql = "SELECT codigo FROM productos_miku WHERE codigo LIKE ?";
        int maximo = 0;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefijo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try {
                        int numero = Integer.parseInt(rs.getString(1).substring(prefijo.length()));
                        maximo = Math.max(maximo, numero);
                    } catch (NumberFormatException ignorado) {
                        // código con formato distinto: no cuenta para la secuencia
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al calcular el siguiente código: " + e.getMessage(), e);
        }
        return maximo;
    }

    @Override
    public void insertar(ProductoMiku p) {
        String sql = "INSERT INTO productos_miku (codigo, tipo, nombre, linea, precio_base, estado, proveedor_id, "
                + "ruta_imagen, stock, porcentaje_oferta, activo, escala, material, categoria, variante) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getTipo());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getLinea());
            ps.setDouble(5, p.getPrecioBase());
            ps.setString(6, p.getEstado().getEtiqueta());
            ps.setInt(7, p.getProveedor().getId());
            ps.setString(8, p.getRutaImagen());
            ps.setInt(9, p.getStock());
            ps.setInt(10, p.getPorcentajeOferta());
            ps.setInt(11, p.isActivo() ? 1 : 0);
            asignarAtributos(ps, p, 12);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo guardar el producto " + p.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el producto " + p.getCodigo() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(ProductoMiku p) {
        String sql = "UPDATE productos_miku SET nombre = ?, linea = ?, precio_base = ?, estado = ?, "
                + "proveedor_id = ?, ruta_imagen = ?, stock = ?, porcentaje_oferta = ?, activo = ?, "
                + "escala = ?, material = ?, categoria = ?, variante = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getLinea());
            ps.setDouble(3, p.getPrecioBase());
            ps.setString(4, p.getEstado().getEtiqueta());
            ps.setInt(5, p.getProveedor().getId());
            ps.setString(6, p.getRutaImagen());
            ps.setInt(7, p.getStock());
            ps.setInt(8, p.getPorcentajeOferta());
            ps.setInt(9, p.isActivo() ? 1 : 0);
            asignarAtributos(ps, p, 10);
            ps.setString(14, p.getCodigo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No existe el producto " + p.getCodigo() + " en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el producto " + p.getCodigo() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM productos_miku WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No existe el producto " + codigo + " en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el producto " + codigo + ": " + e.getMessage(), e);
        }
    }

    /** Escribe las 4 columnas específicas de cada subtipo, empezando en el índice indicado. */
    private void asignarAtributos(PreparedStatement ps, ProductoMiku p, int inicio) throws SQLException {
        if (p instanceof FiguraMiku figura) {
            ps.setString(inicio, figura.getEscala());
            ps.setString(inicio + 1, figura.getMaterial());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
        } else if (p instanceof MerchandisingMiku merch) {
            ps.setNull(inicio, Types.VARCHAR);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, merch.getCategoria());
            ps.setString(inicio + 3, merch.getVariante());
        }
    }

    /** Convierte una fila de la consulta en el subtipo correcto. */
    private ProductoMiku mapear(ResultSet rs) throws SQLException {
        Proveedor proveedor = new Proveedor(rs.getInt("prov_id"), rs.getString("prov_nombre"),
                rs.getString("prov_pais"), rs.getString("prov_contacto"));
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String linea = rs.getString("linea");
        double precio = rs.getDouble("precio_base");
        EstadoProducto estado = EstadoProducto.desdeEtiqueta(rs.getString("estado"));
        String ruta = rs.getString("ruta_imagen");
        int stock = rs.getInt("stock");
        int oferta = rs.getInt("porcentaje_oferta");
        boolean activo = rs.getInt("activo") == 1;

        if ("Figura".equals(rs.getString("tipo"))) {
            return new FiguraMiku(codigo, nombre, linea, precio, estado, proveedor, ruta, stock, oferta, activo,
                    rs.getString("escala"), rs.getString("material"));
        }
        return new MerchandisingMiku(codigo, nombre, linea, precio, estado, proveedor, ruta, stock, oferta, activo,
                rs.getString("categoria"), rs.getString("variante"));
    }
}
