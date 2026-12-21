module com.pedro.tfg {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires atlantafx.base;

    opens com.pedro.tfg.controller to javafx.fxml;
    exports com.pedro.tfg;
}
