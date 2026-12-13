package cl.duoc.reparatec.controller;

import cl.duoc.reparatec.model.Celular;
import cl.duoc.reparatec.model.Consola;
import cl.duoc.reparatec.model.Dueno;
import cl.duoc.reparatec.model.Equipo;
import cl.duoc.reparatec.model.Notebook;
import cl.duoc.reparatec.repository.ReparaTecRepository;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * CONTROLLER del formulario (vista secundaria): registra un equipo nuevo o edita uno existente.
 * Lee los campos, pide al modelo que cree el equipo (que valida sus datos) y al repository que lo guarde.
 */
public class EquipoFormController {

    // Datos comunes
    @FXML private Label lblTitulo;
    @FXML private TextField txtOrden;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<String> cbEstado;

    // Dueño: uno ya registrado o uno nuevo
    @FXML private ComboBox<Dueno> cbDueno;
    @FXML private CheckBox chkDuenoNuevo;
    @FXML private VBox panelDuenoNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    // Datos propios de cada tipo
    @FXML private VBox panelCelular;
    @FXML private ComboBox<Integer> cbAlmacenamiento;
    @FXML private CheckBox chkPantallaTrizada;
    @FXML private CheckBox chkRespaldoCelular;
    @FXML private VBox panelNotebook;
    @FXML private ComboBox<Integer> cbRam;
    @FXML private ComboBox<String> cbSistema;
    @FXML private CheckBox chkRespaldoNotebook;
    @FXML private VBox panelConsola;
    @FXML private ComboBox<String> cbPlataforma;
    @FXML private TextField txtControles;

    @FXML private Label lblError;

    private ReparaTecRepository repository;
    private Equipo original;            // null = modo registro
    private Equipo equipoGuardado;
    private boolean guardado = false;

    /** JavaFX lo llama al cargar el FXML: llena las listas cerradas desde el modelo. */
    @FXML
    public void initialize() {
        cbTipo.getItems().addAll(Celular.TIPO, Notebook.TIPO, Consola.TIPO);
        cbAlmacenamiento.getItems().addAll(Celular.ALMACENAMIENTOS_GB);
        cbRam.getItems().addAll(Notebook.RAMS_GB);
        cbSistema.getItems().addAll(Notebook.SISTEMAS_OPERATIVOS);
        cbPlataforma.getItems().addAll(Consola.PLATAFORMAS);
        onCambiarTipo();
        onCambiarDueno();
    }

