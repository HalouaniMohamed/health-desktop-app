package gui;

import entities.Mood;
import entities.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import services.MoodService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;
import tools.Validation;

/**
 * @author LENOVO
 */
public class AjouterMoodController {

    @FXML
    private TextField tfmood;
    @FXML
    private TextField tfdesc;

    @FXML
    private void savemood(ActionEvent event) {
        if (Validation.isBlank(tfmood.getText())) {
            Dialogs.error("Écrivez votre humeur.");
            return;
        }
        if (tfdesc.getText().trim().length() < 5) {
            Dialogs.error("La description doit contenir au moins 5 caractères.");
            return;
        }
        User user = SessionManager.getCurrentUser();
        new MoodService().ajouterMood(new Mood(user.getId(), tfmood.getText().trim(), tfdesc.getText().trim()));
        Navigation.goTo(tfmood, "AfficherMood.fxml");
    }
}
