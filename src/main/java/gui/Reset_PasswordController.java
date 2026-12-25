package gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import services.PasswordReset;
import services.UserService;
import tools.Dialogs;
import tools.Navigation;

/**
 * @author rayen
 */
public class Reset_PasswordController {

    private PasswordReset reset;

    @FXML
    private PasswordField tfPassword;
    @FXML
    private PasswordField tfConfirmer;

    void setReset(PasswordReset reset) {
        this.reset = reset;
    }

    @FXML
    private void btnReset(ActionEvent event) {
        String error = UserForm.findPasswordError(tfPassword.getText());
        if (error == null && !tfPassword.getText().equals(tfConfirmer.getText())) {
            error = "Les deux mots de passe sont différents.";
        }
        if (error == null && !reset.isVerified()) {
            error = "Le code n'a pas été vérifié.";
        }
        if (error != null) {
            Dialogs.error(error);
            return;
        }
        new UserService().changePassword(reset.getEmail(), tfPassword.getText());
        Dialogs.info("Mot de passe modifié avec succès.");
        Navigation.goTo(tfPassword, "Front_Login.fxml");
    }

    @FXML
    private void btnAnnulerReset(ActionEvent event) {
        Navigation.goTo(tfPassword, "Forget_Password.fxml");
    }
}
