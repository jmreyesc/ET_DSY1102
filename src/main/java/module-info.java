module com.example.entrelibros {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens com.example.entrelibros to javafx.fxml;
    exports com.example.entrelibros;
    exports com.example.entrelibros.controller;
    opens com.example.entrelibros.controller to javafx.fxml;
}