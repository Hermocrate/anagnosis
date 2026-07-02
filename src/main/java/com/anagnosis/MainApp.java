package com.anagnosis;

import com.anagnosis.ui.AnagnosisView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        AnagnosisView view = new AnagnosisView();
        Scene scene = new Scene(view.getRoot(), 1200, 760);
        stage.setTitle("Anagnosis - Liste de lecture personnelle");
        stage.setMinWidth(1050);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
