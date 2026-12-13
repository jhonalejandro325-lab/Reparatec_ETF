package cl.duoc.reparatec;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de arranque: carga la vista principal, le aplica la hoja de estilos y abre la ventana.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        // Hoja de estilos propia de la aplicación (tema de servicio técnico: azul oscuro y celeste)
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("ReparaTec - Servicio técnico");
        stage.setMinWidth(980);
        stage.setMinHeight(560);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
