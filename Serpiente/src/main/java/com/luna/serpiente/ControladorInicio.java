package com.luna.serpiente;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

public class ControladorInicio {
    
    @FXML private ComboBox<String> selectorModo;
    @FXML private Button botonIniciar;
    @FXML private Button botonSalir;
    
    @FXML
    public void initialize() {
        selectorModo.getItems().addAll("TECLADO", "RATÓN", "TÁCTIL");
        selectorModo.getSelectionModel().selectFirst();
        
        botonSalir.setOnAction(event -> System.exit(0));
    }
    
    @FXML
    private void manejarInicio() {
        String modo = selectorModo.getValue();
        cargarJuego(modo);
    }
    
    private void cargarJuego(String modo) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("VistaJuego.fxml"));
            Parent raiz = cargador.load();

            ControladorJuego controlador = cargador.getController();
            controlador.configurarModo(modo);

            Stage escenario = (Stage) botonIniciar.getScene().getWindow();
            escenario.setScene(new Scene(raiz, 800, 600));
            escenario.setTitle("Snake - " + modo);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}