package gui;

import entities.Role;
import entities.User;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import services.UserService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author rayen
 */
public class Front_LoginController {

    private final UserService users = new UserService();

    @FXML
    private TextField emaillogin;
    @FXML
    private TextField passwordlogin;

    @FXML
    private void connexionF(ActionEvent event) {
        Optional<User> user = users.authenticate(emaillogin.getText().trim(), passwordlogin.getText());
        if (user.isEmpty()) {
            Dialogs.error("Email ou mot de passe incorrect.");
            return;
        }
        SessionManager.setCurrentUser(user.get());
        Navigation.goTo(emaillogin, SessionManager.hasRole(Role.ADMIN) ? "User_List.fxml" : "Home.fxml");
    }

    @FXML
    private void newacc(ActionEvent event) {
        Navigation.goTo(emaillogin, "Front_Registration.fxml");
    }

    @FXML
    private void Forget_Password(ActionEvent event) {
        Navigation.goTo(emaillogin, "Forget_Password.fxml");
    }
}
