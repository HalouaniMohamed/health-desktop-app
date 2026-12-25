package gui;

import entities.Commentaire;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import services.CommentaireService;
import tools.Navigation;

/**
 * @author asus
 */
public class ZiwCommentaireController implements Initializable {

    @FXML
    private GridPane gridPane;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Commentaire> commentaires = new CommentaireService().afficher();
        for (int i = 0; i < commentaires.size(); i++) {
            gridPane.add(new Label(commentaires.get(i).toString()), i % 2, i / 2);
        }
    }

    @FXML
    private void goQ(ActionEvent event) {
        Navigation.goTo(gridPane, "AfficheCUser.fxml");
    }

    @FXML
    private void addP(ActionEvent event) {
        Navigation.goTo(gridPane, "Commentaire.fxml");
    }
}
