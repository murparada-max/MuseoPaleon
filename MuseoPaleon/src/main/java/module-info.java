module com.example.museopaleon {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.museopaleon.controller to javafx.fxml;
    opens com.example.museopaleon.model to javafx.base;

    exports com.example.museopaleon;
    opens com.example.museopaleon to javafx.base, javafx.fxml;
}