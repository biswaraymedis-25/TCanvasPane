package javafx.drawing_pane_image.utils;

import javafx.geometry.Point2D;
import java.io.Serializable;

public class SerializablePoint implements Serializable {
    private double x;
    private double y;

    public SerializablePoint(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Point2D toPoint2D() {
        return new Point2D(x, y);
    }

    public static SerializablePoint from(Point2D point) {
        return new SerializablePoint(point.getX(), point.getY());
    }

    // ✅ Missing getters added below:
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
