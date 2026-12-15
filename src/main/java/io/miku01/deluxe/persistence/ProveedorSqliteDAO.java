package io.miku01.deluxe.persistence;

import io.miku01.deluxe.exception.PersistenciaException;
import io.miku01.deluxe.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
}
