package com.raymedis.text_on_canvas;

import com.raymedis.text_on_canvas.modules.TCanvasPane;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class MainController {
    @FXML
    private TCanvasPane textCanvas;

    @FXML
    public void initialize() {
        // No setup needed! The component is ready to use
    }

    @FXML
    private void handleSaveImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Canvas Image");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PNG Image", "*.png"));

        File file = fileChooser.showSaveDialog(textCanvas.getScene().getWindow());
        if (file != null) {
            try {
                // Get snapshot of the canvas
                javafx.scene.image.WritableImage image =
                        textCanvas.getCanvas().snapshot(null, null);

                // Convert to BufferedImage
                BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);

                // Save as PNG
                ImageIO.write(bufferedImage, "png", file);

                showAlert("Success", "Image saved successfully!");
            } catch (IOException e) {
                showAlert("Error", "Failed to save image: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleClearAll() {
        textCanvas.clearAll();
    }

    @FXML
    private void handleAddSampleText() {
        // THIS IS THE SIMPLE API YOU WANTED!
        textCanvas.addText("Hello World!", 100, 100);
        textCanvas.addText("This is super easy!", 200, 150);
        textCanvas.addText("Just pass text and position", 50, 250);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}