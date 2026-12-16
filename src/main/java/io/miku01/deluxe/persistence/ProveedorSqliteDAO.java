package io.miku01.deluxe.persistence;

import io.miku01.deluxe.exception.PersistenciaException;
import io.miku01.deluxe.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación SQLite de ProveedorDAO. Todas las consultas usan PreparedStatement. */
public class ProveedorSqliteDAO implements ProveedorDAO {

    @Override
    public List<Proveedor> listarTodos() {
        String sql = "SELECT id, nombre, pais, contacto FROM proveedores ORDER BY nombre";
        List<Proveedor> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Proveedor(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("pais"), rs.getString("contacto")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar proveedores: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public int siguienteId() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM proveedores";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al calcular el id del proveedor: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Proveedor p) {
        String sql = "INSERT INTO proveedores (id, nombre, pais, contacto) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getPais());
            ps.setString(4, p.getContacto());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo guardar el proveedor " + p.getNombre() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el proveedor: " + e.getMessage(), e);
        }
    }
}
