package javafx.drawing_pane_image;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

public interface DrawableShape {
    void draw(GraphicsContext gc);
    boolean contains(Point2D point); // for selection
    void update(Point2D... newPoints); // update with new positions
    List<Point2D> getPoints(); // for control dots
}
