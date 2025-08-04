// javafx/drawing_pane_image/model/AppState.java
package javafx.drawing_pane_image.model;

import javafx.drawing_pane_image.core.IDrawTool; // Updated import

import java.util.ArrayList;
import java.util.List;

public class AppState {
    // Updated type from List<ShapeElement> to List<IDrawTool>
    private List<IDrawTool> shapes = new ArrayList<>(); // Initialize for Kryo safety
    private byte[] backgroundImageBytes;

    public AppState() {
        // Default constructor for Kryo
        // this.shapes is already initialized above
    }

    // Updated constructor parameter type
    public AppState(List<IDrawTool> shapes, byte[] backgroundImageBytes) {
        this.shapes = shapes != null ? new ArrayList<>(shapes) : new ArrayList<>();
        this.backgroundImageBytes = backgroundImageBytes;
    }

    // Updated getter return type
    public List<IDrawTool> getShapes() {
        return shapes;
    }

    public byte[] getBackgroundImageBytes() {
        return backgroundImageBytes;
    }

    // Consider adding setter if needed for deserialization/population
    // public void setShapes(List<IDrawTool> shapes) { this.shapes = shapes; }
    // public void setBackgroundImageBytes(byte[] backgroundImageBytes) { this.backgroundImageBytes = backgroundImageBytes; }
}