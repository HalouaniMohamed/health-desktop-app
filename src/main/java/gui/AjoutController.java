package gui;

import entities.Commentaire;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import services.CommentaireService;
import tools.Navigation;

/**
 * @author asus
 */
public class AjoutController implements Initializable {

    @FXML
    private Label textlabel;
    @FXML
    private ListView<Commentaire> listViewCommentaires;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listViewCommentaires.getItems().setAll(new CommentaireService().afficher());
    }

    void setLabel(String text) {
        textlabel.setText(text);
    }

    @FXML
    private void back(ActionEvent event) {
        Navigation.goTo(textlabel, "ZiwCommentaire.fxml");
    }
}
