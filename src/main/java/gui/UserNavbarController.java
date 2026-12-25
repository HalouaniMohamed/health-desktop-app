package gui;

import entities.Role;
import entities.User;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import tools.Dialogs;
import tools.ImageStore;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author ALPHA
 */
public class UserNavbarController implements Initializable {

    @FXML
    private Button loginBtn;
    @FXML
    private Button singupBtn;
    @FXML
    private HBox navbar;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        navbar.getChildren().remove(loginBtn);
        singupBtn.setText("Déconnexion");

        ImageView picture = new ImageView(ImageStore.load(user.getImg_user(), "/images/avatar.png"));
        picture.setFitWidth(40);
        picture.setFitHeight(40);
        HBox avatar = new HBox(8, picture, new Label(user.getFull_name()));
        avatar.setAlignment(Pos.CENTER);
        avatar.setOnMouseClicked(event -> Navigation.goTo(navbar, "Front_Profile.fxml"));
        navbar.getChildren().add(avatar);
    }

    @FXML
    private void redirectToHome(ActionEvent event) {
        Navigation.goTo(navbar, "Home.fxml");
    }

    @FXML
    private void redirectToProducts(ActionEvent event) {
        Navigation.goTo(navbar, "UserProductsList.fxml");
    }

    @FXML
    private void redirectToEvents(ActionEvent event) {
        Navigation.goTo(navbar, "Evenements_Client.fxml");
    }

    @FXML
    private void redirectToForum(ActionEvent event) {
        openPrivatePage(SessionManager.hasRole(Role.MEDECIN) ? "ZiwCommentaire.fxml" : "ziw.fxml");
    }

    @FXML
    private void redirectToRv(ActionEvent event) {
        openPrivatePage(SessionManager.hasRole(Role.PATIENT) ? "ajouteRV.fxml" : "afficheRV.fxml");
    }

    @FXML
    private void redirectToMood(ActionEvent event) {
        openPrivatePage("AjouterMood.fxml");
    }

    @FXML
    private void redirectToJournal(ActionEvent event) {
        openPrivatePage("AjouterJournal.fxml");
    }

    @FXML
    private void redirectToCart(ActionEvent event) {
        openPrivatePage("UserCart.fxml");
    }

    @FXML
    private void redirectToLogin(ActionEvent event) {
        Navigation.goTo(navbar, "Front_Login.fxml");
    }

    @FXML
    private void redirectToNews(ActionEvent event) {
        Dialogs.info("La page des actualités n'existe pas encore.");
    }

    @FXML
    private void redirectToSignup(ActionEvent event) {
        if (SessionManager.isLoggedIn()) {
            SessionManager.logout();
            Navigation.goTo(navbar, "Home.fxml");
        } else {
            Navigation.goTo(navbar, "Front_Registration.fxml");
        }
    }

    private void openPrivatePage(String page) {
        if (SessionManager.isLoggedIn()) {
            Navigation.goTo(navbar, page);
        } else {
            Dialogs.info("Connectez-vous pour ouvrir cette page.");
        }
    }
}
