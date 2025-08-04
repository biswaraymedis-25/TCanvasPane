package javafx.drawing_pane_image.controller;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException;
import javafx.drawing_pane_image.manager.FileIOManager;
import javafx.drawing_pane_image.manager.DrawToolServiceManager; // Updated import

import javafx.drawing_pane_image.model.AppState;
import javafx.drawing_pane_image.modules.angleshape.DrawAngle;
import javafx.drawing_pane_image.modules.lineshape.DrawLine;
import javafx.drawing_pane_image.utils.SerializablePoint;
import javafx.fxml.FXML;

import javafx.scene.canvas.Canvas; // Add Canvas import
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import org.objenesis.strategy.StdInstantiatorStrategy;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List; // Add List import

public class DrawingAppController {
    @FXML
    // Change from Pane to Canvas
    private Canvas canvas;

    // Remove ComboBox field as we are not using ToolType
    // @FXML
    // private ComboBox<ToolType> toolSelector;

    // Update service manager type
    private DrawToolServiceManager serviceManager;

    @FXML
    public void initialize() {
        // 1. Create the service manager WITHOUT the canvas
        serviceManager = new DrawToolServiceManager();

        // 2. Set the canvas (which is now initialized by FXML)
        // Ensure the FXML element with fx:id="canvasPane" is indeed a Canvas
        if (canvas != null) {
            serviceManager.setCanvas(canvas); // Pass the canvas
        } else {
            System.err.println("Error: canvasPane (Canvas) is null in initialize!");
            // Handle error appropriately, maybe show an alert
        }

        // Set a default active tool directly
        serviceManager.setActiveLineTool();
        serviceManager.setActiveAngleTool();

    }

    @FXML
    public void onSelectLineTool() {
        if (serviceManager != null) {
            serviceManager.setActiveLineTool();
        }
    }

    @FXML
    public void onSelectAngleTool() {
        if (serviceManager != null) {
            serviceManager.setActiveAngleTool();
        }
    }

    @FXML
    private void onLoadImage() {
        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(canvas.getScene().getWindow());
        if (file != null) {
            Image image = new Image(file.toURI().toString());
            serviceManager.getModel().setBackgroundImage(image);
            serviceManager.redrawCanvas();
        }
    }

    private Kryo setupKryo() {
        Kryo kryo = new Kryo();

        kryo.register(AppState.class);
        kryo.register(ArrayList.class);
        kryo.register(DrawLine.class);
        kryo.register(DrawAngle.class);
        kryo.register(SerializablePoint.class);
        kryo.register(byte[].class);
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
        return kryo;
    }

    @FXML
    private void onSave() {
        File dataDir = new File("src/data");
        if (!dataDir.exists()) dataDir.mkdirs();

        String filenameTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String displayTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH : mm :: ss"));

        File file = new File(dataDir, "drawing_" + filenameTimestamp + ".dat");

        try {
            // Use the updated FileIOManager that works with IDrawTool
            FileIOManager ioManager = new FileIOManager();
            // Pass the list of IDrawTool and the background image
            ioManager.saveState(file, serviceManager.getModel().getShapes(), serviceManager.getModel().getBackgroundImage());
            System.out.println("✅ Drawing saved at [" + displayTimestamp + "] to: " + file.getAbsolutePath());
        } catch (IOException ex) {
            System.err.println("❌ Error saving file:");
            ex.printStackTrace();
        }
    }

    @FXML
    private void onLoad() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Drawing (.dat files only)");

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("DAT Files", "*.dat"));

        File file = fileChooser.showOpenDialog(canvas.getScene().getWindow());
        if (file != null) {

            if (!file.getName().toLowerCase().endsWith(".dat")) {
                System.err.println("❌ Only .dat files are supported.");
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
                alert.setTitle("Load Error");
                alert.setHeaderText("Invalid File Type");
                alert.setContentText("Please select a .dat file.");
                alert.showAndWait();
                return;
            }

            try {
                FileIOManager ioManager = new FileIOManager();
                AppState stateToLoad = null;

                System.out.println("🟢 Loading .dat file: " + file.getAbsolutePath());
                try {
                    // Load the AppState using FileIOManager
                    AppState loadedState = ioManager.loadState(file);
                    stateToLoad = loadedState;
                    System.out.println("✅ Successfully loaded .dat file as AppState.");
                } catch (KryoException eDatKryo) {
                    System.err.println("❌ KryoException while loading .dat file (might be old/corrupted format): " + eDatKryo.getMessage());
                    if (eDatKryo.getCause() != null) {
                        System.err.println("   Serialization trace: " + eDatKryo.getCause().getMessage());
                    }
                    eDatKryo.printStackTrace();
                    throw new IOException("Failed to load .dat file. Kryo error: " + eDatKryo.getMessage(), eDatKryo);
                } catch (Exception eDatUnexpected) {
                    System.err.println("❌ Unexpected error while trying to load .dat file:");
                    eDatUnexpected.printStackTrace();
                    throw eDatUnexpected;
                }

                if (stateToLoad != null) {
                    System.out.println("🟢 Applying loaded state to the drawing model...");
                    // Load the state into the DrawingModel
                    serviceManager.getModel().loadFromAppState(stateToLoad);
                    serviceManager.redrawCanvas();
                    System.out.println("✅ Drawing loaded successfully from: " + file.getAbsolutePath());
                } else {
                    System.err.println("❌ Could not load or convert state from .dat file: " + file.getAbsolutePath());
                    throw new IOException("Loading process completed but state was null.");
                }

            } catch (Exception ex) {
                System.err.println("❌ Exception during the overall .dat loading process:");
                ex.printStackTrace();

                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Load Error");
                alert.setHeaderText("Could not load the drawing");
                alert.setContentText("An error occurred while loading the .dat file. Error: " + ex.getMessage());
                alert.showAndWait();
            }
        } else {
            System.out.println("ℹ️ File selection was cancelled.");
        }
    }

    @FXML
    private void onUndo() {
        serviceManager.getModel().undo();
        serviceManager.redrawCanvas();
    }

    @FXML
    private void onRedo() {
        serviceManager.getModel().redo();
        serviceManager.redrawCanvas();
    }

    @FXML
    private void onDelete() {
        serviceManager.getModel().removeSelectedShapes();
        serviceManager.redrawCanvas();
    }
}