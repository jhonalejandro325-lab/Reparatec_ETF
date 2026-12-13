package cl.duoc.reparatec.controller;

import cl.duoc.reparatec.App;
import cl.duoc.reparatec.model.Equipo;
import cl.duoc.reparatec.repository.ReparaTecRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * CONTROLLER de la vista principal: muestra la tabla de equipos, filtra en tiempo real,
 * abre el formulario (vista secundaria) y elimina con confirmación.
 * No contiene SQL ni calcula costos: eso lo hacen el repository y el modelo.
 */
public class MainController {

    // Cada nombre = su fx:id en main-view.fxml
    @FXML private TextField txtBuscar;
    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colOrden;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colEquipo;
    @FXML private TableColumn<Equipo, String> colDetalle;
    @FXML private TableColumn<Equipo, String> colDueno;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCosto;
    @FXML private Label lblMensaje;

    private final ReparaTecRepository repository = new ReparaTecRepository();
    // La tabla "escucha" esta lista: al cambiarla, se actualiza sola
    private final ObservableList<Equipo> datos = FXCollections.observableArrayList();
    // Vista filtrada de "datos": muestra solo los equipos que cumplen el criterio de búsqueda
    private final FilteredList<Equipo> filtrados = new FilteredList<>(datos, equipo -> true);
    private final NumberFormat pesos = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    /** JavaFX llama a este método solo, después de cargar el FXML. */
    @FXML
    public void initialize() {
        // Columnas: cada una muestra un dato del equipo. El costo lo calcula el modelo (vía repository)
        colOrden.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroOrden()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo() + " (" + c.getValue().getAnioFabricacion() + ")"));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colDueno.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDueno().getNombreCompleto() + " - " + c.getValue().getDueno().getRut()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(textoCosto(c.getValue())));

        tablaEquipos.setItems(filtrados);
        tablaEquipos.setPlaceholder(new Label("No hay equipos para mostrar."));

        // Búsqueda en tiempo real: cada vez que cambia el texto, se cambia el filtro
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro(texto));

        // Carga inicial: SELECT de las tablas a través del repository
        try {
            repository.cargar();
            datos.setAll(repository.listarEquipos());
            mostrarMensaje("Datos cargados: " + datos.size() + " equipo(s) en reparación.", false);
        } catch (SQLException e) {
            mostrarMensaje("No se pudo leer la base de datos: " + e.getMessage()
                    + " Revise que el contenedor Docker esté en ejecución.", true);
        }
    }

    // ======================== Acciones ========================

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un equipo de la tabla para editarlo.", true);
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un equipo de la tabla para eliminarlo.", true);
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la orden " + seleccionado.getNumeroOrden() + " (" + seleccionado.getTipo() + " "
                        + seleccionado.getMarca() + " " + seleccionado.getModelo() + ")?",
                ButtonType.YES, ButtonType.NO);
        confirmar.setTitle("Confirmar eliminación");
        confirmar.setHeaderText(null);
        if (confirmar.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            mostrarMensaje("Eliminación cancelada.", false);
            return;
        }
        try {
            repository.eliminar(seleccionado);       // 1º DELETE en MySQL...
            datos.remove(seleccionado);              // ...2º se quita de la tabla
            tablaEquipos.refresh();                  // el descuento R4 de los otros equipos del dueño puede cambiar
            mostrarMensaje("Orden " + seleccionado.getNumeroOrden() + " eliminada correctamente.", false);
        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar: " + e.getMessage(), true);
        }
    }

    // ======================== Navegación ========================

    /**
     * Abre el formulario en una ventana secundaria.
     * Envía datos al formulario (repository y equipo a editar) y, al cerrarse, recibe el resultado.
     * @param equipo el equipo a editar, o null para registrar uno nuevo
     */
    private void abrirFormulario(Equipo equipo) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/equipo-form-view.fxml"));
            Parent raiz = loader.load();
            EquipoFormController formulario = loader.getController();
            formulario.iniciar(repository, equipo);                  // datos: principal -> formulario

            Stage ventana = new Stage();
            Scene scene = new Scene(raiz);
            scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
            ventana.setScene(scene);
            ventana.setTitle(equipo == null ? "Registrar equipo" : "Editar orden " + equipo.getNumeroOrden());
            ventana.initOwner(tablaEquipos.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);             // bloquea la principal mientras está abierta
            ventana.setResizable(false);
            ventana.showAndWait();                                   // espera a que se cierre

            if (formulario.isGuardado()) {                           // datos: formulario -> principal
                Equipo guardado = formulario.getEquipoGuardado();
                datos.setAll(repository.listarEquipos());
                tablaEquipos.refresh();
                tablaEquipos.getSelectionModel().select(guardado);
                mostrarMensaje("Orden " + guardado.getNumeroOrden() + " ("
                        + guardado.getTipo() + ") " + (equipo == null ? "registrada" : "actualizada")
                        + " correctamente. Costo: " + textoCosto(guardado), false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage(), true);
        }
    }

    // ======================== Apoyo ========================

    /** Muestra solo los equipos cuyo número de orden, RUT o nombre del dueño contiene el texto. */
    private void aplicarFiltro(String texto) {
        String buscado = (texto == null) ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(equipo -> buscado.isEmpty()
                || equipo.getNumeroOrden().toLowerCase().contains(buscado)
                || equipo.getDueno().getRut().toLowerCase().contains(buscado)
                || equipo.getDueno().getNombreCompleto().toLowerCase().contains(buscado));
    }

    /** Costo final con formato de pesos; indica cuando tiene el descuento R4. */
    private String textoCosto(Equipo equipo) {
        String texto = pesos.format(repository.calcularCostoFinal(equipo));
        if (repository.tieneDescuento(equipo)) {
            texto += " (-10%)";
        }
        return texto;
    }

    /** Cada mensaje reemplaza al anterior; la clase CSS da el color (verde = éxito, rojo = error). */
    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        lblMensaje.getStyleClass().add(esError ? "mensaje-error" : "mensaje-ok");
    }
}
