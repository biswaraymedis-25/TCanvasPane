package javafx.drawing_pane_image.model;

import javafx.drawing_pane_image.core.IDrawTool;
import javafx.drawing_pane_image.utils.ImageUtils;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class DrawingModel {
    private final List<IDrawTool> shapes = new ArrayList<>();
    private final Stack<List<IDrawTool>> undoStack = new Stack<>();
    private final Stack<List<IDrawTool>> redoStack = new Stack<>();
    private Image backgroundImage;

    // --- Getters ---
    public List<IDrawTool> getShapes() {
        return shapes;
    }


    public Image getBackgroundImage() {
        return backgroundImage;
    }

    // --- Shape Management ---
    public void addShape(IDrawTool shape) {
        saveState(); // Save state before modification
        shapes.add(shape);
    }

    public void removeSelectedShapes() {
        saveState(); // Save state before modification
        shapes.removeIf(IDrawTool::isSelected);
    }

    // --- Background Image ---
    public void setBackgroundImage(Image image) {
        // Consider saving state if background change should be undoable
        // saveState();
        this.backgroundImage = image;
    }

    // --- Undo/Redo ---
    private void saveState() {
        // Push a *copy* of the current shapes list onto the undo stack
        undoStack.push(new ArrayList<>(shapes));
        // Clear the redo stack whenever a new action is performed
        redoStack.clear();
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            // Push current state onto redo stack
            redoStack.push(new ArrayList<>(shapes));
            // Pop previous state from undo stack and set it
            shapes.clear();
            shapes.addAll(undoStack.pop());
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            // Push current state onto undo stack
            undoStack.push(new ArrayList<>(shapes));
            // Pop next state from redo stack and set it
            shapes.clear();
            shapes.addAll(redoStack.pop());
        }
    }

    // --- Serialization Helper ---
    public AppState toAppState() {
        // Convert current model state (shapes, background) to an AppState object for saving
        byte[] imageBytes = ImageUtils.imageToBytes(backgroundImage);
        System.out.println("✅ Saving AppState: shapes size = " + shapes.size());
        return new AppState(new ArrayList<>(shapes), imageBytes); // Pass a copy of shapes
    }

    public void loadFromAppState(AppState state) {
        if (state == null) {
            System.err.println("❌ DrawingModel.loadFromAppState: Received null AppState");
            return;
        }

        System.out.println("--- DrawingModel.loadFromAppState ---");

        // 🛡️ Null-safe shapes list extraction
        List<?> loadedShapesList = state.getShapes();
        if (loadedShapesList == null) {
            System.err.println("❌ AppState.getShapes() returned null list.");
            return;
        }

        System.out.println("📦 AppState Class: " + state.getClass().getName());
        System.out.println("📏 Shapes List Type: " + loadedShapesList.getClass().getName());
        System.out.println("📦 Shapes Count: " + loadedShapesList.size());

        // 🧹 Clear previous state
        shapes.clear();
        undoStack.clear();
        redoStack.clear();
        backgroundImage = null;

        // 🖼️ Load background image safely
        byte[] bgBytes = state.getBackgroundImageBytes();
        if (bgBytes != null && bgBytes.length > 0) {
            try {
                backgroundImage = ImageUtils.bytesToImage(bgBytes);
                System.out.println("✅ Background image loaded successfully.");
            } catch (Exception e) {
                System.err.println("❌ Failed to load background image: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("ℹ️ No background image data found in AppState.");
        }

        // 🔄 Load shapes
        System.out.println("🔁 Loading shapes...");
        for (int i = 0; i < loadedShapesList.size(); i++) {
            Object shapeObj = loadedShapesList.get(i);
            String className = shapeObj != null ? shapeObj.getClass().getName() : "null";

            System.out.println("  🔍 Shape[" + i + "] = " + className);

            if (shapeObj == null) {
                System.err.println("  ⚠️ Null shape at index " + i + ", skipping.");
                continue;
            }

            if (shapeObj instanceof IDrawTool) {
                shapes.add((IDrawTool) shapeObj);
                System.out.println("  ✅ Added Shape: " + shapeObj.getClass().getSimpleName());
            } else {
                System.err.println("  ❌ Invalid shape type at index " + i);
                System.err.println("     Class: " + className);
                System.err.println("     Value: " + shapeObj);
            }
        }

        System.out.println("--- ✅ End DrawingModel.loadFromAppState ---");
    }




}