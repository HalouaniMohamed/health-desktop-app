package gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import services.PasswordReset;
import tools.Dialogs;
import tools.Navigation;

/**
 * @author rayen
 */
public class VerifCodeController {

    private PasswordReset reset;

    @FXML
    private TextField tfCode;

    void setReset(PasswordReset reset) {
        this.reset = reset;
    }

    @FXML
    private void BtnConfirmerCode(ActionEvent event) {
        if (reset.verify(tfCode.getText())) {
            Navigation.goTo(tfCode, "Reset_Password.fxml", (Reset_PasswordController next) -> next.setReset(reset));
        } else {
            Dialogs.error("Le code est faux ou n'est plus valable.");
        }
    }

    @FXML
    private void btnAnnulerCode(ActionEvent event) {
        Navigation.goTo(tfCode, "Forget_Password.fxml");
    }
}
