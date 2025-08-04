package javafx.drawing_pane_image.Controller;

import javafx.drawing_pane_image.tools.angleshape.AngleShape;
import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class DrawingModel {
    // ✅ Use Object to support any shape type like AngleShape, LineShape etc.

    private final List<Object> shapes = new ArrayList<>();
    private Image backgroundImage;

    // ✅ Add a shape to the model
    public void addShape(Object shape) {
        saveStateForUndo();
        shapes.add(shape);
    }

    // ✅ Get an unmodifiable list of shapes
    public List<Object> getShapes() {
        return Collections.unmodifiableList(shapes);
    }

    // ✅ Remove a shape
    public void removeShape(Object shape) {
        saveStateForUndo();
        shapes.remove(shape);
    }

    // ✅ Clear all shapes
    public void clearShapes() {
        shapes.clear();
    }

    // ✅ Set background image
    public void setBackgroundImage(Image image) {
        this.backgroundImage = image;
    }

    public Image getBackgroundImage() {
        return backgroundImage;
    }

    // ✅ Update a shape at a given index
    public void updateShape(int index, Object updatedShape) {
        saveStateForUndo();
        if (index >= 0 && index < shapes.size()) {
            shapes.set(index, updatedShape);
        }
    }

    private final Stack<List<Object>> undoStack = new Stack<>();
    private final Stack<List<Object>> redoStack = new Stack<>();

    private void saveStateForUndo() {
        // Deep copy the shape list
        List<Object> snapshot = new ArrayList<>();
        for (Object shape : shapes) {
            if (shape instanceof AngleShape a) {
                snapshot.add(a.copy());
            }
            // future shape types here
        }
        undoStack.push(snapshot);
        redoStack.clear();
    }


    public void undo() {
        if (!undoStack.isEmpty()) {
            redoStack.push(new ArrayList<>(shapes));
            shapes.clear();
            shapes.addAll(undoStack.pop());
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            undoStack.push(new ArrayList<>(shapes));
            shapes.clear();
            shapes.addAll(redoStack.pop());
        }
    }

}
