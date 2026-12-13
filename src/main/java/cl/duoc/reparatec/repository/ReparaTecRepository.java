package cl.duoc.reparatec.repository;

import cl.duoc.reparatec.dao.DuenoDao;
import cl.duoc.reparatec.dao.EquipoDao;
import cl.duoc.reparatec.dao.MySqlCelularDao;
import cl.duoc.reparatec.dao.MySqlConsolaDao;
import cl.duoc.reparatec.dao.MySqlDuenoDao;
import cl.duoc.reparatec.dao.MySqlNotebookDao;
import cl.duoc.reparatec.model.Celular;
import cl.duoc.reparatec.model.Consola;
import cl.duoc.reparatec.model.Dueno;
import cl.duoc.reparatec.model.Equipo;
import cl.duoc.reparatec.model.Notebook;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REPOSITORY — Centraliza TODAS las operaciones del negocio:
 * mantiene en memoria los equipos y los dueños, aplica las reglas que involucran
 * a varios objetos (orden no repetida, descuento R4) y le pide a cada DAO que haga
 * la operación en MySQL. Los controladores solo hablan con esta clase. Sin JavaFX.
 */
public class ReparaTecRepository {

    // Se trabaja con las INTERFACES: el repository no sabe que por debajo hay MySQL
    private final DuenoDao duenoDao;
    private final EquipoDao<Celular> celularDao;
    private final EquipoDao<Notebook> notebookDao;
    private final EquipoDao<Consola> consolaDao;

    private final List<Equipo> equipos = new ArrayList<>();
    private final Map<String, Dueno> duenosPorRut = new HashMap<>();   // RUT -> Dueño (búsqueda directa)

    /** Constructor de uso normal: las implementaciones MySQL. */
    public ReparaTecRepository() {
        this(new MySqlDuenoDao(), new MySqlCelularDao(), new MySqlNotebookDao(), new MySqlConsolaDao());
    }

    /** Constructor que recibe (inyecta) los DAO: permite cambiar la implementación sin tocar esta clase. */
    public ReparaTecRepository(DuenoDao duenoDao, EquipoDao<Celular> celularDao,
                               EquipoDao<Notebook> notebookDao, EquipoDao<Consola> consolaDao) {
        this.duenoDao = duenoDao;
        this.celularDao = celularDao;
        this.notebookDao = notebookDao;
        this.consolaDao = consolaDao;
    }

    // ======================== Lectura ========================

    /** SELECT de las cuatro tablas. Primero los dueños, para conectar cada equipo con el suyo. */
    public void cargar() throws SQLException {
        Map<String, Dueno> duenosLeidos = new HashMap<>();
        List<Equipo> equiposLeidos = new ArrayList<>();
        try {
            for (Dueno dueno : duenoDao.listar()) {
                duenosLeidos.put(dueno.getRut(), dueno);
            }
            equiposLeidos.addAll(celularDao.listar(duenosLeidos));
            equiposLeidos.addAll(notebookDao.listar(duenosLeidos));
            equiposLeidos.addAll(consolaDao.listar(duenosLeidos));
        } catch (IllegalArgumentException e) {
            // Una fila con datos que el modelo no acepta (por ejemplo, cargada a mano en Workbench)
            throw new SQLException("la base de datos tiene un dato inválido. " + e.getMessage(), e);
        }
        // Solo si TODO se leyó bien se reemplaza lo que había en memoria
        duenosPorRut.clear();
        duenosPorRut.putAll(duenosLeidos);
        equipos.clear();
        equipos.addAll(equiposLeidos);
        equipos.sort((a, b) -> a.getNumeroOrden().compareTo(b.getNumeroOrden()));
    }

    /** Copia de la lista de equipos (quien la recibe no puede modificar la del repository). */
    public List<Equipo> listarEquipos() {
        return new ArrayList<>(equipos);
    }

    /** Dueños registrados, ordenados por nombre (para el ComboBox del formulario). */
    public List<Dueno> listarDuenos() {
        List<Dueno> lista = new ArrayList<>(duenosPorRut.values());
        lista.sort((a, b) -> a.getNombreCompleto().compareToIgnoreCase(b.getNombreCompleto()));
        return lista;
    }

    public boolean existeNumeroOrden(String numeroOrden) {
        for (Equipo equipo : equipos) {
            if (equipo.getNumeroOrden().equalsIgnoreCase(numeroOrden.trim())) {
                return true;
            }
        }
        return false;
    }
    public String siguienteNumeroOrden() {
        int mayor = 0;
        for (Equipo equipo : equipos) {
            int numero = Integer.parseInt(equipo.getNumeroOrden().substring(3));
            if (numero > mayor) {
                mayor = numero;
            }
        }
        return String.format("OT-%05d", mayor + 1);
    }

