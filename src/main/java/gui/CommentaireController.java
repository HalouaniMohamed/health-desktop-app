package gui;

import entities.Commentaire;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import services.CommentaireService;
import services.PostService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;
import tools.Validation;

/**
 * @author asus
 */
public class CommentaireController {

    @FXML
    private TextField tfcommentaires_id;
    @FXML
    private TextField tfreponse;

    @FXML
    private void ajouterCommentaire(ActionEvent event) {
        Integer postId = Validation.parseInt(tfcommentaires_id.getText(), 1);
        if (postId == null || !new PostService().exists(postId)) {
            Dialogs.error("Aucun post n'a ce numéro.");
            return;
        }
        if (Validation.isBlank(tfreponse.getText())) {
            Dialogs.error("La réponse ne peut pas être vide.");
            return;
        }
        Commentaire commentaire = new Commentaire(SessionManager.getCurrentUser().getId(), postId, tfreponse.getText());
        new CommentaireService().ajouter(commentaire);
        Navigation.goTo(tfreponse, "Ajout.fxml",
                (AjoutController next) -> next.setLabel("Votre commentaire est publié."));
    }

    @FXML
    private void back(ActionEvent event) {
        Navigation.goTo(tfreponse, "ZiwCommentaire.fxml");
    }
}
