package gui;

import entities.Commentaire;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import services.CommentaireService;
import tools.Dialogs;

/**
 * @author asus
 */
public class AdminCommentaireController implements Initializable {

    private final CommentaireService service = new CommentaireService();

    @FXML
    private ListView<Commentaire> listViewCommentaire;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();
    }

    private void refresh() {
        listViewCommentaire.getItems().setAll(service.afficher());
    }

    @FXML
    void SupprimerCommentaire(ActionEvent event) {
        Commentaire selected = listViewCommentaire.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez une ligne dans la liste.");
        } else if (Dialogs.confirm("Supprimer ce commentaire ?")) {
            service.supprimer(selected);
            refresh();
        }
    }
}
