module javafx.drawing_pane_image {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.compiler;
    requires kryo;
    requires javafx.swing;
    requires objenesis;

    // Open packages for Kryo serialization
    opens javafx.drawing_pane_image.model;
    opens javafx.drawing_pane_image.utils to kryo;
    opens javafx.drawing_pane_image.modules.lineshape to kryo;
    opens javafx.drawing_pane_image.modules.angleshape to kryo;

    // Open controller for FXML injection
    opens javafx.drawing_pane_image.controller to javafx.fxml;

    exports javafx.drawing_pane_image;
}
