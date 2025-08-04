package javafx.testproject_1.utils;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;


public class ImageViewController {
    private final ImageView imageView;

    private boolean isPanningEnabled = false;
    private double mouseAnchorX;
    private double mouseAnchorY;
    private double initialTranslateX;
    private double initialTranslateY;
    private boolean zoomModeActive = false;


    public ImageViewController(ImageView imageView) {
        this.imageView = imageView;
    }



    public void toggleZoomMode(Button zoomBtn, Button panBtn, VBox container) {
        if (isPanningEnabled) {
            isPanningEnabled = false;
            disablePanning();
            panBtn.setStyle("-fx-background-color: #718096; -fx-border-radius: 20px; -fx-background-radius: 20px;");
        }

        zoomModeActive = !zoomModeActive;
        System.out.println("Zoom Mode: " + (zoomModeActive ? "Activated" : "Deactivated"));

        container.setCursor(zoomModeActive ? Cursor.CROSSHAIR : Cursor.DEFAULT);
        zoomBtn.setStyle(zoomModeActive
                ? "-fx-background-color: #90ee90; -fx-border-radius: 20px; -fx-background-radius: 20px;"
                : "-fx-background-color: #718096; -fx-border-radius: 20px; -fx-background-radius: 20px;");


        zoomBtn.setFocusTraversable(false);
        panBtn.setFocusTraversable(false);


        if (zoomModeActive) {
            final ObjectProperty<Point2D> lastMousePos = new SimpleObjectProperty<>();

            container.setOnMousePressed(e -> {
                if (e.getButton() == MouseButton.PRIMARY) {
                    lastMousePos.set(new Point2D(e.getSceneX(), e.getSceneY())); // scene coords
                }
            });

            container.setOnMouseDragged(e -> {
                if (e.getButton() == MouseButton.PRIMARY && lastMousePos.get() != null) {
                    Point2D currentPos = new Point2D(e.getSceneX(), e.getSceneY());
                    double deltaX = currentPos.getX() - lastMousePos.get().getX();

                    if (Math.abs(deltaX) > 2) {
                        double zoomFactor = (deltaX > 0) ? 1.1 : 0.9;

                        // Point under cursor BEFORE zoom (in imageView local coords)
                        Point2D pivotInScene = new Point2D(e.getSceneX(), e.getSceneY());
                        Point2D pivotInImage = imageView.sceneToLocal(pivotInScene);

                        // Apply scale at pivot point
                        Scale scale = new Scale(zoomFactor, zoomFactor, pivotInImage.getX(), pivotInImage.getY());
                        imageView.getTransforms().add(scale);

                        // Calculate new position of that pivot point AFTER zoom
                        Point2D newPivotScene = imageView.localToScene(pivotInImage);

                        // Move image to keep pivot under cursor
                        double dx = pivotInScene.getX() - newPivotScene.getX();
                        double dy = pivotInScene.getY() - newPivotScene.getY();
                        imageView.setTranslateX(imageView.getTranslateX() + dx);
                        imageView.setTranslateY(imageView.getTranslateY() + dy);

// ✅ Smooth shift toward center (based on original click point)
                        double containerCenterX = container.getWidth() / 2;
                        double containerCenterY = container.getHeight() / 2;

// Original pivot point (mouse clicked position, constant)
                        double shiftX = (containerCenterX - pivotInScene.getX()) * 0.1;
                        double shiftY = (containerCenterY - pivotInScene.getY()) * 0.1;

                        imageView.setTranslateX(imageView.getTranslateX() + shiftX);
                        imageView.setTranslateY(imageView.getTranslateY() + shiftY);


                        lastMousePos.set(currentPos);
                    }
                }
            });

            container.setOnMouseReleased(e -> lastMousePos.set(null));

        } else {
            container.setOnMousePressed(null);
            container.setOnMouseDragged(null);
            container.setOnMouseReleased(null);
//
//            imageView.getTransforms().removeIf(t -> t instanceof Scale);
//            imageView.setTranslateX(0);
//            imageView.setTranslateY(0);
        }
    }


    public void resetImage() {
        // Reset scale (zoom & flips)
        imageView.setScaleX(1.0);
        imageView.setScaleY(1.0);

        // Reset rotation
        imageView.setRotate(0);

        // Reset pan position
        imageView.setTranslateX(0);
        imageView.setTranslateY(0);

        // Remove any zoom-related transforms
        imageView.getTransforms().clear();

        // Optional: reset cursor to default
        imageView.setCursor(Cursor.DEFAULT);

        System.out.println("Image reset to original state.");
    }

    public void togglePanning(Button panButton, Button zoomBtn, VBox container) {
        if (zoomModeActive) {
            zoomModeActive = false;
            imageView.setOnScroll(null); // Disable zoom
            imageView.setCursor(Cursor.DEFAULT);
            zoomBtn.setStyle("-fx-background-color: #718096; -fx-border-radius: 20px; -fx-background-radius: 20px;"); // Reset Zoom button color
        }

        isPanningEnabled = !isPanningEnabled;

        panButton.setStyle(isPanningEnabled
                ? "-fx-background-color: #90ee90; -fx-border-radius: 20px; -fx-background-radius: 20px;"
                : "-fx-background-color: #718096; -fx-border-radius: 20px; -fx-background-radius: 20px;");


        if (isPanningEnabled) {
            enablePanning(container);
        } else {
            disablePanning();
        }
    }

    public void disablePanning() {
        imageView.setOnMousePressed(null);
        imageView.setOnMouseDragged(null);
    }


    public void enablePanning(VBox container) {
        container.setOnMousePressed(event -> {
            mouseAnchorX = event.getSceneX();
            mouseAnchorY = event.getSceneY();
            initialTranslateX = imageView.getTranslateX();
            initialTranslateY = imageView.getTranslateY();
        });

        container.setOnMouseDragged(event -> {
            double deltaX = event.getSceneX() - mouseAnchorX;
            double deltaY = event.getSceneY() - mouseAnchorY;
            imageView.setTranslateX(initialTranslateX + deltaX);
            imageView.setTranslateY(initialTranslateY + deltaY);
        });
    }

    public void flipHorizontal() {
        imageView.setScaleX(imageView.getScaleX() * -1);
    }


    public void flipVertical() {
        imageView.setScaleY(imageView.getScaleY() * -1);
    }

    public void rotateClockwise(){
        imageView.setRotate(imageView.getRotate()+90);
    }

    public void roateAntiClockwise(){
        imageView.setRotate(imageView.getRotate()-90);
    }

    public void fitToContainer() {
        if (imageView.getImage() == null) return;

        // Step 1: Remove zoom-related transforms (but not flip/rotate)
        imageView.getTransforms().removeIf(t -> t instanceof Scale);

        // Step 2: Reset panning
        imageView.setTranslateX(0);
        imageView.setTranslateY(0);

        // Step 3: Ensure fit size is 1080 x 1080 (optional if already in FXML)
        imageView.setFitWidth(1080);
        imageView.setFitHeight(1080);
        imageView.setPreserveRatio(true);  // Very important

        System.out.println("Image fitted to ImageView size 1080x1080");
    }


}
