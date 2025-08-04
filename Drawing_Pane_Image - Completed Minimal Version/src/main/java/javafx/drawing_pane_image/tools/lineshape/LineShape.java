package javafx.drawing_pane_image.tools.lineshape;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.drawing_pane_image.DrawableShape;

import java.util.Arrays;
import java.util.List;

public class LineShape implements DrawableShape {
    private List<Point2D> points;
    private boolean selected;

    public LineShape(Point2D start, Point2D end) {
        this.points = Arrays.asList(start, end);
    }


    public void redraw(GraphicsContext gc) {
        Point2D p1 = points.get(0);
        Point2D p2 = points.get(1);

        gc.setLineWidth(2);
        gc.setStroke(selected ? Color.BLUE : Color.web("#ec641c")); // 🟠 Orange or 🔵 Blue
        gc.strokeLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());

        // Draw control points
        gc.setFill(Color.YELLOW); // 🟡 Yellow points
        for (Point2D pt : points) {
            gc.fillOval(pt.getX() - 4, pt.getY() - 4, 8, 8);
        }

        // Optional: blue ring if selected
        if (selected) {
            gc.setStroke(Color.BLUE);
            for (Point2D pt : points) {
                gc.strokeOval(pt.getX() - 5, pt.getY() - 5, 10, 10);
            }
        }
    }

    @Override
    public boolean contains(Point2D point) {
        for (Point2D p : points) {
            if (p.distance(point) <= 6) return true;
        }
        return false;
    }

    @Override
    public void update(Point2D... newPoints) {
        if (newPoints.length == 2) {
            this.points = Arrays.asList(newPoints);
        }
    }

    @Override
    public List<Point2D> getPoints() {
        return points;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isSelected() {
        return selected;
    }

    public LineShape copy() {
        return new LineShape(points.get(0), points.get(1));
    }
    @Override
    public void draw(GraphicsContext gc) {
        redraw(gc);
    }

}
