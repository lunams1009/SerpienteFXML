module com.luna.serpiente {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.luna.serpiente to javafx.fxml;
    exports com.luna.serpiente;
    requires javafx.fxmlEmpty;
}
