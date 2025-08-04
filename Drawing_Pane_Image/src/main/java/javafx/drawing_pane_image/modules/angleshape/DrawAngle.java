package javafx.drawing_pane_image.modules.angleshape;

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
import java.util.stream.Collectors;

/**
 * Unified class for handling both the Angle Tool logic and the Angle Shape data/rendering.
 * Implements IDrawTool to fulfill both roles.
 */
public class DrawAngle implements IDrawTool {
    // --- Fields for Tool Logic ---
    private final DrawingModel model;
    private final List<Point2D> toolPreviewPoints = new ArrayList<>(); // Renamed for clarity
    private int draggingPointIndex = -1;
    private boolean toolSelectedShapeFlag = false; // Flag to indicate if this instance is the selected one in tool logic

    // --- Fields for Shape Data/Rendering ---
    private List<SerializablePoint> shapePoints = new ArrayList<>(); // Renamed from 'points' for clarity
    private boolean shapeSelected = false; // Renamed from 'selected' for clarity

    // --- Constructor ---
    public DrawAngle(DrawingModel model) {
        this.model = model;
        // Shape fields will be initialized via update/copy methods or constructors if needed for loading
    }

    // Constructor for creating a shape instance directly (e.g., from points or copy)
    public DrawAngle(SerializablePoint p1, SerializablePoint p2, SerializablePoint p3) {
        this.model = null; // Not used for pure shape instances
        this.shapePoints = new ArrayList<>(Arrays.asList(p1, p2, p3));
        this.toolPreviewPoints.clear(); // Ensure tool state is clean
        this.draggingPointIndex = -1;
        this.toolSelectedShapeFlag = false;
    }

    // --- IDrawTool Methods (Tool Interface Part) ---

    @Override
    public String getName() {
        return "Unified Angle Tool";
    }

    @Override
    public void onMousePressed(MouseEvent e) {
        Point2D clicked = new Point2D(e.getX(), e.getY());
        boolean isCtrlDown = e.isControlDown();

        if (!isCtrlDown) {
            // Deselect all other shapes/tools in the model
            for (var shape : model.getShapes()) {
                if (shape instanceof DrawAngle uat) {
                    uat.setSelected(false);
                }
            }
        }

        // Check if clicking on an existing shape point
        for (var shape : model.getShapes()) {
            if (shape instanceof DrawAngle angleToolShape) {
                List<Point2D> pts = angleToolShape.getPoints().stream().map(SerializablePoint::toPoint2D).toList();
                for (int i = 0; i < pts.size(); i++) {
                    if (pts.get(i).distance(clicked) <= 6) {
                        angleToolShape.setSelected(true);
                        // Store reference or flag locally if needed for dragging logic
                        // Here, we rely on the shape's own 'selected' flag
                        this.draggingPointIndex = i; // Set dragging index on the tool instance handling the event
                        // We need a way to reference the shape being dragged.
                        // For simplicity in this merge, let's assume the model handles finding the selected shape
                        // during drag. The tool just sets its own dragging state based on hit detection.
                        // A more robust way would be to store the selected shape reference in the tool manager.
                        return;
                    }
                }
            }
        }

        // Start new angle drawing (tool preview logic)
        this.draggingPointIndex = -1;
        // Find the actual selected shape in the model if one was selected above
        // For this example, we'll manage selection state directly
        toolPreviewPoints.add(clicked);

        if (toolPreviewPoints.size() == 3) {
            // Create a new UnifiedAngleTool instance representing the shape
            List<SerializablePoint> newShapePoints = toolPreviewPoints.stream()
                    .map(SerializablePoint::from)
                    .collect(Collectors.toList());
            DrawAngle newAngleShape = new DrawAngle(
                    newShapePoints.get(0), newShapePoints.get(1), newShapePoints.get(2)
            );
            model.addShape(newAngleShape);
            toolPreviewPoints.clear();
        }
    }

    @Override
    public void onMouseDragged(MouseEvent e) {
        // Find the selected shape in the model to drag
        // This logic assumes only one shape can be selected for dragging at a time
        // and that the tool manager correctly identifies which shape is being interacted with.
        // For this merged class, we simplify: the instance whose onMouseDragged is called
        // IS the one being dragged (if draggingPointIndex is valid).
        // This requires the ToolServiceManager to call the correct instance's method.

        // The logic here needs to be tied to the specific instance that is selected/dragged.
        // Let's assume 'this' instance is the one being dragged if draggingPointIndex != -1
        // This works if the ToolServiceManager correctly routes the event.
        if (this.draggingPointIndex != -1 && this.isSelected()) {
            // Update the shape points of THIS instance
            List<SerializablePoint> currentPoints = this.getPoints();
            if (currentPoints != null && this.draggingPointIndex < currentPoints.size()) {
                SerializablePoint[] updated = currentPoints.toArray(new SerializablePoint[0]);
                updated[this.draggingPointIndex] = SerializablePoint.from(new Point2D(e.getX(), e.getY()));
                this.update(updated); // Update THIS instance's points
            }
        }
        // If it's a preview being dragged (before shape creation), update toolPreviewPoints
        // This part is tricky in a merged class. Better handled in ToolServiceManager
        // by checking if a shape is selected or not.
    }

