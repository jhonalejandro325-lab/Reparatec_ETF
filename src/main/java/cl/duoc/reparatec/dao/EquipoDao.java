package cl.duoc.reparatec.dao;

import cl.duoc.reparatec.model.Dueno;
import cl.duoc.reparatec.model.Equipo;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;


public interface EquipoDao<T extends Equipo> {


    List<T> listar(Map<String, Dueno> duenosPorRut) throws SQLException;


    void insertar(T equipo) throws SQLException;


    void actualizar(T equipo) throws SQLException;


    void eliminar(T equipo) throws SQLException;
}
