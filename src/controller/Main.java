package controller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(Main.class.getResource("/view/LoginView.fxml"));
        Scene scene = new Scene(root, 900, 650);
        Espaco.aplicar(scene);
        primaryStage.setTitle("FreelanceHub");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}