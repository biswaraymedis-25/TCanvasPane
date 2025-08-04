package com.raymedis.text_on_canvas.modules;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TextCanvasController {
    private final Canvas canvas;
    private final TextField textField;
    private final List<TextItem> textItems = new ArrayList<>();

    private double clickX, clickY;
    private boolean dragging = false;
    private double dragOffsetX, dragOffsetY;
    private TextItem editingItem = null;
    private TextItem selectedItem = null;

    private Con sumer<TextItem> onTextAdded;
    private Consumer<TextItem> onTextUpdated;
    private Consumer<TextItem> onTextRemoved;

    public TextCanvasController() {
        this.canvas = canvas;
        this.textField = textField;

        // Configure text field
        textField.setPromptText("Enter text...");
        textField.setStyle("-fx-background-radius: 4; -fx-border-radius: 4; -fx-border-color: #4a90e2;");

        // Set up event handlers
        setupEventHandlers();

        // Initial draw
        redraw();
    }

    private void setupEventHandlers() {
        // Canvas mouse handlers
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleDrag);
        canvas.setOnMouseReleased(this::handleRelease);
        canvas.setOnMouseClicked(this::handleClick);

        // TextField key handler
        textField.setOnKeyPressed(this::handleKeyPress);
    }

    private void handleMousePressed(MouseEvent event) {
        clickX = event.getX();
        clickY = event.getY();

        selectedItem = findTextAt(clickX, clickY);

        if (selectedItem != null && event.getClickCount() == 1 && event.getButton() == MouseButton.PRIMARY) {
            // Prepare for drag
            dragging = true;
            dragOffsetX = clickX - selectedItem.getX();
            dragOffsetY = clickY - selectedItem.getY();
            textField.setVisible(false);
        }
    }

    private void handleDrag(MouseEvent event) {
        if (dragging && selectedItem != null) {
            selectedItem.setX(event.getX() - dragOffsetX);
            selectedItem.setY(event.getY() - dragOffsetY);
            redraw();
        }
    }

    private void handleRelease(MouseEvent event) {
        dragging = false;
        selectedItem = null;
    }

    public void handleClick(MouseEvent event) {
        clickX = event.getX();
        clickY = event.getY();

        TextItem clickedItem = findTextAt(clickX, clickY);

        if (event.getClickCount() == 2 && clickedItem != null) {
            // Double click to edit
            editingItem = clickedItem;
            textField.setText(editingItem.getText());
            textField.setLayoutX(editingItem.getX());
            textField.setLayoutY(editingItem.getY() - 20);
            textField.setVisible(true);
            textField.requestFocus();

            if (onTextUpdated != null) {
                onTextUpdated.accept(editingItem);
            }
        } else if (clickedItem == null && event.getClickCount() == 1) {
            // Single click on empty space → new text
            editingItem = null;
            textField.setText("");
            textField.setLayoutX(clickX);
            textField.setLayoutY(clickY - 20);
            textField.setVisible(true);
            textField.requestFocus();
        }

        redraw();
    }

    public void handleKeyPress(KeyEvent e) {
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
                if (onTextUpdated != null) {
                    onTextUpdated.accept(editingItem);
                }
            } else {
                TextItem newItem = new TextItem(newText, clickX, clickY);
                textItems.add(newItem);
                if (onTextAdded != null) {
                    onTextAdded.accept(newItem);
                }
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
        gc.setFill(Color.WHITE);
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
        // More accurate text measurement using a temporary Text node
        javafx.scene.text.Text tempText = new javafx.scene.text.Text(text);
        tempText.setFont(Font.font(16));
        return tempText.getLayoutBounds().getWidth();
    }

    // Public API for external components
    public void addTextItem(TextItem item) {
        textItems.add(item);
        redraw();
    }

    public void clearAllText() {
        textItems.clear();
        redraw();
    }

    public Canvas getCanvas() {
        return canvas;
    }


    public List<TextItem> getTextItems() {
        return new ArrayList<>(textItems); // Return copy to prevent modification
    }

    // Event handlers for external components
    public void setOnTextAdded(Consumer<TextItem> handler) {
        this.onTextAdded = handler;
    }

    public void setOnTextUpdated(Consumer<TextItem> handler) {
        this.onTextUpdated = handler;
    }

    public void setOnTextRemoved(Consumer<TextItem> handler) {
        this.onTextRemoved = handler;
    }
}