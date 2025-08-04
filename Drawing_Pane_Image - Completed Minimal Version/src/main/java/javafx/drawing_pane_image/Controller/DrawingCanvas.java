package javafx.drawing_pane_image.Controller;

import javafx.drawing_pane_image.DrawableShape;
import javafx.drawing_pane_image.Tool;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DrawingCanvas extends Canvas {
    private Tool currentTool;
    private DrawingModel model;
    private ToolHandler toolHandler;

    private final Map<String, Tool> toolMap = new HashMap<>();

    public DrawingCanvas(double width, double height) {
        super(width, height);
        addEventHandlers();
    }

    public void registerTool(String name, Tool tool) {
        toolMap.put(name, tool);
    }

    public Set<String> getRegisteredToolNames() {
        return toolMap.keySet();
    }

    @FunctionalInterface
    public interface ToolHandler {
        void handle(MouseEvent e, GraphicsContext gc, String type);
    }

    public void setToolHandler(ToolHandler handler) {
        this.toolHandler = handler;
    }

    public void setModel(DrawingModel model) {
        this.model = model;
    }

    public void setTool(Tool tool) {
        this.currentTool = tool;
    }

    private void handleEvent(MouseEvent e, String type) {
        if (toolHandler != null && currentTool != null) {
            GraphicsContext gc = getGraphicsContext2D();
            toolHandler.handle(e, gc, type);
        }
        redraw();
    }

    public void redraw() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, getWidth(), getHeight());

        if (model.getBackgroundImage() != null) {
            gc.drawImage(model.getBackgroundImage(), 0, 0, getWidth(), getHeight());
        }

        for (Object shape : model.getShapes()) {
            if (shape instanceof DrawableShape drawable) {
                drawable.draw(gc);
            }
        }

        if (toolHandler != null && currentTool != null) {
            toolHandler.handle(null, gc, "preview");
        }
    }

    private void addEventHandlers() {
        this.setOnMousePressed(e -> {
            if (currentTool == null) {
                handleShapeSelection(e);
            } else {
                handleEvent(e, "pressed");
            }
        });

        this.setOnMouseDragged(e -> handleEvent(e, "dragged"));
        this.setOnMouseReleased(e -> handleEvent(e, "released"));

        this.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case DELETE -> {
                    model.getShapes().removeIf(s ->
                            s instanceof DrawableShape d && d.contains(new Point2D(0, 0)) && d instanceof javafx.drawing_pane_image.tools.angleshape.AngleShape a && a.isSelected()
                    );
                    redraw();
                }
            }
        });
        this.setFocusTraversable(true);
    }

    private void handleShapeSelection(MouseEvent e) {
        Point2D clicked = new Point2D(e.getX(), e.getY());
        boolean ctrl = e.isControlDown();

        for (Object shape : model.getShapes()) {
            if (shape instanceof DrawableShape d && d.contains(clicked)) {
                if (shape instanceof javafx.drawing_pane_image.tools.angleshape.AngleShape angle) {
                    if (ctrl) {
                        angle.setSelected(!angle.isSelected());
                    } else {
                        deselectAll();
                        angle.setSelected(true);
                    }
                    break;
                }
            }
        }
        redraw();
    }

    private void deselectAll() {
        for (Object shape : model.getShapes()) {
            if (shape instanceof javafx.drawing_pane_image.tools.angleshape.AngleShape angle) {
                angle.setSelected(false);
            }
        }
    }
}
