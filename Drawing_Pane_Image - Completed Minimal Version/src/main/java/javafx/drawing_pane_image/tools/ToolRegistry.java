package javafx.drawing_pane_image.tools;

import javafx.drawing_pane_image.Controller.DrawingModel;
import javafx.drawing_pane_image.Tool;
import javafx.drawing_pane_image.tools.angleshape.AngleTool;
import javafx.drawing_pane_image.tools.lineshape.LineTool;

import java.util.HashMap;
import java.util.Map;

public class ToolRegistry {
    private final Map<String, Tool> tools = new HashMap<>();

    public ToolRegistry(DrawingModel model) {
        // Auto-register tools
        tools.put("Angle (Normal)", new AngleTool(model));
//        tools.put("Line", new LineTool(model));

        // ✅ Add more tools here
        // tools.put("Circle", new CircleTool(model));
        // tools.put("Rectangle", new RectangleTool(model));
    }

    public Map<String, Tool> getTools() {
        return tools;
    }
}
