package gui;

import entities.Post;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import services.PostService;
import tools.Dialogs;

/**
 * @author asus
 */
public class AdminPostController implements Initializable {

    private final PostService service = new PostService();

    @FXML
    private ListView<Post> listViewQuestion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();
    }

    private void refresh() {
        listViewQuestion.getItems().setAll(service.afficher());
    }

    @FXML
    void SupprimerPost(ActionEvent event) {
        Post selected = listViewQuestion.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez une ligne dans la liste.");
        } else if (Dialogs.confirm("Supprimer ce post et ses commentaires ?")) {
            service.supprimer(selected);
            refresh();
        }
    }
}
