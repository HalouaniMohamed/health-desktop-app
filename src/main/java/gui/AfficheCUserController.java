package gui;

import entities.Commentaire;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import services.CommentaireService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;
import tools.Validation;

/**
 * @author asus
 */
public class AfficheCUserController implements Initializable {

    private final CommentaireService service = new CommentaireService();

    @FXML
    private ListView<Commentaire> listViewCommentaire;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();
    }

    private void refresh() {
        listViewCommentaire.getItems().setAll(
                service.afficherCommentaireParId(SessionManager.getCurrentUser().getId()));
    }

    @FXML
    void ModifierCommentaire(ActionEvent event) {
        Commentaire selected = selectedComment();
        if (selected == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getReponse());
        dialog.setHeaderText(null);
        dialog.setContentText("Réponse :");
        Optional<String> answer = dialog.showAndWait();
        if (answer.isEmpty()) {
            return;
        }
        if (Validation.isBlank(answer.get())) {
            Dialogs.error("La réponse ne peut pas être vide.");
            return;
        }
        selected.setReponse(answer.get());
        service.modifier(selected);
        refresh();
    }

    @FXML
    void SupprimerCommentaire(ActionEvent event) {
        Commentaire selected = selectedComment();
        if (selected != null && Dialogs.confirm("Supprimer ce commentaire ?")) {
            service.supprimer(selected);
            refresh();
        }
    }

    @FXML
    private void back(ActionEvent event) {
        Navigation.goTo(listViewCommentaire, "ZiwCommentaire.fxml");
    }

    private Commentaire selectedComment() {
        Commentaire selected = listViewCommentaire.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez un commentaire dans la liste.");
        }
        return selected;
    }
}
