package com.raymedis.text_on_canvas.modules;

import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.List;

public class TCanvasPane extends Pane {

    // Core components
    private final Canvas canvas;
    private final TextField textField;
    private final Group group;

    // Text management
    private List<TextItem> textItems = new ArrayList<>();

    // State variables
    private TextItem editingItem = null;
    private TextItem selectedItem = null;
    private double clickX, clickY;
    private boolean dragging = false;
    private double dragOffsetX, dragOffsetY;

    // Canvas positioning
    private double canvasOffsetX = 0;
    private double canvasOffsetY = 0;

    public TCanvasPane() {
        // Initialize core components
        this.canvas = new Canvas(800, 600); // Fixed canvas size
        this.textField = new TextField();
        this.group = new Group(canvas, textField);

        // Configure the group with proper clipping
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        group.setClip(clip);

        // Configure text field appearance
        textField.setVisible(false);
        textField.setPromptText("Enter text...");
        textField.setStyle("-fx-background-radius: 4; -fx-border-radius: 4; -fx-border-color: #4a90e2;");
        textField.setPrefWidth(200);

        // Add to pane
        getChildren().add(group);

        // Setup layout bindings for dynamic sizing
        setupLayoutBindings();

        // Setup event handlers for all interactions
        setupEventHandlers();

        // Initial draw
        redraw();
    }

    private void setupLayoutBindings() {
        // Center the canvas within the pane
        widthProperty().addListener((obs, oldVal, newVal) -> {
            positionCanvas();
            redraw();
        });

        heightProperty().addListener((obs, oldVal, newVal) -> {
            positionCanvas();
            redraw();
        });

        // Also bind to width/height changes for proper resizing
        this.widthProperty().addListener((obs, oldVal, newVal) -> {
            redraw();
        });

        this.heightProperty().addListener((obs, oldVal, newVal) -> {
            redraw();
        });
    }

    private void positionCanvas() {
        double paneWidth = getWidth();
        double paneHeight = getHeight();
        double canvasWidth = canvas.getWidth();
        double canvasHeight = canvas.getHeight();

        // Calculate offsets to center the canvas
        canvasOffsetX = (paneWidth - canvasWidth) / 2;
        canvasOffsetY = (paneHeight - canvasHeight) / 2;

        // Ensure offsets are not negative
        canvasOffsetX = Math.max(0, canvasOffsetX);
        canvasOffsetY = Math.max(0, canvasOffsetY);

        // Position the canvas in the center
        canvas.setLayoutX(canvasOffsetX);
        canvas.setLayoutY(canvasOffsetY);

        // Update text field position if needed
        if (textField.isVisible()) {
            textField.setLayoutX(canvasOffsetX + clickX);
            textField.setLayoutY(canvasOffsetY + clickY - 20);
        }
    }

    private void onLayoutXChanged(double newX) {
        this.canvas.setLayoutX(newX + canvasOffsetX);
        this.textField.setLayoutX(newX + canvasOffsetX);
    }

    private void onLayoutYChanged(double newY) {
        this.canvas.setLayoutY(newY + canvasOffsetY);
        this.textField.setLayoutY(newY + canvasOffsetY);
    }

    private void setupEventHandlers() {
        // Canvas mouse handlers
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleDrag);
        canvas.setOnMouseReleased(this::handleRelease);
        canvas.setOnMouseClicked(this::handleClick);

        // TextField key handler
        textField.setOnKeyPressed(this::handleKeyPress);

