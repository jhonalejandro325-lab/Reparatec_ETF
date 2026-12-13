package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Celular;
import cl.duoc.reparatec.model.Dueno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO — CÓMO se guardan los celulares: en la tabla `celular` de MySQL, con JDBC.
 */
public class MySqlCelularDao implements EquipoDao<Celular> {

    private static final String SQL_LISTAR =
            "SELECT numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno, "
            + "almacenamiento_gb, pantalla_trizada, respaldo_solicitado FROM celular ORDER BY numero_orden";
    private static final String SQL_INSERTAR =
            "INSERT INTO celular (numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno, "
            + "almacenamiento_gb, pantalla_trizada, respaldo_solicitado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE celular SET marca = ?, modelo = ?, anio_fabricacion = ?, estado = ?, rut_dueno = ?, "
            + "almacenamiento_gb = ?, pantalla_trizada = ?, respaldo_solicitado = ? WHERE numero_orden = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM celular WHERE numero_orden = ?";

    @Override
    public List<Celular> listar(Map<String, Dueno> duenosPorRut) throws SQLException {
        List<Celular> celulares = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                celulares.add(new Celular(
                        rs.getString("numero_orden"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio_fabricacion"),
                        duenosPorRut.get(rs.getString("rut_dueno")),   // el objeto Dueño de ese RUT
                        rs.getString("estado"),
                        rs.getInt("almacenamiento_gb"),
                        rs.getBoolean("pantalla_trizada"),
                        rs.getBoolean("respaldo_solicitado")));
            }
        } catch (SQLException e) {
            throw new SQLException("no se pudieron leer los celulares (" + e.getMessage() + ")", e);
        }
        return celulares;
    }

    @Override
    public void insertar(Celular celular) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, celular.getNumeroOrden());
            ps.setString(2, celular.getMarca());
            ps.setString(3, celular.getModelo());
            ps.setInt(4, celular.getAnioFabricacion());
            ps.setString(5, celular.getEstado());
            ps.setString(6, celular.getDueno().getRut());
            ps.setInt(7, celular.getAlmacenamientoGb());
            ps.setBoolean(8, celular.isPantallaTrizada());
            ps.setBoolean(9, celular.isRespaldoSolicitado());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("no se pudo registrar el celular (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo registrar el celular " + celular.getNumeroOrden() + ".");
        }
    }

    @Override
    public void actualizar(Celular celular) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, celular.getMarca());
            ps.setString(2, celular.getModelo());
            ps.setInt(3, celular.getAnioFabricacion());
            ps.setString(4, celular.getEstado());
            ps.setString(5, celular.getDueno().getRut());
            ps.setInt(6, celular.getAlmacenamientoGb());
            ps.setBoolean(7, celular.isPantallaTrizada());
            ps.setBoolean(8, celular.isRespaldoSolicitado());
            ps.setString(9, celular.getNumeroOrden());          // WHERE: la fila que se modifica
            filas = ps.executeUpdate();                          // cuántas filas modificó
        } catch (SQLException e) {
            throw new SQLException("no se pudo actualizar el celular (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo actualizar: no existe un celular con orden "
                    + celular.getNumeroOrden() + ".");
        }
    }

    @Override
    public void eliminar(Celular celular) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, celular.getNumeroOrden());
            filas = ps.executeUpdate();                          // cuántas filas borró
        } catch (SQLException e) {
            throw new SQLException("no se pudo eliminar el celular (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo eliminar: no existe un celular con orden "
                    + celular.getNumeroOrden() + ".");
        }
    }
}
