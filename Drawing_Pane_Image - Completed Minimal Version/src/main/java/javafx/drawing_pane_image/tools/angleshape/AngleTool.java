package javafx.drawing_pane_image.tools.angleshape;

import javafx.drawing_pane_image.Controller.DrawingModel;
import javafx.drawing_pane_image.Tool;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class AngleTool implements Tool {
    private static AngleTool instance;
    private final DrawingModel model;
    private final List<Point2D> points = new ArrayList<>();
    private int draggingPointIndex = -1;
    private AngleShape selectedShape = null;

    public AngleTool(DrawingModel model) {
        this.model = model;
    }

    public static AngleTool getInstance(DrawingModel model) {
        if (instance == null) instance = new AngleTool(model);
        return instance;
    }

    @Override
    public String getName() {
        return "Angle (Normal)";
    }

    @Override
    public void onMousePressed(MouseEvent e) {
        Point2D clicked = new Point2D(e.getX(), e.getY());
        boolean isCtrlDown = e.isControlDown();

        if (!isCtrlDown) {
            model.getShapes().forEach(obj -> {
                if (obj instanceof AngleShape a) a.setSelected(false);
            });
        }

        for (Object obj : model.getShapes()) {
            if (obj instanceof AngleShape angle) {
                List<Point2D> pts = angle.getPoints();
                for (int i = 0; i < pts.size(); i++) {
                    if (pts.get(i).distance(clicked) < 6) {
                        angle.setSelected(true);
                        draggingPointIndex = i;
                        selectedShape = angle;
                        return;
                    }
                }
            }
        }

        draggingPointIndex = -1;
        selectedShape = null;
        points.add(clicked);

        if (points.size() == 3) {
            model.addShape(new AngleShape(points.get(0), points.get(1), points.get(2)));
            points.clear();
        }
    }

    @Override
    public void onMouseDragged(MouseEvent e) {
        if (selectedShape != null && draggingPointIndex != -1) {
            List<Point2D> pts = selectedShape.getPoints();
            Point2D[] newPts = pts.toArray(new Point2D[0]);
            newPts[draggingPointIndex] = new Point2D(e.getX(), e.getY());
            selectedShape.update(newPts);
        }
    }

    @Override
    public void onMouseReleased(MouseEvent e) {
        draggingPointIndex = -1;
    }

    @Override
    public void drawPreview(GraphicsContext gc) {
        gc.setLineWidth(2);
        gc.setStroke(Color.web("#ec641c"));
        gc.setFill(Color.YELLOW);

        for (Point2D pt : points) {
            gc.fillOval(pt.getX() - 4, pt.getY() - 4, 8, 8);
        }

        if (points.size() >= 2) {
            gc.strokeLine(points.get(0).getX(), points.get(0).getY(),
                    points.get(1).getX(), points.get(1).getY());
        }

        if (points.size() == 3) {
            gc.strokeLine(points.get(1).getX(), points.get(1).getY(),
                    points.get(2).getX(), points.get(2).getY());

            double angle = calculateAngle(points.get(0), points.get(1), points.get(2));
            gc.fillText(String.format("%.1f°", angle),
                    points.get(1).getX() + 5, points.get(1).getY() - 5);
        }
    }

    private double calculateAngle(Point2D p1, Point2D p2, Point2D p3) {
        Point2D a = p1.subtract(p2);
        Point2D b = p3.subtract(p2);
        double angle = Math.acos(a.dotProduct(b) / (a.magnitude() * b.magnitude()));
        return Math.toDegrees(angle);
    }
}