    @Override
    public void onMouseReleased(MouseEvent e) {
        this.draggingPointIndex = -1;
    }

    @Override
    public void drawPreview(GraphicsContext gc) {
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1);
        gc.setFill(Color.YELLOW);

        for (Point2D pt : toolPreviewPoints) {
            gc.fillOval(pt.getX() - 3, pt.getY() - 3, 6, 6);
        }

        if (toolPreviewPoints.size() >= 2) {
            gc.strokeLine(toolPreviewPoints.get(0).getX(), toolPreviewPoints.get(0).getY(),
                    toolPreviewPoints.get(1).getX(), toolPreviewPoints.get(1).getY());
        }

        if (toolPreviewPoints.size() == 3) {
            gc.strokeLine(toolPreviewPoints.get(1).getX(), toolPreviewPoints.get(1).getY(),
                    toolPreviewPoints.get(2).getX(), toolPreviewPoints.get(2).getY());

            double angle = calculateAngle(toolPreviewPoints.get(0), toolPreviewPoints.get(1), toolPreviewPoints.get(2));
            gc.fillText(String.format("%.1f°", angle),
                    toolPreviewPoints.get(1).getX() + 5, toolPreviewPoints.get(1).getY() - 5);
        }
    }

    private double calculateAngle(Point2D p1, Point2D p2, Point2D p3) {
        Point2D v1 = p1.subtract(p2);
        Point2D v2 = p3.subtract(p2);
        return Math.toDegrees(Math.acos(v1.dotProduct(v2) / (v1.magnitude() * v2.magnitude())));
    }

    // --- IDrawTool Methods (ShapeElement Interface Part) ---

    @Override
    public void draw(GraphicsContext gc) {
        if (shapePoints == null || shapePoints.size() < 3) {
            System.err.println("UnifiedAngleTool.draw: Invalid points list (null or size < 3)");
            return;
        }
        Point2D a = shapePoints.get(0).toPoint2D();
        Point2D b = shapePoints.get(1).toPoint2D();
        Point2D c = shapePoints.get(2).toPoint2D();

        gc.setStroke(shapeSelected ? Color.BLUE : Color.ORANGE);
        gc.setLineWidth(2);
        gc.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
        gc.strokeLine(b.getX(), b.getY(), c.getX(), c.getY());

        gc.setFill(Color.YELLOW);
        for (Point2D pt : List.of(a, b, c)) {
            gc.fillOval(pt.getX() - 4, pt.getY() - 4, 8, 8);
            if (shapeSelected) gc.strokeOval(pt.getX() - 5, pt.getY() - 5, 10, 10);
        }

        double angle = calculateAngle(a, b, c);
        gc.fillText(String.format("%.1f°", angle), b.getX() + 5, b.getY() - 5);
    }

    @Override
    public boolean contains(Point2D point) {
        if (shapePoints == null) return false;
        return shapePoints.stream()
                .anyMatch(p -> p.toPoint2D().distance(point) <= 6);
    }

    @Override
    public void update(SerializablePoint... newPoints) {
        if (newPoints.length == 3) {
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
    public DrawAngle copy() {
        if (shapePoints == null || shapePoints.size() < 3) {
            System.err.println("UnifiedAngleTool.copy: Cannot copy invalid element");
            return new DrawAngle(model); // Return a new tool instance, or handle differently
        }
        return new DrawAngle(shapePoints.get(0), shapePoints.get(1), shapePoints.get(2));
    }

    @Override
    public boolean isSelected() {
        // This could refer to tool selection or shape selection.
        // For a merged class, it's ambiguous. Let's assume it refers to shape selection
        // as that's more common for ShapeElement methods.
        return shapeSelected;
    }

    @Override
    public void setSelected(boolean selected) {
        // See comment in isSelected()
        this.shapeSelected = selected;
        // Optionally, if this also affects tool behavior, update toolSelectedShapeFlag
        // if (selected) { this.toolSelectedShapeFlag = true; }
        // else { this.toolSelectedShapeFlag = false; }
    }
}