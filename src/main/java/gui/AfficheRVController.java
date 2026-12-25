package gui;

import entities.RendezVous;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Comparator;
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
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import services.RendezVousService;
import tools.Dialogs;
import tools.Navigation;

/**
 * @author Mongi
 */
public class AfficheRVController implements Initializable {

    private final RendezVousService service = new RendezVousService();
    private final ObservableList<RendezVous> all = FXCollections.observableArrayList();
    private final FilteredList<RendezVous> shown = new FilteredList<>(all);

    @FXML
    private TableView<RendezVous> tableRendezVous;
    @FXML
    private TableColumn<RendezVous, String> columnNom;
    @FXML
    private TableColumn<RendezVous, String> columnPrenom;
    @FXML
    private TableColumn<RendezVous, String> columnCause;
    @FXML
    private TableColumn<RendezVous, String> columnDescription;
    @FXML
    private TableColumn<RendezVous, LocalDate> columnDate;
    @FXML
    private TableColumn<RendezVous, Void> columnAction;
    @FXML
    private TextField searchField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        columnNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        columnPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        columnCause.setCellValueFactory(new PropertyValueFactory<>("cause"));
        columnDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        columnDate.setCellValueFactory(new PropertyValueFactory<>("date_rv"));
        columnAction.setCellFactory(column -> new ActionCell());
        tableRendezVous.setItems(shown);
        all.setAll(service.getListeRendezVous());
    }

    @FXML
    private void handleSearch() {
        String wanted = searchField.getText().toLowerCase(Locale.ROOT);
        shown.setPredicate(rv -> rv.getNom().toLowerCase(Locale.ROOT).contains(wanted));
    }

    @FXML
    private void handletri() {
        FXCollections.sort(all, Comparator.comparing(RendezVous::getNom, String.CASE_INSENSITIVE_ORDER));
    }

    @FXML
    private void handleAjouter(ActionEvent event) {
        Navigation.goTo(tableRendezVous, "ajouteRV.fxml");
    }

    @FXML
    private void stat(ActionEvent event) {
        Navigation.openWindow("Statistique.fxml", controller -> {
        }).show();
    }

    @FXML
    private void btnGenPDF(ActionEvent event) throws IOException {
        List<List<String>> rows = all.stream()
                .map(rv -> List.of(rv.getNom(), rv.getPrenom(), rv.getCause(), rv.getDate_rv().toString()))
                .collect(Collectors.toList());
        PdfDialog.save(tableRendezVous, "rendez-vous.pdf", "Liste des rendez-vous", "Mise à jour : " + LocalDate.now(),
                List.of("Nom", "Prénom", "Cause", "Date"), rows);
    }

    @FXML
    private void redirectToHome(ActionEvent event) {
        Navigation.goTo(tableRendezVous, "Home.fxml");
    }

    private void edit(RendezVous rv) {
        Navigation.openWindow("modifierRV.fxml", (ModifierRVController next) -> next.initData(rv)).showAndWait();
        all.setAll(service.getListeRendezVous());
    }

    private void delete(RendezVous rv) {
        if (Dialogs.confirm("Supprimer le rendez-vous de " + rv.getNom() + " ?")) {
            service.supprimer(rv.getId());
            all.remove(rv);
        }
    }

    private class ActionCell extends TableCell<RendezVous, Void> {

        private final HBox buttons;

        ActionCell() {
            Button edit = new Button("Modifier");
            edit.setOnAction(event -> edit(getTableRow().getItem()));
            Button delete = new Button("Supprimer");
            delete.setOnAction(event -> delete(getTableRow().getItem()));
            buttons = new HBox(5, edit, delete);
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : buttons);
        }
    }
}
