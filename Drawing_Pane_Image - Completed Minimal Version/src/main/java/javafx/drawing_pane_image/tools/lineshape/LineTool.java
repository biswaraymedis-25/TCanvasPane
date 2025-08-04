package javafx.drawing_pane_image.tools.lineshape;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.drawing_pane_image.Controller.DrawingModel;

import java.util.ArrayList;
import java.util.List;

public class LineTool {
    private final List<Point2D> points = new ArrayList<>();
    private final DrawingModel model;
    private int draggingPointIndex = -1;
    private LineShape selectedShape = null;

    public LineTool(DrawingModel model) {
        this.model = model;
    }



        public void onMouseDragged(MouseEvent e) {
        if (selectedShape != null && draggingPointIndex != -1) {
            List<Point2D> pts = selectedShape.getPoints();
            Point2D[] newPts = pts.toArray(new Point2D[0]);
            newPts[draggingPointIndex] = new Point2D(e.getX(), e.getY());
            selectedShape.update(newPts);
        }
    }

    public void onMouseReleased(MouseEvent e) {
        draggingPointIndex = -1;
    }

    public void onMousePressed(MouseEvent e) {
        Point2D clicked = new Point2D(e.getX(), e.getY());
        boolean isCtrlDown = e.isControlDown();
        System.out.println("[LineTool] Mouse Pressed at: " + clicked);

        if (!isCtrlDown) {
            for (Object obj : model.getShapes()) {
                if (obj instanceof LineShape l) l.setSelected(false);
            }
        }

        for (Object obj : model.getShapes()) {
            if (obj instanceof LineShape line) {
                List<Point2D> pts = line.getPoints();
                for (int i = 0; i < pts.size(); i++) {
                    if (pts.get(i).distance(clicked) < 6) {
                        line.setSelected(true);
                        draggingPointIndex = i;
                        selectedShape = line;
                        System.out.println("[LineTool] Selected existing point.");
                        return;
                    }
                }
            }
        }

        draggingPointIndex = -1;
        selectedShape = null;
        points.add(clicked);
        System.out.println("[LineTool] Added point. Total points: " + points.size());

        if (points.size() == 2) {
            LineShape shape = new LineShape(points.get(0), points.get(1));
            model.addShape(shape);
            System.out.println("[LineTool] New line created and added to model.");
            points.clear();
        }
    }

    public void drawPreview(GraphicsContext gc) {
        gc.setLineWidth(2);
        gc.setStroke(Color.web("#ec641c")); // Orange line
        gc.setFill(Color.YELLOW);           // Yellow dots

        // ✅ Always draw all selected points
        for (Point2D pt : points) {
            gc.fillOval(pt.getX() - 4, pt.getY() - 4, 8, 8); // small yellow dot
        }

        // ✅ If 2 points, draw line also
        if (points.size() == 2) {
            gc.strokeLine(points.get(0).getX(), points.get(0).getY(),
                    points.get(1).getX(), points.get(1).getY());
        }
    }


}
