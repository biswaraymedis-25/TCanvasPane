package com.raymedis.text_on_canvas.modules;

import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.shape.*;

import java.util.ArrayList;
import java.util.HashMap;

public class TCanvasPane extends Pane {
    private Canvas  canvas;
    private TextField textField;
    private Group group;
    private boolean isEnable;

    ArrayList<TextItem> texts = new ArrayList<>();
    ArrayList<Shape> shapes = new ArrayList<>();
    HashMap<Image, Points> images = new HashMap<>();

    public TCanvasPane() {
        // Initialize components
        this.canvas = new Canvas(this.getWidth(), this.getHeight());
        this.textField = new TextField();
        this.group = new Group(canvas, textField);

        Rectangle clip = new Rectangle(this.getWidth(), this.getHeight());
        group.setClip(clip);

        textField.setVisible(false);
        textField.setPrefWidth(200);

        getChildren().addAll(group);

        this.layoutXProperty().addListener((obs, oldX, newX) -> {
            onLayoutXChanged(newX.doubleValue());
        });

        this.layoutYProperty().addListener((obs, oldY, newY) -> {
            onLayoutYChanged(newY.doubleValue());
        });
    }

    private void onLayoutXChanged(double newX) {
        this.canvas.setLayoutX(newX);
        this.textField.setLayoutX(newX);
    }

    private void onLayoutYChanged(double newY) {
        this.canvas.setLayoutY(newY);
        this.textField.setLayoutY(newY);
    }

    public void setTextEnable(boolean isEnable){
        this.isEnable = isEnable;
    }

    public void redraw(){

    }






    public Canvas getCanvas() {
        return canvas;
    }
    public TextField getTextField() {
        return textField;
    }
}