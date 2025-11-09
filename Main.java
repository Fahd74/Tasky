package todoapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import todoapp.controller.TodoController;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Load the FXML file
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("fxml/todo.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);

        // Add CSS styling
        scene.getStylesheets().add(getClass().getResource("style/style.css").toExternalForm());

        // Get the controller and set the primary stage
        TodoController controller = fxmlLoader.getController();
        controller.setPrimaryStage(stage);

        // Set window properties
        stage.setTitle("FocusFlow - Task Management");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();
    }

   public static void main(String[] args) {
       launch();
   }
}
