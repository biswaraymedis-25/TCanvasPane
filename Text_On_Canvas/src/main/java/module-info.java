module com.raymedis.text_on_canvas {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;


    opens com.raymedis.text_on_canvas to javafx.fxml;
    exports com.raymedis.text_on_canvas;
    exports com.raymedis.text_on_canvas.modules;
    opens com.raymedis.text_on_canvas.modules to javafx.fxml;
}