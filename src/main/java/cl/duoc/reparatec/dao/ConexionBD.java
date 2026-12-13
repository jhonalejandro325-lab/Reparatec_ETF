package cl.duoc.reparatec.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Entrega conexiones a la base de datos MySQL "reparatec" (contenedor Docker, puerto 3309).
 * Es el ÚNICO lugar del proyecto que sabe dónde está la base y con qué usuario se entra.
 *
 * OJO: la clave está escrita aquí para simplificar el aprendizaje en el computador local.
 * En un proyecto real va FUERA del código: variables de entorno o un archivo ignorado por Git.
 */
public final class ConexionBD {

    // String de conexión: jdbc:mysql://<servidor>:<puerto>/<base de datos>
    private static final String URL = "jdbc:mysql://localhost:3309/reparatec";
    private static final String USUARIO = "reparatec_app";   // la app NO usa root
    private static final String CLAVE = "Reparatec2026";     // igual a MYSQL_PASSWORD de docker-compose.yml

    private ConexionBD() {
        // clase de utilidad: no se instancia
    }

    /** Abre una conexión nueva. Quien la pide debe cerrarla (try-with-resources o cerrar()). */
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /**
     * Cierra una conexión si está abierta. Los DAO usan try-with-resources, que cierra solo;
     * este método queda disponible para cuando se abre una conexión sin ese bloque.
     */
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
