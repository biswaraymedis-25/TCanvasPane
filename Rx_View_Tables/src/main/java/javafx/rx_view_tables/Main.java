package javafx.rx_view_tables;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        Scene scene = new Scene(root);

        primaryStage.setTitle("RxView DB Explorer");
        primaryStage.setScene(scene);

        // ✅ Enable full screen
        primaryStage.setMaximized(true);      // fills entire screen
        primaryStage.setFullScreen(true);     // goes fullscreen (optional)
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}