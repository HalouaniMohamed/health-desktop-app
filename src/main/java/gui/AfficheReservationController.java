package gui;

import entities.Reservation;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import services.ReservationService;
import tools.Navigation;

/**
 * @author ASUS
 */
public class AfficheReservationController implements Initializable {

    @FXML
    private TableColumn<Reservation, String> tfID;
    @FXML
    private TableColumn<Reservation, String> tfName;
    @FXML
    private TableColumn<Reservation, String> tfNombre;
    @FXML
    private TableColumn<Reservation, String> tfEmail;
    @FXML
    private TableView<Reservation> ReservationView;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tfID.setCellValueFactory(new PropertyValueFactory<>("id"));
        tfName.setCellValueFactory(new PropertyValueFactory<>("enom"));
        tfNombre.setCellValueFactory(new PropertyValueFactory<>("nombre_de_place_areserver"));
        tfEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        ReservationView.setItems(FXCollections.observableArrayList(new ReservationService().afficher()));
    }

    @FXML
    private void goE(ActionEvent event) {
        Navigation.goTo(ReservationView, "AfficheE.fxml");
    }

    @FXML
    private void Stat(ActionEvent event) {
        Navigation.goTo(ReservationView, "Stat.fxml");
    }
}
