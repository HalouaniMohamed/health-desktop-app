package gui;

import entities.JournalMood;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import services.JournalService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author LENOVO
 */
public class AfficherJournalController implements Initializable {

    private final JournalService service = new JournalService();

    @FXML
    private ListView<JournalMood> journalview;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();
    }

    private void refresh() {
        journalview.getItems().setAll(service.afficherJournal(SessionManager.getCurrentUser().getId()));
    }

    @FXML
    private void supprimerjournal(ActionEvent event) {
        JournalMood selected = journalview.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez une ligne dans la liste.");
        } else if (Dialogs.confirm("Supprimer cette ligne du journal ?")) {
            service.supprimerJournal(selected);
            refresh();
        }
    }

    @FXML
    private void goQ(ActionEvent event) {
        Navigation.goTo(journalview, "AjouterJournal.fxml");
    }
}
