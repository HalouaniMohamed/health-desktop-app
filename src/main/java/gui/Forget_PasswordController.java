package gui;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javax.mail.MessagingException;
import services.PasswordReset;
import services.UserService;
import tools.Dialogs;
import tools.Mailer;
import tools.Navigation;
import tools.Validation;

/**
 * @author rayen
 */
public class Forget_PasswordController {

    private static final Logger LOG = Logger.getLogger(Forget_PasswordController.class.getName());

    private final UserService users = new UserService();

    @FXML
    private TextField tfMailO;
    @FXML
    private Button BtnCode;

    @FXML
    private void BtnCode(ActionEvent event) {
        String email = tfMailO.getText().trim();
        if (!Validation.isEmail(email)) {
            Dialogs.error("Saisissez une adresse email valide.");
            return;
        }
        if (!Mailer.isConfigured()) {
            Dialogs.error("L'envoi d'emails n'est pas configuré.");
            return;
        }
        PasswordReset reset = new PasswordReset(email);
        BtnCode.setDisable(true);
        CompletableFuture.runAsync(() -> sendCode(reset))
                .whenComplete((nothing, error) -> Platform.runLater(() -> codeSent(reset, error)));
    }

    private void sendCode(PasswordReset reset) {
        // The page says the same thing when the account does not exist. If not,
        // anyone could test which emails have an account.
        if (!users.emailExists(reset.getEmail())) {
            return;
        }
        try {
            Mailer.send(reset.getEmail(), "Code de vérification",
                    "Votre code est : " + reset.getCode() + ". Il est valable 10 minutes.", null);
        } catch (MessagingException | IOException ex) {
            throw new CompletionException(ex);
        }
    }

    private void codeSent(PasswordReset reset, Throwable error) {
        BtnCode.setDisable(false);
        if (error != null) {
            LOG.log(Level.WARNING, "Code not sent", error);
            Dialogs.error("L'email n'a pas pu être envoyé. Réessayez plus tard.");
            return;
        }
        Dialogs.info("Si un compte existe avec cette adresse, un code vient d'être envoyé.");
        Navigation.goTo(tfMailO, "VerifCode.fxml", (VerifCodeController next) -> next.setReset(reset));
    }

    @FXML
    private void btnAnnulerForgot(ActionEvent event) {
        Navigation.goTo(tfMailO, "Front_Login.fxml");
    }
}
