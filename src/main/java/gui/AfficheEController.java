package gui;

import entities.Evenements;
import entities.Reservation;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import services.EvenementsService;
import services.ReservationService;
import tools.Dialogs;
import tools.Mailer;
import tools.Navigation;
import tools.Validation;

/**
 * @author ASUS
 */
public class AfficheEController implements Initializable {

    private final EvenementsService service = new EvenementsService();

    @FXML
    private TableView<Evenements> categoriesView;
    @FXML
    private TableColumn<Evenements, String> tfNom;
    @FXML
    private TableColumn<Evenements, String> tfLieu;
    @FXML
    private TableColumn<Evenements, String> tfDate;
    @FXML
    private TableColumn<Evenements, String> tfDescription;
    @FXML
    private TableColumn<Evenements, String> tfNbr;
    @FXML
    private TableColumn<Evenements, String> tfType;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tfNom.setCellValueFactory(new PropertyValueFactory<>("nom_evenement"));
        tfLieu.setCellValueFactory(new PropertyValueFactory<>("lieu_evenement"));
        tfDate.setCellValueFactory(new PropertyValueFactory<>("date_evenement"));
        tfDescription.setCellValueFactory(new PropertyValueFactory<>("description_evenement"));
        tfNbr.setCellValueFactory(new PropertyValueFactory<>("nbr_de_places"));
        tfType.setCellValueFactory(new PropertyValueFactory<>("type"));
        refresh();
    }

    private void refresh() {
        categoriesView.setItems(FXCollections.observableArrayList(service.afficher()));
    }

    @FXML
    private void Modifier(ActionEvent event) {
        Evenements selected = selectedEvent();
        if (selected == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getNom_evenement());
        dialog.setHeaderText(null);
        dialog.setContentText("Nom de l'événement :");
        Optional<String> name = dialog.showAndWait();
        if (name.isEmpty()) {
            return;
        }
        if (Validation.isBlank(name.get())) {
            Dialogs.error("Le nom ne peut pas être vide.");
            return;
        }
        selected.setNom_evenement(name.get());
        service.modifier(selected);
        refresh();
    }

    @FXML
    private void Supprimer(ActionEvent event) {
        Evenements selected = selectedEvent();
        if (selected == null || !Dialogs.confirm("Annuler l'événement " + selected.getNom_evenement()
                + " et prévenir les participants ?")) {
            return;
        }
        // Read the emails before the reservations disappear with the event, and
        // write to people only when the event is really deleted.
        List<Reservation> reservations = new ReservationService().afficherParEvenement(selected.getId());
        service.supprimer(selected.getId());
        reservations.stream().map(Reservation::getEmail).distinct().forEach(email
                -> Mailer.sendInBackground(email, "Annulation d'un événement",
                        "Bonjour, nous sommes désolés : l'événement " + selected.getNom_evenement()
                        + " a été annulé. Merci pour votre compréhension.", null));
        refresh();
    }

    @FXML
    private void AjouterE(ActionEvent event) {
        Navigation.goTo(categoriesView, "AddE.fxml");
    }

    @FXML
    private void goR(ActionEvent event) {
        Navigation.goTo(categoriesView, "AfficheReservation.fxml");
    }

    private Evenements selectedEvent() {
        Evenements selected = categoriesView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez un événement dans la liste.");
        }
        return selected;
    }
}