    /**
     * Recibe los datos desde la vista principal.
     * @param repository el repository de la aplicación (el mismo de la vista principal)
     * @param equipo el equipo a editar, o null para registrar uno nuevo
     */
    public void iniciar(ReparaTecRepository repository, Equipo equipo) {
        this.repository = repository;
        this.original = equipo;
        cbDueno.getItems().setAll(repository.listarDuenos());

        if (equipo == null) {
            // Registro: el estado es siempre el primero de la lista
            lblTitulo.setText("Registrar equipo");
            txtOrden.setText(repository.siguienteNumeroOrden());
            txtOrden.setDisable(true);
            cbEstado.getItems().setAll(Equipo.ESTADOS.get(0));
            cbEstado.setValue(Equipo.ESTADOS.get(0));
            cbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar orden " + equipo.getNumeroOrden());
            cargarEquipo(equipo);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Equipo getEquipoGuardado() {
        return equipoGuardado;
    }

    // ======================== Eventos ========================

    /** RF6: solo queda habilitado el panel del tipo elegido. */
    @FXML
    private void onCambiarTipo() {
        String tipo = cbTipo.getValue();
        panelCelular.setDisable(!Celular.TIPO.equals(tipo));
        panelNotebook.setDisable(!Notebook.TIPO.equals(tipo));
        panelConsola.setDisable(!Consola.TIPO.equals(tipo));
    }

    /** Dueño nuevo: se habilitan sus campos y se deshabilita la lista de dueños registrados. */
    @FXML
    private void onCambiarDueno() {
        boolean nuevo = chkDuenoNuevo.isSelected();
        panelDuenoNuevo.setDisable(!nuevo);
        cbDueno.setDisable(nuevo);
    }

    @FXML
    private void onGuardar() {
        try {
            Equipo equipo = crearEquipo();          // si un dato es inválido, salta al primer catch
            if (original == null) {
                repository.registrar(equipo, chkDuenoNuevo.isSelected());
            } else {
                repository.actualizar(original, equipo, chkDuenoNuevo.isSelected());
            }
            equipoGuardado = equipo;
            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());           // dato inválido: el formulario conserva lo escrito
        } catch (SQLException e) {
            mostrarError("Error en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    // ======================== Apoyo ========================

    /** Convierte el formulario en un equipo. Solo se leen los datos del tipo elegido. */
    private Equipo crearEquipo() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: debe seleccionar Celular, Notebook o Consola.");
        }
        String orden = txtOrden.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = entero(txtAnio, "Año de fabricación: debe ser un número entero entre "
                + Equipo.ANIO_MINIMO + " y " + Equipo.ANIO_MAXIMO + ".");
        String estado = cbEstado.getValue();
        Dueno dueno = obtenerDueno();

        if (Celular.TIPO.equals(tipo)) {
            int almacenamiento = seleccion(cbAlmacenamiento, "Almacenamiento: debe elegir una capacidad.");
            return new Celular(orden, marca, modelo, anio, dueno, estado,
                    almacenamiento, chkPantallaTrizada.isSelected(), chkRespaldoCelular.isSelected());
        }
        if (Notebook.TIPO.equals(tipo)) {
            int ram = seleccion(cbRam, "Memoria RAM: debe elegir una cantidad.");
            return new Notebook(orden, marca, modelo, anio, dueno, estado,
                    ram, cbSistema.getValue(), chkRespaldoNotebook.isSelected());
        }
        int controles = entero(txtControles, "Número de controles: debe ser un número entero entre 0 y "
                + Consola.MAXIMO_CONTROLES + ".");
        return new Consola(orden, marca, modelo, anio, dueno, estado, cbPlataforma.getValue(), controles);
    }

    /** Dueño nuevo (se crea y valida con los campos) o el elegido en la lista. */
    private Dueno obtenerDueno() {
        if (chkDuenoNuevo.isSelected()) {
            return new Dueno(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        return cbDueno.getValue();                  // si es null, el modelo avisa que falta el dueño
    }

    /** Copia los datos del equipo al formulario. Número de orden y tipo quedan bloqueados. */
    private void cargarEquipo(Equipo equipo) {
        txtOrden.setText(equipo.getNumeroOrden());
        txtOrden.setDisable(true);                  // el identificador no se puede modificar
        cbTipo.setValue(equipo.getTipo());
        cbTipo.setDisable(true);                    // el tipo tampoco (cada tipo vive en su tabla)
        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtAnio.setText(String.valueOf(equipo.getAnioFabricacion()));

        // El estado solo puede quedarse igual o avanzar
        cbEstado.getItems().setAll(equipo.getEstadosPermitidos());
        cbEstado.setValue(equipo.getEstado());

        // Se elige en la lista al dueño con el mismo RUT
        for (Dueno dueno : cbDueno.getItems()) {
            if (dueno.getRut().equals(equipo.getDueno().getRut())) {
                cbDueno.setValue(dueno);
            }
        }

        if (equipo instanceof Celular celular) {
            cbAlmacenamiento.setValue(celular.getAlmacenamientoGb());
            chkPantallaTrizada.setSelected(celular.isPantallaTrizada());
            chkRespaldoCelular.setSelected(celular.isRespaldoSolicitado());
        } else if (equipo instanceof Notebook notebook) {
            cbRam.setValue(notebook.getRamGb());
            cbSistema.setValue(notebook.getSistemaOperativo());
            chkRespaldoNotebook.setSelected(notebook.isRespaldoSolicitado());
        } else if (equipo instanceof Consola consola) {
            cbPlataforma.setValue(consola.getPlataforma());
            txtControles.setText(String.valueOf(consola.getNumeroControles()));
        }
        onCambiarTipo();
    }

    /** Texto -> entero. Si no es un número, lanza el mensaje recibido. */
    private int entero(TextField campo, String mensajeError) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Valor elegido en un ComboBox de números. Si no se eligió nada, lanza el mensaje recibido. */
    private int seleccion(ComboBox<Integer> combo, String mensajeError) {
        Integer valor = combo.getValue();
        if (valor == null) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor;
    }

    private void mostrarError(String texto) {
        lblError.setText(texto);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtOrden.getScene().getWindow();
        ventana.close();
    }
}
