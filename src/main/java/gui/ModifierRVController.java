package gui;

import entities.RendezVous;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import services.RendezVousService;
import tools.Dialogs;
import tools.Validation;

/**
 * @author Mongi
 */
public class ModifierRVController {

    private RendezVous rv;

    @FXML
    private TextField nomField;
    @FXML
    private TextField prenomField;
    @FXML
    private TextField causeField;
    @FXML
    private TextField descriptionField;
    @FXML
    private DatePicker dateField;
    @FXML
    private Button enregistrerButton;

    void initData(RendezVous rv) {
        this.rv = rv;
        nomField.setText(rv.getNom());
        prenomField.setText(rv.getPrenom());
        causeField.setText(rv.getCause());
        descriptionField.setText(rv.getDescription());
        dateField.setValue(rv.getDate_rv());
    }

    @FXML
    private void handleEnregistrer(ActionEvent event) {
        if (Validation.isBlank(nomField.getText()) || Validation.isBlank(prenomField.getText())
                || Validation.isBlank(causeField.getText()) || Validation.isBlank(descriptionField.getText())
                || dateField.getValue() == null) {
            Dialogs.error("Veuillez remplir tous les champs.");
            return;
        }
        rv.setNom(nomField.getText());
        rv.setPrenom(prenomField.getText());
        rv.setCause(causeField.getText());
        rv.setDescription(descriptionField.getText());
        rv.setDate_rv(dateField.getValue());
        new RendezVousService().modifier(rv);
        ((Stage) enregistrerButton.getScene().getWindow()).close();
    }
}
