package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Dueno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO — CÓMO se guardan los dueños: en la tabla `dueno` de MySQL, con JDBC.
 */
public class MySqlDuenoDao implements DuenoDao {

    // Las sentencias SQL, en un solo lugar. Los "?" se reemplazan con setXxx(...):
    // así los datos NUNCA se pegan dentro del texto SQL (evita inyección SQL).
    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono FROM dueno ORDER BY nombre_completo";
    private static final String SQL_INSERTAR =
            "INSERT INTO dueno (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Dueno> listar() throws SQLException {
        List<Dueno> duenos = new ArrayList<>();
        // try-with-resources: conexión, sentencia y resultado se cierran solos, aunque haya error
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {                                  // una vuelta por cada fila
                duenos.add(new Dueno(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new SQLException("no se pudieron leer los dueños (" + e.getMessage() + ")", e);
        }
        return duenos;
    }

    @Override
    public void insertar(Dueno dueno) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, dueno.getRut());
            ps.setString(2, dueno.getNombreCompleto());
            ps.setString(3, dueno.getTelefono());
            filas = ps.executeUpdate();                          // cuántas filas agregó
        } catch (SQLException e) {
            throw new SQLException("no se pudo registrar el dueño (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo registrar el dueño " + dueno.getRut() + ".");
        }
    }
}
