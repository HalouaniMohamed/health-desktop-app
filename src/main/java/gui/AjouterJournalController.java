package gui;

import entities.JournalMood;
import entities.Mood;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import services.JournalService;
import services.MoodService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author LENOVO
 */
public class AjouterJournalController implements Initializable {

    @FXML
    private ComboBox<Mood> cbMood;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbMood.getItems().setAll(new MoodService().afficherMood(SessionManager.getCurrentUser().getId()));
    }

    @FXML
    private void addJournal(ActionEvent event) {
        if (cbMood.getValue() == null) {
            Dialogs.error("Choisissez une humeur. Si la liste est vide, ajoutez d'abord une humeur.");
            return;
        }
        new JournalService().ajouterJournal(
                new JournalMood(SessionManager.getCurrentUser().getId(), cbMood.getValue()));
        Navigation.goTo(cbMood, "AfficherJournal.fxml");
    }
}
