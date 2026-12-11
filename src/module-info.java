// Keep your project's existing module name on the first line if it differs.
module Project2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // JavaFX needs reflective access to Main and the FXML controllers
    opens application to javafx.graphics, javafx.fxml;
    opens application.controller to javafx.fxml;
}
