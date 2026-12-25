package gui;

import entities.Evenements;
import entities.Reservation;
import java.io.IOException;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import services.ReservationService;
import tools.Dialogs;
import tools.ImageStore;
import tools.Mailer;
import tools.SessionManager;

/**
 * @author ASUS
 */
public class Reservation_Component_Controller {

    private Evenements_Client_Controller parent;
    private Evenements event;

    @FXML
    private Label _date;
    @FXML
    private Label _description;
    @FXML
    private Label _emplacement;
    @FXML
    private Label _nom;
    @FXML
    private ImageView _pic;
    @FXML
    private Label _places;
    @FXML
    private Slider _qunatite;
    @FXML
    private Label _chosen;
    @FXML
    private Label _time;
    @FXML
    private Label _type;

    void set(Evenements_Client_Controller parent, Evenements event) {
        this.parent = parent;
        this.event = event;
        _nom.setText(event.getNom_evenement());
        _places.setText(String.valueOf(event.getNbr_de_places()));
        _time.setText(event.getHeure().toString());
        _date.setText(Evenement_Component_Controller.DATE.format(event.getDate_evenement()));
        _description.setText(event.getDescription_evenement());
        _emplacement.setText(event.getLieu_evenement());
        _type.setText(event.getType());
        _pic.setImage(ImageStore.load(event.getImage(), "/images/events.png"));

        _qunatite.setMax(event.getNbr_de_places());
        _qunatite.valueProperty().addListener((slider, before, value) -> showChosenPlaces());
        _qunatite.setValue(1);
        showChosenPlaces();
    }

    private void showChosenPlaces() {
        _chosen.setText(chosenPlaces() + " place(s)");
    }

    private int chosenPlaces() {
        return (int) Math.round(_qunatite.getValue());
    }

    @FXML
    void valider(ActionEvent click) throws IOException {
        Reservation reservation = new ReservationService()
                .reserver(event, SessionManager.getCurrentUser().getEmail(), chosenPlaces());
        Mailer.sendInBackground(reservation.getEmail(), "Confirmation de réservation",
                "Bonjour, votre réservation pour l'événement " + event.getNom_evenement() + " est confirmée, avec "
                + reservation.getNombre_de_place_areserver() + " place(s).", null);
        if (Dialogs.confirm("Réservation validée ! Voulez-vous enregistrer le reçu ?")) {
            PdfDialog.save(_nom, "reservation-" + reservation.getId() + ".pdf", "Reçu d'accès à l'événement",
                    "Réservation n° " + reservation.getId(),
                    List.of("Événement", "Lieu", "Date", "Places"),
                    List.of(List.of(event.getNom_evenement(), event.getLieu_evenement(), _date.getText(),
                            String.valueOf(reservation.getNombre_de_place_areserver()))));
        }
        parent.closeReservation();
    }

    @FXML
    void close(ActionEvent click) {
        parent.closeReservation();
    }
}
