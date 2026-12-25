package tools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Opens the pages of the application. The same eight lines were copied in each
 * button before.
 */
public final class Navigation {

    private Navigation() {
    }

    /**
     * Replaces the page in the window that contains the given node.
     */
    public static void goTo(Node node, String page) {
        goTo(node, page, controller -> {
        });
    }

    /**
     * Same, and gives the controller of the new page to the caller first, for
     * example to tell it which product to show.
     */
    public static <C> void goTo(Node node, String page, Consumer<C> prepare) {
        Stage stage = (Stage) node.getScene().getWindow();
        stage.setScene(new Scene(load(page, prepare)));
    }

    /**
     * Opens the page in a second window.
     */
    public static <C> Stage openWindow(String page, Consumer<C> prepare) {
        Stage stage = new Stage();
        stage.setScene(new Scene(load(page, prepare)));
        return stage;
    }

    public static <C> Parent load(String page, Consumer<C> prepare) {
        URL file = Navigation.class.getResource("/gui/" + page);
        if (file == null) {
            throw new IllegalArgumentException("Page not found: " + page);
        }
        try {
            FXMLLoader loader = new FXMLLoader(file);
            Parent root = loader.load();
            prepare.accept(loader.getController());
            return root;
        } catch (IOException ex) {
            throw new UncheckedIOException("Page not loaded: " + page, ex);
        }
    }
}
