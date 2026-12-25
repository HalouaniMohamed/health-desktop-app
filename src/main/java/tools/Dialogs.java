package tools;

import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;

/**
 * The small windows that talk to the user.
 */
public final class Dialogs {

    private static final Logger LOG = Logger.getLogger(Dialogs.class.getName());

    private Dialogs() {
    }

    public static void error(String text) {
        show(Alert.AlertType.ERROR, "Erreur", text);
    }

    public static void info(String text) {
        show(Alert.AlertType.INFORMATION, "Information", text);
    }

    public static boolean confirm(String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }

    public static void notify(String title, String text) {
        Notifications.create().title(title).text(text)
                .position(Pos.BOTTOM_RIGHT).hideAfter(Duration.seconds(3)).showInformation();
    }

    /**
     * Receives every error that no controller caught. JavaFX wraps the error of a
     * button in other exceptions, so the real one is at the end of the chain.
     */
    public static void showUnexpected(Throwable error) {
        LOG.log(Level.SEVERE, "Unexpected error", error);
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof BusinessException) {
                error(cause.getMessage());
                return;
            }
            if (cause instanceof DataAccessException) {
                error("La base de données ne répond pas ou a refusé l'opération. Rien n'a été enregistré.");
                return;
            }
        }
        error("Une erreur inattendue est survenue. Le détail est dans la console.");
    }

    private static void show(Alert.AlertType type, String title, String text) {
        Alert alert = new Alert(type, text, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