        // Listen for size changes to reposition
        this.widthProperty().addListener((obs, oldVal, newVal) -> positionCanvas());
        this.heightProperty().addListener((obs, oldVal, newVal) -> positionCanvas());
    }

    private void handleMousePressed(MouseEvent event) {
        // Convert to canvas coordinates
        clickX = event.getX();
        clickY = event.getY();

        // Check if click is within canvas
        if (isWithinCanvasBounds(clickX, clickY)) {
            selectedItem = findTextAt(clickX, clickY);

            if (selectedItem != null && event.getClickCount() == 1 && event.getButton() == MouseButton.PRIMARY) {
                // Prepare for drag
                dragging = true;
                dragOffsetX = clickX - selectedItem.getX();
                dragOffsetY = clickY - selectedItem.getY();
                textField.setVisible(false);
            }
        }
    }

    private void handleDrag(MouseEvent event) {
        // Convert to canvas coordinates
        double x = event.getX();
        double y = event.getY();

        if (isWithinCanvasBounds(x, y) && dragging && selectedItem != null) {
            selectedItem.setX(x - dragOffsetX);
            selectedItem.setY(y - dragOffsetY);
            redraw();
        }
    }

    private void handleRelease(MouseEvent event) {
        dragging = false;
        selectedItem = null;
    }

    private void handleClick(MouseEvent event) {
        // Convert to canvas coordinates
        clickX = event.getX();
        clickY = event.getY();

        // Only handle clicks within canvas
        if (isWithinCanvasBounds(clickX, clickY)) {
            TextItem clickedItem = findTextAt(clickX, clickY);

            if (event.getClickCount() == 2 && clickedItem != null) {
                // Double click to edit
                editingItem = clickedItem;
                textField.setText(editingItem.getText());
                textField.setLayoutX(canvasOffsetX + clickX);
                textField.setLayoutY(canvasOffsetY + clickY - 20);
                textField.setVisible(true);
                textField.requestFocus();
            } else if (clickedItem == null && event.getClickCount() == 1) {
                // Single click on empty space → new text
                editingItem = null;
                textField.setText("");
                textField.setLayoutX(canvasOffsetX + clickX);
                textField.setLayoutY(canvasOffsetY + clickY - 20);
                textField.setVisible(true);
                textField.requestFocus();
            }

            redraw();
        }
    }

    private void handleKeyPress(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER) {
            commitText();
        } else if (e.getCode() == KeyCode.ESCAPE) {
            cancelEdit();
        }
    }

    private void commitText() {
        String newText = textField.getText().trim();
        if (!newText.isEmpty()) {
            if (editingItem != null) {
                editingItem.setText(newText);
            } else {
                textItems.add(new TextItem(newText, clickX, clickY));
            }
        }

        textField.setVisible(false);
        editingItem = null;
        redraw();
    }

    private void cancelEdit() {
        textField.setVisible(false);
        editingItem = null;
    }

    public void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw white background
        gc.setFill(Color.YELLOW);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw all text items
        gc.setFont(Font.font(16));

        for (TextItem item : textItems) {
            // Highlight selected text
            if (item == selectedItem || item == editingItem) {
                gc.setFill(Color.BLUE);
            } else {
                gc.setFill(Color.BLACK);
            }
            gc.fillText(item.getText(), item.getX(), item.getY());
        }
    }

    private TextItem findTextAt(double x, double y) {
        for (TextItem item : textItems) {
            double w = getTextWidth(item.getText());
            double h = 20; // approx height
            if (x >= item.getX() && x <= item.getX() + w &&
                    y >= item.getY() - h && y <= item.getY()) {
                return item;
            }
        }
        return null;
    }

    private double getTextWidth(String text) {
        // More accurate text measurement
        javafx.scene.text.Text tempText = new javafx.scene.text.Text(text);
        tempText.setFont(Font.font(16));
        return tempText.getLayoutBounds().getWidth();
    }

    private boolean isWithinCanvasBounds(double x, double y) {
        return x >= 0 && x <= canvas.getWidth() && y >= 0 && y <= canvas.getHeight();
    }

    /**
     * Simple API for adding text - just pass text and position
     */
    public void addText(String text, double x, double y) {
        // Ensure position is within canvas bounds
        double boundedX = Math.max(0, Math.min(x, canvas.getWidth()));
        double boundedY = Math.max(0, Math.min(y, canvas.getHeight()));

        textItems.add(new TextItem(text, boundedX, boundedY));
        redraw();
    }

    /**
     * Clear all text from the canvas
     */
    public void clearAll() {
        textItems.clear();
        redraw();
    }

    /**
     * Get the underlying canvas (for advanced operations if needed)
     */
    public Canvas getCanvas() {
        return canvas;
    }

    /**
     * Get the actual canvas width (fixed size)
     */
    public double getCanvasWidth() {
        return canvas.getWidth();
    }

    /**
     * Get the actual canvas height (fixed size)
     */
    public double getCanvasHeight() {
        return canvas.getHeight();
    }
}