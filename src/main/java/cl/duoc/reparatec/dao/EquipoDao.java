package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Dueno;
import cl.duoc.reparatec.model.Equipo;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * DAO — Contrato: QUÉ operaciones existen sobre una tabla de equipos.
 * <T> = el tipo que se guarda (Celular, Notebook o Consola). Hay un DAO por tabla.
 * Si una operación no puede completarse, lanza SQLException indicando cuál falló.
 */
public interface EquipoDao<T extends Equipo> {

    /**
     * SELECT: todas las filas de la tabla.
     * La tabla solo guarda el RUT del dueño; con el mapa RUT -> Dueño cada equipo
     * queda conectado a su objeto Dueño (colaboración entre objetos).
     */
    List<T> listar(Map<String, Dueno> duenosPorRut) throws SQLException;

    /** INSERT: agrega una fila. */
    void insertar(T equipo) throws SQLException;

    /** UPDATE: reemplaza los datos de la fila con el número de orden del equipo. */
    void actualizar(T equipo) throws SQLException;

    /** DELETE: elimina la fila con el número de orden del equipo. */
    void eliminar(T equipo) throws SQLException;
}
