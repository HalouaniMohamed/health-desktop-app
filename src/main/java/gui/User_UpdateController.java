package gui;

import entities.Role;
import entities.User;
import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import services.UserService;
import tools.Dialogs;
import tools.ImageStore;
import tools.Navigation;

/**
 * @author rayen
 */
public class User_UpdateController implements Initializable {

    private final UserService users = new UserService();
    private User user;
    private File picture;

    @FXML
    private TextField fullnameF;
    @FXML
    private TextField emailF;
    @FXML
    private TextField passwordF;
    @FXML
    private TextField adreeseF;
    @FXML
    private DatePicker dateNaissanceField;
    @FXML
    private ImageView imageView;
    @FXML
    private ComboBox<Role> roleu;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        roleu.getItems().addAll(Role.values());
    }

    void setUser(User user) {
        this.user = user;
        fullnameF.setText(user.getFull_name());
        emailF.setText(user.getEmail());
        adreeseF.setText(user.getAddress());
        dateNaissanceField.setValue(user.getDate_naissance());
        roleu.setValue(user.getRole());
        imageView.setImage(ImageStore.load(user.getImg_user(), "/images/avatar.png"));
    }

    @FXML
    private void EditUser2(ActionEvent event) {
        String email = emailF.getText().trim();
        String newPassword = passwordF.getText();
        String error = UserForm.findError(fullnameF.getText(), email, adreeseF.getText(),
                dateNaissanceField.getValue(), roleu.getValue());
        if (error == null && !newPassword.isEmpty()) {
            error = UserForm.findPasswordError(newPassword);
        }
        if (error == null && users.emailTakenByAnother(email, user.getId())) {
            error = "Cet email est déjà utilisé.";
        }
        if (error != null) {
            Dialogs.error(error);
            return;
        }
        User changed = new User(email, adreeseF.getText(), fullnameF.getText(), roleu.getValue(),
                dateNaissanceField.getValue());
        changed.setId(user.getId());
        changed.setImg_user(picture == null ? user.getImg_user() : ImageStore.save(picture));
        users.update(changed);
        if (!newPassword.isEmpty()) {
            users.changePassword(email, newPassword);
        }
        Navigation.goTo(emailF, "User_List.fxml");
        Dialogs.info("Utilisateur modifié.");
    }

    @FXML
    private void chooseImage(ActionEvent event) {
        File chosen = PictureDialog.choose(emailF);
        if (chosen != null) {
            picture = chosen;
            imageView.setImage(new Image(chosen.toURI().toString()));
        }
    }
}
