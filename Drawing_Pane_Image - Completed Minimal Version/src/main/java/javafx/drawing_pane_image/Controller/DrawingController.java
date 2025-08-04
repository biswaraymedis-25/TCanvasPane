package javafx.drawing_pane_image.Controller;

import javafx.drawing_pane_image.Tool;
import javafx.drawing_pane_image.tools.ToolRegistry;
import javafx.drawing_pane_image.DrawableShape;
import javafx.drawing_pane_image.tools.angleshape.AngleShape;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;

import java.util.*;

public class DrawingController {
    private final DrawingCanvas canvas;
    private final DrawingModel model;
    private final ToolRegistry toolRegistry;
    private Tool currentTool;
    private final List<Object> clipboard = new ArrayList<>();

    public DrawingController(double width, double height) {
        model = new DrawingModel();
        canvas = new DrawingCanvas(width, height);
        canvas.setModel(model);
        toolRegistry = new ToolRegistry(model);

        for (Map.Entry<String, Tool> entry : toolRegistry.getTools().entrySet()) {
            canvas.registerTool(entry.getKey(), entry.getValue());
        }

        setToolByName("Angle (Normal)");
    }

    public void setToolByName(String name) {
        Tool tool = toolRegistry.getTools().get(name);
        if (tool != null) {
            currentTool = tool;
            canvas.setTool(tool);
            canvas.setToolHandler((e, gc, type) -> {
                switch (type) {
                    case "pressed" -> tool.onMousePressed(e);
                    case "dragged" -> tool.onMouseDragged(e);
                    case "released" -> tool.onMouseReleased(e);
                    case "preview" -> tool.drawPreview(gc);
                }
            });
            canvas.redraw();
        }
    }

    public Canvas getCanvas() {
        return canvas;
    }

    public Set<String> getToolNames() {
        return toolRegistry.getTools().keySet();
    }

    public void loadImage(Image image) {
        model.setBackgroundImage(image);
        canvas.redraw();
    }

    public void deleteSelectedShapes() {
        List<Object> toDelete = new ArrayList<>();
        for (Object shape : model.getShapes()) {
            if (shape instanceof AngleShape angle && angle.isSelected()) {
                toDelete.add(angle);
            }
        }
        for (Object shape : toDelete) {
            model.removeShape(shape);
        }
        canvas.redraw();
    }

    public void copySelected() {
        clipboard.clear();
        for (Object shape : model.getShapes()) {
            if (shape instanceof AngleShape angle && angle.isSelected()) {
                clipboard.add(angle.copy());
            }
        }
    }

    public void pasteCopied() {
        for (Object copied : clipboard) {
            if (copied instanceof AngleShape angle) {
                AngleShape clone = angle.copy();
                List<Point2D> pts = clone.getPoints();
                Point2D[] offsetPts = pts.stream().map(p -> p.add(20, 20)).toArray(Point2D[]::new);
                clone.update(offsetPts);
                model.addShape(clone);
            }
        }
        canvas.redraw();
    }

    public void undo() {
        model.undo();
        canvas.redraw();
    }

    public void redo() {
        model.redo();
        canvas.redraw();
    }
}
