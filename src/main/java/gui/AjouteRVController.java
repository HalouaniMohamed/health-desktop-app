package gui;

import entities.Cabinet;
import entities.Medecin;
import entities.RendezVous;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import services.CabinetService;
import services.RendezVousService;
import tools.Dialogs;
import tools.Navigation;
import tools.SmsSender;
import tools.Validation;

/**
 * @author Mongi
 */
public class AjouteRVController implements Initializable {

    private final RendezVousService service = new RendezVousService();

    @FXML
    private TextField tfNom;
    @FXML
    private TextField tfPrenom;
    @FXML
    private TextField tfCause;
    @FXML
    private TextField tfDescription;
    @FXML
    private DatePicker tfDate;
    @FXML
    private ComboBox<Medecin> cbMedecin;
    @FXML
    private ComboBox<Cabinet> cbCabinet;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbMedecin.getItems().setAll(service.getListeMedecins());
        cbCabinet.getItems().setAll(new CabinetService().getAllCabinets());
    }

    @FXML
    private void SaveRV(ActionEvent event) {
        LocalDate date = tfDate.getValue();
        if (Validation.isBlank(tfNom.getText()) || Validation.isBlank(tfPrenom.getText())
                || Validation.isBlank(tfCause.getText()) || Validation.isBlank(tfDescription.getText())
                || date == null || cbMedecin.getValue() == null || cbCabinet.getValue() == null) {
            Dialogs.error("Veuillez remplir tous les champs.");
            return;
        }
        if (date.isBefore(LocalDate.now())) {
            Dialogs.error("La date ne peut pas être dans le passé.");
            return;
        }
        service.ajouter(new RendezVous(tfNom.getText(), tfPrenom.getText(), tfCause.getText(),
                tfDescription.getText(), date, cbMedecin.getValue().getId(), cbCabinet.getValue().getId()));
        SmsSender.sendInBackground("Votre rendez-vous du " + date + " est pris avec succès.");
        Dialogs.info("Votre rendez-vous a été pris avec succès.");
        Navigation.goTo(tfNom, "Home.fxml");
    }

    @FXML
    private void redirectToHome(ActionEvent event) {
        Navigation.goTo(tfNom, "Home.fxml");
    }
}
