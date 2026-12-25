package gui;

import entities.Evenements;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import services.EvenementsService;
import tools.Dialogs;
import tools.ImageStore;
import tools.Navigation;
import tools.Validation;

/**
 * @author ASUS
 */
public class AddEController {

    private File picture;

    @FXML
    private TextField tfName;
    @FXML
    private TextArea tfDescription;
    @FXML
    private TextField tfLocation;
    @FXML
    private TextField tfCapacity;
    @FXML
    private TextField tfType;
    @FXML
    private DatePicker tfDate;
    @FXML
    private TextField tfHour;
    @FXML
    private TextField urlTF;

    @FXML
    private void addEvent(ActionEvent event) {
        String error = findError();
        if (error != null) {
            Dialogs.error(error);
            return;
        }
        new EvenementsService().ajouter(new Evenements(Integer.parseInt(tfCapacity.getText().trim()), tfName.getText(),
                tfLocation.getText(), tfDescription.getText(), tfType.getText(), ImageStore.save(picture),
                tfDate.getValue(), LocalTime.parse(tfHour.getText().trim())));
        Navigation.goTo(tfName, "AfficheE.fxml");
        Dialogs.info("Événement ajouté avec succès.");
    }

    private String findError() {
        if (Validation.isBlank(tfName.getText()) || Validation.isBlank(tfLocation.getText())
                || Validation.isBlank(tfType.getText()) || tfDate.getValue() == null || picture == null) {
            return "Un ou plusieurs champs sont vides.";
        }
        if (Validation.parseInt(tfCapacity.getText(), 1) == null) {
            return "Le nombre de places doit être un entier positif.";
        }
        if (tfDescription.getText().trim().length() < 5) {
            return "La description doit contenir au moins 5 caractères.";
        }
        if (tfDate.getValue().isBefore(LocalDate.now())) {
            return "La date ne peut pas être dans le passé.";
        }
        if (!tfHour.getText().trim().matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
            return "L'heure doit être au format HH:MM.";
        }
        return null;
    }

    @FXML
    private void importer(ActionEvent event) {
        File chosen = PictureDialog.choose(tfName);
        if (chosen != null) {
            picture = chosen;
            urlTF.setText(chosen.getName());
        }
    }

    @FXML
    private void returnE(ActionEvent event) {
        Navigation.goTo(tfName, "AfficheE.fxml");
    }
}
