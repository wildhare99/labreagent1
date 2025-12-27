module com.example.labreagent {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.labreagent.view.controllers to javafx.fxml;
    opens com.example.labreagent.model.entity to javafx.base, javafx.fxml;

    exports com.example.labreagent;
    exports com.example.labreagent.view.controllers;
    exports com.example.labreagent.model.entity;
}