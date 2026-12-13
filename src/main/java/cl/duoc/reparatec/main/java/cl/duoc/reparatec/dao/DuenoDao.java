package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Dueno;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO — Contrato: QUÉ operaciones existen sobre la tabla dueno.
 * La aplicación solo necesita leer los dueños y registrar nuevos.
 */
public interface DuenoDao {

    /** SELECT: todos los dueños. */
    List<Dueno> listar() throws SQLException;

    /** INSERT: agrega un dueño nuevo. */
    void insertar(Dueno dueno) throws SQLException;
}
