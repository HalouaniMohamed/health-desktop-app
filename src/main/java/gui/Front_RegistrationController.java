package gui;

import entities.Role;
import entities.User;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import services.UserService;
import tools.Dialogs;
import tools.Navigation;

/**
 * @author rayen
 */
public class Front_RegistrationController implements Initializable {

    private final UserService users = new UserService();

    @FXML
    private TextField full_nameF;
    @FXML
    private TextField emailF;
    @FXML
    private TextField passwordFF;
    @FXML
    private TextField addressF;
    @FXML
    private DatePicker dateNaissanceField;
    @FXML
    private ComboBox<Role> roles;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        roles.getItems().addAll(Role.PATIENT, Role.MEDECIN);
    }

    @FXML
    private void Register(ActionEvent event) {
        String email = emailF.getText().trim();
        String error = UserForm.findError(full_nameF.getText(), email, addressF.getText(),
                dateNaissanceField.getValue(), roles.getValue());
        if (error == null) {
            error = UserForm.findPasswordError(passwordFF.getText());
        }
        if (error == null && users.emailExists(email)) {
            error = "Cet email est déjà utilisé.";
        }
        if (error != null) {
            Dialogs.error(error);
            return;
        }
        users.add(new User(email, addressF.getText(), full_nameF.getText(), roles.getValue(),
                dateNaissanceField.getValue()), passwordFF.getText());
        Navigation.goTo(emailF, "Front_Login.fxml");
    }

    @FXML
    private void RedirectToLogin(ActionEvent event) {
        Navigation.goTo(emailF, "Front_Login.fxml");
    }
}
