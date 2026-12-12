module com.example.museopaleon {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.museopaleon to javafx.fxml;
    exports com.example.museopaleon;
}