module com.profesor.matricula {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;


    opens com.profesor.matricula to javafx.fxml;
    exports com.profesor.matricula;
}