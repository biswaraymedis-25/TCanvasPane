package javafx.drawing_pane_image.model;

import javafx.drawing_pane_image.core.IDrawTool;

import java.util.ArrayList; // Make sure this import is present
import java.util.List;

// Keep the class name for potential future logic checks, but make it structurally identical to AppState
public class AnnotationDocument /* Consider renaming to AppState if fully merging */ {
    private List<IDrawTool> shapes;
    private byte[] backgroundImageBytes;

    // Add the default constructor for Kryo, just like in AppState
    public AnnotationDocument() {
        // Required for Kryo
        this.shapes = new ArrayList<>();
    }

    // Keep the existing constructor, but note it's now identical in signature and function to AppState's constructor
    public AnnotationDocument(List<IDrawTool> shapes, byte[] backgroundImageBytes) {
        this.shapes = shapes; // Or copy if needed, but AppState doesn't copy here
        this.backgroundImageBytes = backgroundImageBytes;
    }

    // Getters - identical to AppState
    public List<IDrawTool> getShapes() {
        return shapes;
    }

    public byte[] getBackgroundImageBytes() {
        return backgroundImageBytes;
    }

}