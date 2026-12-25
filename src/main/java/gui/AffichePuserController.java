package gui;

import entities.Post;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import services.PostService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;
import tools.Validation;

/**
 * @author ASUS
 */
public class AffichePuserController implements Initializable {

    private final PostService service = new PostService();

    @FXML
    private ListView<Post> listViewQuestion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();
    }

    private void refresh() {
        listViewQuestion.getItems().setAll(service.afficherPostParId(SessionManager.getCurrentUser().getId()));
    }

    @FXML
    void SupprimerPost(ActionEvent event) {
        Post selected = selectedPost();
        if (selected != null && Dialogs.confirm("Supprimer ce post et ses commentaires ?")) {
            service.supprimer(selected);
            refresh();
        }
    }

    @FXML
    void ModifierPost(ActionEvent event) {
        Post selected = selectedPost();
        if (selected == null) {
            return;
        }
        TextField description = new TextField(selected.getDescription());
        TextField publication = new TextField(selected.getPublication());
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier un post");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(new VBox(8,
                new Label("Description :"), description, new Label("Publication :"), publication));
        Optional<ButtonType> answer = dialog.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }
        if (Validation.isBlank(description.getText()) || Validation.isBlank(publication.getText())) {
            Dialogs.error("Tous les champs doivent être remplis.");
            return;
        }
        selected.setDescription(description.getText());
        selected.setPublication(publication.getText());
        service.modifier(selected);
        refresh();
    }

    @FXML
    private void back(ActionEvent event) {
        Navigation.goTo(listViewQuestion, "ziw.fxml");
    }

    private Post selectedPost() {
        Post selected = listViewQuestion.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez un post dans la liste.");
        }
        return selected;
    }
}
