package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Dueno;
import cl.duoc.reparatec.model.Notebook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO — CÓMO se guardan los notebooks: en la tabla `notebook` de MySQL, con JDBC.
 */
public class MySqlNotebookDao implements EquipoDao<Notebook> {

    private static final String SQL_LISTAR =
            "SELECT numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno, "
            + "ram_gb, sistema_operativo, respaldo_solicitado FROM notebook ORDER BY numero_orden";
    private static final String SQL_INSERTAR =
            "INSERT INTO notebook (numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno, "
            + "ram_gb, sistema_operativo, respaldo_solicitado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE notebook SET marca = ?, modelo = ?, anio_fabricacion = ?, estado = ?, rut_dueno = ?, "
            + "ram_gb = ?, sistema_operativo = ?, respaldo_solicitado = ? WHERE numero_orden = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM notebook WHERE numero_orden = ?";

    @Override
    public List<Notebook> listar(Map<String, Dueno> duenosPorRut) throws SQLException {
        List<Notebook> notebooks = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                notebooks.add(new Notebook(
                        rs.getString("numero_orden"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio_fabricacion"),
                        duenosPorRut.get(rs.getString("rut_dueno")),
                        rs.getString("estado"),
                        rs.getInt("ram_gb"),
                        rs.getString("sistema_operativo"),
                        rs.getBoolean("respaldo_solicitado")));
            }
        } catch (SQLException e) {
            throw new SQLException("no se pudieron leer los notebooks (" + e.getMessage() + ")", e);
        }
        return notebooks;
    }

    @Override
    public void insertar(Notebook notebook) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, notebook.getNumeroOrden());
            ps.setString(2, notebook.getMarca());
            ps.setString(3, notebook.getModelo());
            ps.setInt(4, notebook.getAnioFabricacion());
            ps.setString(5, notebook.getEstado());
            ps.setString(6, notebook.getDueno().getRut());
            ps.setInt(7, notebook.getRamGb());
            ps.setString(8, notebook.getSistemaOperativo());
            ps.setBoolean(9, notebook.isRespaldoSolicitado());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("no se pudo registrar el notebook (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo registrar el notebook " + notebook.getNumeroOrden() + ".");
        }
    }

    @Override
    public void actualizar(Notebook notebook) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, notebook.getMarca());
            ps.setString(2, notebook.getModelo());
            ps.setInt(3, notebook.getAnioFabricacion());
            ps.setString(4, notebook.getEstado());
            ps.setString(5, notebook.getDueno().getRut());
            ps.setInt(6, notebook.getRamGb());
            ps.setString(7, notebook.getSistemaOperativo());
            ps.setBoolean(8, notebook.isRespaldoSolicitado());
            ps.setString(9, notebook.getNumeroOrden());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("no se pudo actualizar el notebook (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo actualizar: no existe un notebook con orden "
                    + notebook.getNumeroOrden() + ".");
        }
    }

    @Override
    public void eliminar(Notebook notebook) throws SQLException {
        int filas;
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, notebook.getNumeroOrden());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("no se pudo eliminar el notebook (" + e.getMessage() + ")", e);
        }
        if (filas == 0) {
            throw new SQLException("no se pudo eliminar: no existe un notebook con orden "
                    + notebook.getNumeroOrden() + ".");
        }
    }
}
