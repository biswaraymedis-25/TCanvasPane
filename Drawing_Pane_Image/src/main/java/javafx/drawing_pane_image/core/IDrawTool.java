package javafx.drawing_pane_image.core;

import javafx.drawing_pane_image.utils.SerializablePoint;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import java.util.List;

public interface IDrawTool {
    // --- Tool Interface Methods ---
    String getName();
    void onMousePressed(MouseEvent event);
    void onMouseDragged(MouseEvent event);
    void onMouseReleased(MouseEvent event);
    void drawPreview(GraphicsContext gc);

    // --- ShapeElement Interface Methods ---
    void draw(GraphicsContext gc);
    boolean contains(Point2D point);
    void update(SerializablePoint... newPoints);
    List<SerializablePoint> getPoints();
    IDrawTool copy(); // Return type changed to IDrawTool
    boolean isSelected();
    void setSelected(boolean selected);
}