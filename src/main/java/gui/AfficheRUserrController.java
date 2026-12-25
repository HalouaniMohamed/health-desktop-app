package gui;

import entities.Reservation;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import services.ReservationService;
import tools.Dialogs;
import tools.Validation;

/**
 * @author ASUS
 */
public class AfficheRUserrController implements Initializable {

    private final ReservationService service = new ReservationService();
    private String email;

    @FXML
    private ListView<Reservation> listView;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Reservation item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                Label name = new Label(item.getE().toString());
                name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
                HBox line = new HBox(10, name, new Label(item.getNombre_de_place_areserver() + " place(s)"));
                line.setAlignment(Pos.CENTER_LEFT);
                setGraphic(line);
            }
        });
    }

    void setReservation(String email) {
        this.email = email;
        refresh();
    }

    private void refresh() {
        listView.getItems().setAll(service.afficherParEmail(email));
    }

    @FXML
    private void supprimer(ActionEvent event) {
        Reservation selected = selectedReservation();
        if (selected != null && Dialogs.confirm("Voulez-vous vraiment annuler cette réservation ?")) {
            service.annuler(selected);
            refresh();
        }
    }

    @FXML
    private void modifier(ActionEvent event) {
        Reservation selected = selectedReservation();
        if (selected == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(String.valueOf(selected.getNombre_de_place_areserver()));
        dialog.setHeaderText(null);
        dialog.setContentText("Nouveau nombre de places :");
        Optional<String> answer = dialog.showAndWait();
        if (answer.isEmpty()) {
            return;
        }
        Integer places = Validation.parseInt(answer.get(), 1);
        if (places == null) {
            Dialogs.error("Veuillez saisir un nombre entier positif.");
            return;
        }
        service.changePlaces(selected, places);
        refresh();
    }

    private Reservation selectedReservation() {
        Reservation selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez une réservation dans la liste.");
        }
        return selected;
    }
}
