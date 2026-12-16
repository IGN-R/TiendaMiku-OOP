package io.miku01.deluxe.persistence;

import io.miku01.deluxe.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

/** Gestiona la conexión JDBC a SQLite, la migración de bases antiguas y el esquema inicial. */
public final class ConexionBD {

    static {
        // Carga explícita del driver: necesaria dentro de un paquete instalable.
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver de SQLite (sqlite-jdbc).", e);
        }
    }


    private ConexionBD() {
    }

    /** Devuelve una conexión nueva con las claves foráneas activadas. Cerrarla es responsabilidad del llamador. */
    public static Connection obtener() {
        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:sqlite:" + DirectorioDatos.raiz().resolve("miku_deluxe.db"));
            try (Statement st = con.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
            return con;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a la base de datos: " + e.getMessage(), e);
        }
    }

    /**
     * Prepara la base de datos: añade columnas nuevas a una base antigua (sin perder datos)
     * y luego crea las tablas y los datos iniciales. Es seguro ejecutarlo varias veces.
     */
    public static void inicializar() {
        String script = leerSchema();
        try (Connection con = obtener()) {
            migrarProductos(con);
            ejecutarScript(con, script);
            repararEstados(con);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al inicializar la base de datos: " + e.getMessage(), e);
        }
    }

    /** Bases creadas con la versión anterior no tienen stock, oferta ni baja: se añaden con valores por defecto. */
    private static void migrarProductos(Connection con) throws SQLException {
        Set<String> columnas = new HashSet<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(productos_miku)")) {
            while (rs.next()) {
                columnas.add(rs.getString("name"));
            }
        }
        if (columnas.isEmpty()) {
            return; // la tabla aún no existe: se creará con el schema
        }
        agregarColumnaSiFalta(con, columnas, "stock", "INTEGER NOT NULL DEFAULT 1");
        agregarColumnaSiFalta(con, columnas, "porcentaje_oferta", "INTEGER NOT NULL DEFAULT 0");
        agregarColumnaSiFalta(con, columnas, "activo", "INTEGER NOT NULL DEFAULT 1");
    }

    /**
     * Corrige datos incoherentes guardados en versiones anteriores:
     * un producto sin stock no puede estar Disponible, y uno con stock no puede estar Vendido.
     */
    private static void repararEstados(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate("UPDATE productos_miku SET estado = 'Vendido' WHERE stock = 0 AND estado = 'Disponible'");
            st.executeUpdate("UPDATE productos_miku SET estado = 'Disponible' WHERE stock > 0 AND estado = 'Vendido'");
        }
    }

    private static void agregarColumnaSiFalta(Connection con, Set<String> columnas, String nombre, String definicion)
            throws SQLException {
        if (!columnas.contains(nombre)) {
            try (Statement st = con.createStatement()) {
                st.execute("ALTER TABLE productos_miku ADD COLUMN " + nombre + " " + definicion);
            }
        }
    }

    private static void ejecutarScript(Connection con, String script) throws SQLException {
        try (Statement st = con.createStatement()) {
            for (String sentencia : script.split(";")) {
                String sql = sentencia.trim();
                if (!sql.isEmpty()) {
                    st.execute(sql);
                }
            }
        }
    }

    private static String leerSchema() {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db/schema.sql")) {
            if (in == null) {
                throw new PersistenciaException("No se encontró db/schema.sql en resources.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer db/schema.sql: " + e.getMessage(), e);
        }
    }
}
