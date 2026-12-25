package gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author rayen
 */
public class AdminNavbarController {

    @FXML
    private Button logout;

    @FXML
    private void logout(ActionEvent event) {
        SessionManager.logout();
        Navigation.goTo(logout, "Front_Login.fxml");
    }
}
