package com.example.labreagent;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Загрузка FXML из resources (без папки fxml)
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/com/example/labreagent/view/main.fxml")
        );
        Parent root = loader.load();

        primaryStage.setTitle("Учет реактивов в лабораторных исследованиях");
        primaryStage.setScene(new Scene(root, 1200, 800));
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}