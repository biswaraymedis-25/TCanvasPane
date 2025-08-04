module javafx.drawing_pane_image {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.compiler;


    opens javafx.drawing_pane_image to javafx.fxml;
    exports javafx.drawing_pane_image;
}