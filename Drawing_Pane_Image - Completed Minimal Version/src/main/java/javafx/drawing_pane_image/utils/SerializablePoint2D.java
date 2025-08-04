package javafx.drawing_pane_image.utils;

import javafx.geometry.Point2D;

import java.io.Serializable;

public class SerializablePoint2D implements Serializable {
    private double x, y;

    public SerializablePoint2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Point2D toPoint2D() {
        return new Point2D(x, y);
    }

    public static SerializablePoint2D from(Point2D point) {
        return new SerializablePoint2D(point.getX(), point.getY());
    }
}
