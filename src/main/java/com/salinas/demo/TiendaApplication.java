package com.salinas.demo;

import com.salinas.demo.database.TablaPrenda;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class TiendaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Crea (o actualiza) la tabla PRENDAS antes de cargar la vista
        try {
            TablaPrenda.inicializar();
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "No se pudo inicializar la base de datos:\n" + e.getMessage());
            alert.setHeaderText(null);
            alert.showAndWait();
        }

        FXMLLoader fxmlLoader = new FXMLLoader(TiendaApplication.class.getResource("tienda-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 980, 800);
        scene.getStylesheets().add(TiendaApplication.class.getResource("styles.css").toExternalForm());

        stage.setTitle("Tienda de Ropa - Gestión de Inventario de Prendas");
        stage.setMinWidth(900);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }
}
