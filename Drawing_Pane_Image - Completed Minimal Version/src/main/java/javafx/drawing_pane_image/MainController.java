package javafx.drawing_pane_image;

import javafx.drawing_pane_image.Controller.DrawingController;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Pane;

import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML
    private Pane canvasContainer;

    @FXML
    private ComboBox<String> toolSelector;

    private DrawingController drawingController;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Initialize the drawing controller with the canvas size
        drawingController = new DrawingController(800, 550);
        // Set the drawing controller to handle mouse events on the canvas
        canvasContainer.getChildren().add(drawingController.getCanvas());

        toolSelector.getItems().addAll(drawingController.getToolNames());
        toolSelector.getSelectionModel().selectFirst();
        drawingController.setToolByName(toolSelector.getValue());

        toolSelector.setOnAction(e ->
                drawingController.setToolByName(toolSelector.getValue())
        );
    }
}
