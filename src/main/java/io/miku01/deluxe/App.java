package io.miku01.deluxe;

import io.miku01.deluxe.persistence.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ConexionBD.inicializar();

        URL fxmlLocation = App.class.getResource("/io/miku01/deluxe/view/main-view.fxml");
        Objects.requireNonNull(fxmlLocation, "No se encontró main-view.fxml en resources");

        Parent root = FXMLLoader.load(fxmlLocation);
        Scene scene = new Scene(root, 1360, 800);

        URL css = App.class.getResource("/io/miku01/deluxe/styles/deluxe-miku.css");
        Objects.requireNonNull(css, "No se encontró deluxe-miku.css en resources");
        scene.getStylesheets().add(css.toExternalForm());

        stage.setTitle("01 // MIKU DELUXE OFFICIAL CATALOG");
        stage.setMinWidth(1200);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
