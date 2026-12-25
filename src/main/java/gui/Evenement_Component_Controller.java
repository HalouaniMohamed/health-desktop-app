package gui;

import entities.Evenements;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import tools.ImageStore;

/**
 * @author ASUS
 */
public class Evenement_Component_Controller {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Evenements_Client_Controller parent;
    private Evenements event;

    @FXML
    private Label _date;
    @FXML
    private Label _desc;
    @FXML
    private Label _lieu;
    @FXML
    private Label _nbr;
    @FXML
    private Label _nbr_places;
    @FXML
    private Label _nom;
    @FXML
    private ImageView _pic;
    @FXML
    private Label _time;
    @FXML
    private Label _type;

    void init(Evenements event, int number, Evenements_Client_Controller parent) {
        this.parent = parent;
        this.event = event;
        _nbr.setText(String.valueOf(number));
        _nom.setText(event.getNom_evenement());
        _nbr_places.setText(String.valueOf(event.getNbr_de_places()));
        _time.setText(event.getHeure().toString());
        _date.setText(DATE.format(event.getDate_evenement()));
        _desc.setText(event.getDescription_evenement());
        _lieu.setText(event.getLieu_evenement());
        _type.setText(event.getType());
        _pic.setImage(ImageStore.load(event.getImage(), "/images/events.png"));
    }

    @FXML
    void preview(MouseEvent click) {
        parent.openReservation(event);
    }
}