    public boolean existeDueno(String rut) {
        return duenosPorRut.containsKey(rut.trim().toUpperCase());
    }

    /** Cuántos equipos tiene registrados un dueño (para el descuento R4). */
    public int contarEquiposDe(Dueno dueno) {
        int cantidad = 0;
        for (Equipo equipo : equipos) {
            if (equipo.getDueno().getRut().equals(dueno.getRut())) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Costo que se cobra: el del tipo (polimorfismo) con el descuento R4 si corresponde.
     * Se calcula cada vez, así el descuento cambia apenas cambia la cantidad de equipos del dueño.
     */
    public int calcularCostoFinal(Equipo equipo) {
        return equipo.calcularCosto(contarEquiposDe(equipo.getDueno()));
    }

    public boolean tieneDescuento(Equipo equipo) {
        return Equipo.tieneDescuento(contarEquiposDe(equipo.getDueno()));
    }

    // ======================== Escritura ========================

    /**
     * Registra un equipo. Si su dueño es nuevo, primero se registra el dueño.
     * Las reglas se revisan ANTES de escribir en la base, para no dejar datos a medias.
     */
    public void registrar(Equipo equipo, boolean duenoNuevo) throws SQLException {
        if (existeNumeroOrden(equipo.getNumeroOrden())) {
            throw new IllegalArgumentException("Número de orden: " + equipo.getNumeroOrden()
                    + " ya está registrado; use otro.");
        }
        validarDueno(equipo.getDueno(), duenoNuevo);
        if (duenoNuevo) {
            registrarDueno(equipo.getDueno());
        }
        if (equipo instanceof Celular c) {
            celularDao.insertar(c);
        } else if (equipo instanceof Notebook n) {
            notebookDao.insertar(n);
        } else if (equipo instanceof Consola co) {
            consolaDao.insertar(co);
        }
        equipos.add(equipo);                       // 1º la base, 2º la memoria
    }

    /**
     * Reemplaza el equipo original por la versión editada.
     * El número de orden y el tipo no cambian, y el estado no puede retroceder.
     */
    public void actualizar(Equipo original, Equipo editado, boolean duenoNuevo) throws SQLException {
        if (original.getClass() != editado.getClass()) {
            throw new IllegalArgumentException("Tipo: no se puede cambiar el tipo de un equipo registrado.");
        }
        if (!original.getNumeroOrden().equals(editado.getNumeroOrden())) {
            throw new IllegalArgumentException("Número de orden: no se puede modificar una vez registrado.");
        }
        if (!original.puedeCambiarA(editado.getEstado())) {
            throw new IllegalArgumentException("Estado: no puede volver de \"" + original.getEstado()
                    + "\" a \"" + editado.getEstado() + "\".");
        }
        validarDueno(editado.getDueno(), duenoNuevo);
        if (duenoNuevo) {
            registrarDueno(editado.getDueno());
        }
        if (editado instanceof Celular c) {
            celularDao.actualizar(c);
        } else if (editado instanceof Notebook n) {
            notebookDao.actualizar(n);
        } else if (editado instanceof Consola co) {
            consolaDao.actualizar(co);
        }
        int posicion = equipos.indexOf(original);
        if (posicion >= 0) {
            equipos.set(posicion, editado);
        }
    }

    /** DELETE en la tabla del tipo y luego se quita de la lista. El dueño se conserva. */
    public void eliminar(Equipo equipo) throws SQLException {
        if (equipo instanceof Celular c) {
            celularDao.eliminar(c);
        } else if (equipo instanceof Notebook n) {
            notebookDao.eliminar(n);
        } else if (equipo instanceof Consola co) {
            consolaDao.eliminar(co);
        }
        equipos.remove(equipo);
    }

    // ======================== Apoyo ========================

    /** Un dueño nuevo no puede repetir RUT; uno existente debe estar registrado. */
    private void validarDueno(Dueno dueno, boolean duenoNuevo) {
        if (duenoNuevo && existeDueno(dueno.getRut())) {
            throw new IllegalArgumentException("RUT: ya existe un dueño con el RUT " + dueno.getRut()
                    + "; elíjalo en la lista de dueños registrados.");
        }
        if (!duenoNuevo && !existeDueno(dueno.getRut())) {
            throw new IllegalArgumentException("Dueño: el dueño elegido no está registrado.");
        }
    }

    private void registrarDueno(Dueno dueno) throws SQLException {
        duenoDao.insertar(dueno);
        duenosPorRut.put(dueno.getRut(), dueno);
    }
}
