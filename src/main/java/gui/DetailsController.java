package gui;

import entities.Post;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import services.PostService;
import tools.Navigation;

/**
 * @author asus
 */
public class DetailsController implements Initializable {

    @FXML
    private Label textlabel;
    @FXML
    private ListView<Post> listViewQuestions;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listViewQuestions.getItems().setAll(new PostService().afficher());
    }

    void setLabel(String text) {
        textlabel.setText(text);
    }

    @FXML
    private void back(ActionEvent event) {
        Navigation.goTo(textlabel, "ziw.fxml");
    }
}
