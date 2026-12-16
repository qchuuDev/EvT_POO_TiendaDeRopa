module com.salinas.demo {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens com.salinas.demo to javafx.fxml;
    exports com.salinas.demo;
    exports com.salinas.demo.controller;
    opens com.salinas.demo.controller to javafx.fxml;

    requires com.oracle.database.jdbc;
}