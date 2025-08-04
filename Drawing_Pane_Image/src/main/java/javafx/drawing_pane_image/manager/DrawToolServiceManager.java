// javafx/drawing_pane_image/manager/DrawToolServiceManager.java
package javafx.drawing_pane_image.manager;

import javafx.drawing_pane_image.core.IDrawTool;
import javafx.drawing_pane_image.model.DrawingModel;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;
import java.util.List;

public class DrawToolServiceManager {

    private Canvas canvas; // Make it non-final so it can be set later
    // --- Direct Tool Management ---
    private final IDrawTool lineToolInstance;
    private final IDrawTool angleToolInstance;
    private IDrawTool activeTool;
    private final DrawingModel drawingModel;

    // Constructor WITHOUT Canvas
    public DrawToolServiceManager() { // Remove Canvas parameter
        this.canvas = null; // Initialize to null
        this.drawingModel = new DrawingModel();


        this.lineToolInstance = createLineToolInstance();
        this.angleToolInstance = createAngleToolInstance();

        // Initially, no tool is active
        this.activeTool = null;

    }

    // --- NEW METHOD: Set Canvas and complete initialization ---
    public void setCanvas(Canvas canvas) {
        if (this.canvas != null) {
            System.err.println("Warning: DrawToolServiceManager canvas is being set again.");
            // Depending on your needs, you might want to clean up old handlers first.
        }
        this.canvas = canvas;

        // Now that canvas is available, set up event handlers and key events
        if (this.canvas != null) {
            setupHandlers();
            this.canvas.setFocusTraversable(true);
            this.canvas.setOnKeyPressed(e -> {
                if (e.isControlDown() && e.getCode().toString().equals("Z")) {
                    drawingModel.undo();
                    redraw();
                } else if (e.isControlDown() && e.getCode().toString().equals("Y")) {
                    drawingModel.redo();
                    redraw();
                } else if (e.getCode().toString().equals("DELETE")) {
                    drawingModel.removeSelectedShapes();
                    redraw();
                }
            });
        } else {
            System.err.println("Warning: setCanvas was called with a null Canvas.");
        }
    }
    // --- END NEW METHOD ---

    // Factory methods (same logic, adjust if constructors change)
    private IDrawTool createLineToolInstance() {
        // Pass the DrawingModel to the constructor if required by DrawLine
        // Adjust the package name according to your project structure
        return new javafx.drawing_pane_image.modules.lineshape.DrawLine(drawingModel);
    }

    private IDrawTool createAngleToolInstance() {
        // Pass the DrawingModel to the constructor if required by DrawAngle
        // Adjust the package name according to your project structure
        return new javafx.drawing_pane_image.modules.angleshape.DrawAngle(drawingModel);
    }

    // Tool activation methods (same as before)
    public void setActiveToolInstance(IDrawTool toolInstance) {
        this.activeTool = toolInstance;
    }

    public void setActiveLineTool() {
        this.activeTool = this.lineToolInstance;
    }

    public void setActiveAngleTool() {
        this.activeTool = this.angleToolInstance;
    }

    public List<IDrawTool> getAvailableToolInstances() {
        List<IDrawTool> tools = new ArrayList<>();
        tools.add(lineToolInstance);
        tools.add(angleToolInstance);
        return tools;
    }

    // Getters
    public Canvas getCanvas() {
        return canvas;
    }

    public DrawingModel getModel() {
        return drawingModel;
    }

    public void setBackgroundImage(Image image) {
        drawingModel.setBackgroundImage(image);
    }

    // --- Event Handling (with null checks) ---
    private void setupHandlers() {
        if (canvas != null) { // Add null check
            canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, this::handleMousePressed);
            canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
            canvas.addEventHandler(MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
        } else {
            System.err.println("Cannot setup handlers: Canvas is null in setupHandlers");
        }
    }

    private void handleMousePressed(MouseEvent e) {
        // Delegate to the active tool's logic
        if (activeTool != null && canvas != null) { // Add canvas null check if needed inside
            activeTool.onMousePressed(e);
        }
        // Always redraw after a press action, as it might change selection or start a new shape
        redraw();
    }

    private void handleMouseDragged(MouseEvent e) {
        // Delegate to the active tool's logic
        if (activeTool != null && canvas != null) {
            activeTool.onMouseDragged(e);
        }
        // Redraw during drag to show live preview/tool interaction
        redraw();
    }

    private void handleMouseReleased(MouseEvent e) {
        // Delegate to the active tool's logic
        if (activeTool != null && canvas != null) {
            activeTool.onMouseReleased(e);
        }
        // Redraw after release, final state might have changed
        redraw();
    }

    // --- Drawing (with null checks) ---
    public void redrawCanvas() {
        // Add null check for canvas
        if (canvas == null) {
            System.err.println("Cannot redrawCanvas: Canvas is null");
            return;
        }
        clearCanvas();
        drawBackgroundImage();
        drawAllShapes();
        drawToolPreview();
    }

    public void redraw() {
        redrawCanvas();
    }

    private void clearCanvas() {
        // Add null check for canvas
        if (canvas != null) {
            GraphicsContext gc = canvas.getGraphicsContext2D();
            gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        }
    }

    private void drawBackgroundImage() {
        // Add null check for canvas
        if (canvas != null) {
            Image bg = drawingModel.getBackgroundImage();
            if (bg != null) {
                canvas.getGraphicsContext2D().drawImage(bg, 0, 0);
            }
        }
    }

    private void drawAllShapes() {
        // Add null check for canvas
        if (canvas != null) {
            GraphicsContext gc = canvas.getGraphicsContext2D();
            // Iterate through shapes in the model and draw them
            // NOTE: The type in DrawingModel should also be updated to List<IDrawTool>
            for (IDrawTool shape : drawingModel.getShapes()) {
                // Ensure it's a shape instance, not a tool logic instance
                shape.draw(gc);
            }
        }
    }

    private void drawToolPreview() {
        // Add null checks for canvas and activeTool
        if (canvas != null && activeTool != null) {
            activeTool.drawPreview(canvas.getGraphicsContext2D());
        }
    }
}