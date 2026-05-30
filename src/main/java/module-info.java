module com.example.laba2_3 {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.laba2_3 to javafx.fxml;
    exports com.example.laba2_3;
}