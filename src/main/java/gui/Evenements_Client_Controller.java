package gui;

import entities.Evenements;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import services.EvenementsService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author ASUS
 */
public class Evenements_Client_Controller implements Initializable {

    private final EvenementsService service = new EvenementsService();
    private final VBox popup = new VBox();
    private List<Evenements> events;

    @FXML
    private AnchorPane BODY;
    @FXML
    private VBox events_container;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        popup.setStyle("-fx-background-color: white; -fx-alignment: center;");
        AnchorPane.setTopAnchor(popup, 0.0);
        AnchorPane.setLeftAnchor(popup, 0.0);
        AnchorPane.setRightAnchor(popup, 0.0);
        AnchorPane.setBottomAnchor(popup, 0.0);
        reload();
    }

    private void reload() {
        events = service.afficher();
        show("");
    }

    @FXML
    void search(KeyEvent event) {
        show(((TextField) event.getSource()).getText());
    }

    private void show(String search) {
        String wanted = search.toLowerCase(Locale.ROOT);
        events_container.getChildren().clear();
        for (Evenements event : events) {
            String text = String.join(" ", event.getNom_evenement(), event.getDescription_evenement(),
                    event.getLieu_evenement(), event.getType());
            if (text.toLowerCase(Locale.ROOT).contains(wanted)) {
                int number = events_container.getChildren().size() + 1;
                events_container.getChildren().add(Navigation.load("Evenement_Component.fxml",
                        (Evenement_Component_Controller c) -> c.init(event, number, this)));
            }
        }
    }

    void openReservation(Evenements event) {
        if (!SessionManager.isLoggedIn()) {
            Dialogs.info("Connectez-vous pour réserver.");
            return;
        }
        Parent page = Navigation.load("Reservation_Component.fxml",
                (Reservation_Component_Controller c) -> c.set(this, event));
        popup.getChildren().setAll(page);
        if (!BODY.getChildren().contains(popup)) {
            BODY.getChildren().add(popup);
        }
    }

    void closeReservation() {
        BODY.getChildren().remove(popup);
        reload();
    }

    @FXML
    private void goToR(ActionEvent event) {
        if (!SessionManager.isLoggedIn()) {
            Dialogs.info("Connectez-vous pour voir vos réservations.");
            return;
        }
        Navigation.openWindow("AfficheRUserr.fxml", (AfficheRUserrController c)
                -> c.setReservation(SessionManager.getCurrentUser().getEmail())).showAndWait();
        reload();
    }
}
