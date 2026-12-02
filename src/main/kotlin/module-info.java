module ms67i.dsk {
    requires javafx.controls;
    requires javafx.fxml;
    requires kotlin.stdlib;
    requires jakarta.persistence;


    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens ms67i.dsk to javafx.fxml;
    exports ms67i.dsk;
}