package gui;

import entities.User;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import services.UserService;
import tools.Dialogs;
import tools.ImageStore;
import tools.SessionManager;

/**
 * @author rayen
 */
public class Front_ProfileController implements Initializable {

    private final UserService users = new UserService();

    @FXML
    private TextField full_namet;
    @FXML
    private DatePicker date_naisst;
    @FXML
    private TextField emailt;
    @FXML
    private TextField addresst;
    @FXML
    private ImageView ProfileImage;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getCurrentUser();
        full_namet.setText(user.getFull_name());
        emailt.setText(user.getEmail());
        addresst.setText(user.getAddress());
        date_naisst.setValue(user.getDate_naissance());
        ProfileImage.setImage(ImageStore.load(user.getImg_user(), "/images/avatar.png"));
    }

    @FXML
    private void EditUser(ActionEvent event) {
        User current = SessionManager.getCurrentUser();
        String email = emailt.getText().trim();
        String error = UserForm.findError(full_namet.getText(), email, addresst.getText(),
                date_naisst.getValue(), current.getRole());
        if (error == null && users.emailTakenByAnother(email, current.getId())) {
            error = "Cet email est déjà utilisé.";
        }
        if (error != null) {
            Dialogs.error(error);
            return;
        }
        User changed = new User(email, addresst.getText(), full_namet.getText(), current.getRole(),
                date_naisst.getValue());
        changed.setId(current.getId());
        changed.setImg_user(current.getImg_user());
        users.update(changed);
        SessionManager.setCurrentUser(changed);
        Dialogs.info("Profil modifié avec succès.");
    }
}
