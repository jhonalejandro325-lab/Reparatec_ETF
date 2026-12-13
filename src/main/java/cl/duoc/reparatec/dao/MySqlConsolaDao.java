package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Consola;
import cl.duoc.reparatec.model.Dueno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO — CÓMO se guardan las consolas: en la tabla `consola` de MySQL, con JDBC.
 */
public class MySqlConsolaDao implements EquipoDao<Consola> {

    private static final String SQL_LISTAR =
            "SELECT numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno, "
            + "plataforma, numero_controles FROM consola ORDER BY numero_orden";
    private static final String SQL_INSERTAR =
            "INSERT INTO consola (numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno, "
            + "plataforma, numero_controles) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE consola SET marca = ?, modelo = ?, anio_fabricacion = ?, estado = ?, rut_dueno = ?, "
            + "plataforma = ?, numero_controles = ? WHERE numero_orden = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM consola WHERE numero_orden = ?";

    @Override
    public List<Consola> listar(Map<String, Dueno> duenosPorRut) throws SQLException {
        List<Consola> consolas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                consolas.add(new Consola(
                        rs.getString("numero_orden"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio_fabricacion"),
                        duenosPorRut.get(rs.getString("rut_dueno")),
                        rs.getString("estado"),
                        rs.getString("plataforma"),
                        rs.getInt("numero_controles")));
            }
        } catch (SQLException e) {
            throw new SQLException("no se pudieron leer las consolas (" + e.getMessage() + ")", e);
        }
        return consolas;
    }

    @Override
    public void insertar(Consola consola) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, consola.getNumeroOrden());
            ps.setString(2, consola.getMarca());
            ps.setString(3, consola.getModelo());
            ps.setInt(4, consola.getAnioFabricacion());
            ps.setString(5, consola.getEstado());
            ps.setString(6, consola.getDueno().getRut());
            ps.setString(7, consola.getPlataforma());
            ps.setInt(8, consola.getNumeroControles());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("no se pudo registrar la consola (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo registrar la consola " + consola.getNumeroOrden() + ".");
        }
    }

    @Override
    public void actualizar(Consola consola) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, consola.getMarca());
            ps.setString(2, consola.getModelo());
            ps.setInt(3, consola.getAnioFabricacion());
            ps.setString(4, consola.getEstado());
            ps.setString(5, consola.getDueno().getRut());
            ps.setString(6, consola.getPlataforma());
            ps.setInt(7, consola.getNumeroControles());
            ps.setString(8, consola.getNumeroOrden());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("no se pudo actualizar la consola (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo actualizar: no existe una consola con orden "
                    + consola.getNumeroOrden() + ".");
        }
    }

    @Override
    public void eliminar(Consola consola) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, consola.getNumeroOrden());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("no se pudo eliminar la consola (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo eliminar: no existe una consola con orden "
                    + consola.getNumeroOrden() + ".");
        }
    }
}
