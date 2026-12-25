package gui;

import entities.Post;
import entities.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import services.PostService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;
import tools.Validation;

/**
 * @author asus
 */
public class PostController {

    @FXML
    private TextField tfDescription;
    @FXML
    private TextField tfPublication;

    @FXML
    private void AjouterPost(ActionEvent event) {
        if (Validation.isBlank(tfDescription.getText()) || Validation.isBlank(tfPublication.getText())) {
            Dialogs.error("Tous les champs doivent être remplis.");
            return;
        }
        User user = SessionManager.getCurrentUser();
        Post post = new Post(user.getId(), user.getFull_name(), tfDescription.getText(), tfPublication.getText());
        new PostService().ajouter(post);
        Navigation.goTo(tfDescription, "Details.fxml",
                (DetailsController next) -> next.setLabel("Votre post est publié : " + post.getDescription()));
    }

    @FXML
    private void back(ActionEvent event) {
        Navigation.goTo(tfDescription, "ziw.fxml");
    }
}
