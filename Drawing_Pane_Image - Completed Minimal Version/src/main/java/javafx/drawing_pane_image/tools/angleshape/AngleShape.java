package javafx.drawing_pane_image.tools.angleshape;

import javafx.drawing_pane_image.DrawableShape;
import javafx.drawing_pane_image.utils.SerializablePoint2D;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AngleShape implements DrawableShape, Serializable {
    private List<SerializablePoint2D> points;
    private boolean selected = false;

    public AngleShape(Point2D p1, Point2D p2, Point2D p3) {
        this.points = Arrays.asList(p1, p2, p3)
                .stream().map(SerializablePoint2D::from).collect(Collectors.toList());
    }

    @Override
    public void draw(GraphicsContext gc) {
        redraw(gc);
    }

    public void redraw(GraphicsContext gc) {
        gc.setLineWidth(2);
        gc.setStroke(selected ? Color.BLUE : Color.web("#ec641c"));
        gc.setFill(Color.YELLOW);

        Point2D p1 = points.get(0).toPoint2D();
        Point2D p2 = points.get(1).toPoint2D();
        Point2D p3 = points.get(2).toPoint2D();

        gc.strokeLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        gc.strokeLine(p2.getX(), p2.getY(), p3.getX(), p3.getY());

        drawPoint(gc, p1);
        drawPoint(gc, p2);
        drawPoint(gc, p3);

        double angle = calculateAngle(p1, p2, p3);
        gc.fillText(String.format("%.1f°", angle), p2.getX() + 5, p2.getY() - 5);

        if (selected) {
            gc.setFill(Color.BLUE);
            for (Point2D pt : getPoints()) {
                gc.fillOval(pt.getX() - 5, pt.getY() - 5, 10, 10);
            }
        }
    }

    private void drawPoint(GraphicsContext gc, Point2D pt) {
        gc.fillOval(pt.getX() - 4, pt.getY() - 4, 8, 8);
    }

    private double calculateAngle(Point2D p1, Point2D p2, Point2D p3) {
        Point2D a = p1.subtract(p2);
        Point2D b = p3.subtract(p2);
        double angle = Math.acos(a.dotProduct(b) / (a.magnitude() * b.magnitude()));
        return Math.toDegrees(angle);
    }

    @Override
    public boolean contains(Point2D point) {
        return getPoints().stream().anyMatch(p -> p.distance(point) <= 6);
    }

    @Override
    public void update(Point2D... newPoints) {
        if (newPoints.length == 3) {
            this.points = Arrays.stream(newPoints)
                    .map(SerializablePoint2D::from)
                    .collect(Collectors.toList());
        }
    }

    @Override
    public List<Point2D> getPoints() {
        return points.stream().map(SerializablePoint2D::toPoint2D).collect(Collectors.toList());
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isSelected() {
        return selected;
    }

    public AngleShape copy() {
        return new AngleShape(getPoints().get(0), getPoints().get(1), getPoints().get(2));
    }
}
