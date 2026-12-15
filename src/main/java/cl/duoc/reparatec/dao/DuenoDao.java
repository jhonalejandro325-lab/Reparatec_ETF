package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Dueno;

import java.sql.SQLException;
import java.util.List;


public interface DuenoDao {

    List<Dueno> listar() throws SQLException;

    void insertar(Dueno dueno) throws SQLException;
}
