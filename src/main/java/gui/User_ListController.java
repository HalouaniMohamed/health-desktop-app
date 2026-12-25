package gui;

import entities.User;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import services.UserService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author rayen
 */
public class User_ListController implements Initializable {

    private final UserService users = new UserService();
    private final ObservableList<User> userList = FXCollections.observableArrayList();

    @FXML
    private ListView<User> User_Listfx;
    @FXML
    private TextField searchField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User_Listfx.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty ? null : describe(user));
            }
        });
        userList.setAll(users.findAll());
        FilteredList<User> filtered = new FilteredList<>(userList);
        searchField.textProperty().addListener((field, before, text) -> {
            String wanted = text.toLowerCase(Locale.ROOT);
            filtered.setPredicate(user -> describe(user).toLowerCase(Locale.ROOT).contains(wanted));
        });
        User_Listfx.setItems(filtered);
    }

    private static String describe(User user) {
        return String.join("   |   ", String.valueOf(user.getId()), user.getFull_name(), user.getEmail(),
                user.getAddress(), user.getRole().toString(), user.getDate_naissance().toString());
    }

    @FXML
    private void deleteUser(ActionEvent event) {
        User user = selectedUser();
        if (user == null) {
            return;
        }
        if (user.getId() == SessionManager.getCurrentUser().getId()) {
            Dialogs.error("Vous ne pouvez pas supprimer votre propre compte.");
            return;
        }
        if (Dialogs.confirm("Supprimer " + user.getFull_name() + " et toutes ses données ?")) {
            users.delete(user);
            userList.remove(user);
        }
    }

    @FXML
    private void updateUser(ActionEvent event) {
        User user = selectedUser();
        if (user != null) {
            Navigation.goTo(User_Listfx, "User_Update.fxml", (User_UpdateController next) -> next.setUser(user));
        }
    }

    @FXML
    private void addUser(ActionEvent event) {
        Navigation.goTo(User_Listfx, "User_Add.fxml");
    }

    @FXML
    private void btnGenPDF(ActionEvent event) throws IOException {
        List<List<String>> rows = users.findAll().stream()
                .map(u -> List.of(String.valueOf(u.getId()), u.getEmail(), u.getAddress(), u.getFull_name()))
                .collect(Collectors.toList());
        PdfDialog.save(User_Listfx, "utilisateurs.pdf", "Liste des utilisateurs", "Mise à jour : " + LocalDate.now(),
                List.of("Id", "Email", "Adresse", "Pseudo"), rows);
    }

    private User selectedUser() {
        User user = User_Listfx.getSelectionModel().getSelectedItem();
        if (user == null) {
            Dialogs.info("Choisissez un utilisateur dans la liste.");
        }
        return user;
    }
}
