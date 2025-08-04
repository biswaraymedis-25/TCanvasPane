package javafx.drawing_pane_image.modules.lineshape;

import javafx.drawing_pane_image.core.IDrawTool;
import javafx.drawing_pane_image.model.DrawingModel;
import javafx.drawing_pane_image.utils.SerializablePoint;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Unified class for handling both the Line Tool logic and the Line Shape data/rendering.
 * Implements IDrawTool to fulfill both roles.
 */
public class DrawLine implements IDrawTool {
    // --- Fields for Tool Logic ---
    private final DrawingModel model;
    private final List<Point2D> toolPreviewPoints = new ArrayList<>(); // Renamed for clarity

    // --- Fields for Shape Data/Rendering ---
    private List<SerializablePoint> shapePoints = new ArrayList<>(); // Renamed from 'points' for clarity
    private boolean shapeSelected = false; // Renamed from 'selected' for clarity

    // --- Constructor ---
    public DrawLine(DrawingModel model) {
        this.model = model;
    }

    // Constructor for creating a shape instance directly (e.g., from points or copy)
    public DrawLine(SerializablePoint start, SerializablePoint end) {
        this.model = null; // Not used for pure shape instances
        this.shapePoints = new ArrayList<>(Arrays.asList(start, end));
        this.toolPreviewPoints.clear(); // Ensure tool state is clean
    }

    // --- IDrawTool Methods (Tool Interface Part) ---

    @Override
    public String getName() {
        return "Unified Line Tool";
    }

    @Override
    public void onMousePressed(MouseEvent e) {
        Point2D clicked = new Point2D(e.getX(), e.getY());
        boolean isCtrlDown = e.isControlDown();

        if (!isCtrlDown) {
            for (var shape : model.getShapes()) {
                if (shape instanceof DrawLine drawLine) drawLine.setSelected(false);
            }
        }

        // Check if clicking on an existing shape point
        for (var shape : model.getShapes()) {
            if (shape instanceof DrawLine lineToolShape) {
                List<Point2D> pts = lineToolShape.getPoints().stream()
                        .map(SerializablePoint::toPoint2D)
                        .toList();

                for (int i = 0; i < pts.size(); i++) {
                    if (pts.get(i).distance(clicked) <= 6) {
                        lineToolShape.setSelected(true);
                        // Dragging logic would need to be handled by ToolServiceManager
                        // routing the event to the correct shape instance.
                        return;
                    }
                }
            }
        }

        // Start new line (tool preview logic)
        toolPreviewPoints.add(clicked);

        if (toolPreviewPoints.size() == 2) {
            // Create a new UnifiedLineTool instance representing the shape
            DrawLine newLineShape = new DrawLine(
                    SerializablePoint.from(toolPreviewPoints.get(0)),
                    SerializablePoint.from(toolPreviewPoints.get(1))
            );
            model.addShape(newLineShape);
            toolPreviewPoints.clear();
        }
    }

    @Override
    public void onMouseDragged(MouseEvent e) {
        // Dragging logic for existing shapes should be handled by ToolServiceManager
        // calling the correct shape instance's method. This placeholder does nothing
        // specific for preview dragging in the merged structure.
    }

    @Override
    public void onMouseReleased(MouseEvent e) {
        // Typically nothing specific needed on release for line tool
    }

    @Override
    public void drawPreview(GraphicsContext gc) {
        gc.setLineWidth(2);
        gc.setStroke(Color.web("#ec641c"));
        gc.setFill(Color.YELLOW);

        for (Point2D pt : toolPreviewPoints) {
            gc.fillOval(pt.getX() - 4, pt.getY() - 4, 8, 8);
        }

        if (toolPreviewPoints.size() == 2) {
            gc.strokeLine(toolPreviewPoints.get(0).getX(), toolPreviewPoints.get(0).getY(),
                    toolPreviewPoints.get(1).getX(), toolPreviewPoints.get(1).getY());
        }
    }

    // --- IDrawTool Methods (ShapeElement Interface Part) ---

    @Override
    public void draw(GraphicsContext gc) {
        if (shapePoints == null || shapePoints.size() < 2) {
            System.err.println("UnifiedLineTool.draw: Invalid points list (null or size < 2)");
            return;
        }
        Point2D p1 = shapePoints.get(0).toPoint2D();
        Point2D p2 = shapePoints.get(1).toPoint2D();

        gc.setLineWidth(2);
        gc.setStroke(shapeSelected ? Color.BLUE : Color.web("#ec641c"));
        gc.strokeLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());

        gc.setFill(Color.YELLOW);
        for (SerializablePoint pt : shapePoints) {
            Point2D p = pt.toPoint2D();
            gc.fillOval(p.getX() - 4, p.getY() - 4, 8, 8);
        }

        if (shapeSelected) {
            gc.setStroke(Color.BLUE);
            for (SerializablePoint pt : shapePoints) {
                Point2D p = pt.toPoint2D();
                gc.strokeOval(p.getX() - 5, p.getY() - 5, 10, 10);
            }
        }
    }

    @Override
    public boolean contains(Point2D point) {
        if (shapePoints == null) return false;
        for (SerializablePoint p : shapePoints) {
            if (p.toPoint2D().distance(point) <= 6) return true;
        }
        return false;
    }

    @Override
    public void update(SerializablePoint... newPoints) {
        if (newPoints.length == 2) {
            this.shapePoints.clear();
            this.shapePoints.addAll(Arrays.asList(newPoints));
        }
    }

    @Override
    public List<SerializablePoint> getPoints() {
        // Return a copy to prevent external modification?
        // return new ArrayList<>(shapePoints);
        // Or return direct reference?
        return shapePoints;
    }

    @Override
    public DrawLine copy() {
        if (shapePoints == null || shapePoints.size() < 2) {
            System.err.println("UnifiedLineTool.copy: Cannot copy invalid element");
            return new DrawLine(model); // Return a new tool instance, or handle differently
        }
        return new DrawLine(shapePoints.get(0), shapePoints.get(1));
    }

    @Override
    public boolean isSelected() {
        return shapeSelected;
    }

    @Override
    public void setSelected(boolean selected) {
        this.shapeSelected = selected;
    }
}