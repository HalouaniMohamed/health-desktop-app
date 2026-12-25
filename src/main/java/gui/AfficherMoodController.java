package gui;

import entities.Mood;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import services.MoodService;
import tools.Dialogs;
import tools.Navigation;
import tools.SessionManager;
import tools.Validation;

/**
 * @author LENOVO
 */
public class AfficherMoodController implements Initializable {

    private final MoodService service = new MoodService();
    private final ObservableList<Mood> moods = FXCollections.observableArrayList();

    @FXML
    private ListView<Mood> Moodview;
    @FXML
    private TextField searchField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        FilteredList<Mood> filtered = new FilteredList<>(moods);
        searchField.textProperty().addListener((field, before, text) -> {
            String wanted = text.toLowerCase(Locale.ROOT);
            filtered.setPredicate(mood -> mood.toString().toLowerCase(Locale.ROOT).contains(wanted));
        });
        Moodview.setItems(filtered);
        refresh();
    }

    private void refresh() {
        moods.setAll(service.afficherMood(SessionManager.getCurrentUser().getId()));
    }

    @FXML
    private void modifierMood(ActionEvent event) {
        Mood selected = selectedMood();
        if (selected == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getMood());
        dialog.setHeaderText(null);
        dialog.setContentText("Humeur :");
        Optional<String> answer = dialog.showAndWait();
        if (answer.isEmpty()) {
            return;
        }
        if (Validation.isBlank(answer.get())) {
            Dialogs.error("L'humeur ne peut pas être vide.");
            return;
        }
        selected.setMood(answer.get().trim());
        service.modifierMood(selected);
        refresh();
    }

    @FXML
    private void supprimermood(ActionEvent event) {
        Mood selected = selectedMood();
        if (selected != null && Dialogs.confirm("Supprimer cette humeur ?")) {
            service.supprimerMood(selected);
            refresh();
        }
    }

    @FXML
    private void stat(ActionEvent event) {
        Map<String, Long> counts = moods.stream()
                .collect(Collectors.groupingBy(Mood::getMood, TreeMap::new, Collectors.counting()));
        PieChart chart = new PieChart();
        chart.setTitle("Mes humeurs");
        counts.forEach((mood, count) -> chart.getData().add(new PieChart.Data(
                String.format("%s %.0f %%", mood, 100.0 * count / moods.size()), count)));
        Stage stage = new Stage();
        stage.setScene(new Scene(chart));
        stage.show();
    }

    @FXML
    private void pdf(ActionEvent event) throws IOException {
        List<List<String>> rows = moods.stream()
                .map(mood -> List.of(mood.getMood(), mood.getDescription()))
                .collect(Collectors.toList());
        PdfDialog.save(Moodview, "humeurs.pdf", "Mes humeurs", "", List.of("Humeur", "Description"), rows);
    }

    @FXML
    private void goQ(ActionEvent event) {
        Navigation.goTo(Moodview, "AjouterMood.fxml");
    }

    private Mood selectedMood() {
        Mood selected = Moodview.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Choisissez une humeur dans la liste.");
        }
        return selected;
    }
}
