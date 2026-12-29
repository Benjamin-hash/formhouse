package com.formhouse;

import com.formhouse.db.Database;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Database.initialize();

        Parent root = FXMLLoader.load(App.class.getResource("/fxml/login.fxml"));
        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(App.class.getResource("/css/app.css").toExternalForm());

        stage.setTitle("Formhouse");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
