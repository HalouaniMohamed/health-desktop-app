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
public class User_AddController implements Initializable {

    private final UserService users = new UserService();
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

    @FXML
    private void AddUser2(ActionEvent event) {
        String email = emailF.getText().trim();
        String error = UserForm.findError(fullnameF.getText(), email, adreeseF.getText(),
                dateNaissanceField.getValue(), roleu.getValue());
        if (error == null) {
            error = UserForm.findPasswordError(passwordF.getText());
        }
        if (error == null && users.emailExists(email)) {
            error = "Cet email est déjà utilisé.";
        }
        if (error != null) {
            Dialogs.error(error);
            return;
        }
        User user = new User(email, adreeseF.getText(), fullnameF.getText(), roleu.getValue(),
                dateNaissanceField.getValue());
        if (picture != null) {
            user.setImg_user(ImageStore.save(picture));
        }
        users.add(user, passwordF.getText());
        Navigation.goTo(emailF, "User_List.fxml");
        Dialogs.info("Utilisateur ajouté.");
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
