package cl.duoc.reparatec.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {

    // String de conexión: jdbc:mysql://<servidor>:<puerto>/<base de datos>
    private static final String URL = "jdbc:mysql://localhost:3012/reparatec";
    private static final String USUARIO = "reparatec_app";   // la app NO usa root
    private static final String CLAVE = "Reparatec2026";     // igual a MYSQL_PASSWORD de docker-compose.yml

    private ConexionBD() {
        // clase de utilidad: no se instancia
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // Al cerrar no hay nada más que hacer: la conexión ya no se usará
            }
        }
    }
}
