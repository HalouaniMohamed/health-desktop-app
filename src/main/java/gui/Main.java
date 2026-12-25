package gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import tools.Database;
import tools.Dialogs;
import tools.Navigation;

/**
 * @author ALPHA
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Without this, an error in a button only goes to the console.
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> Dialogs.showUnexpected(error));

        stage.setTitle("Echkili");
        stage.setScene(new Scene(Navigation.load("Home.fxml", controller -> {
        })));
        stage.show();
    }

    @Override
    public void stop() {
        Database.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
