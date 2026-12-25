package gui;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import services.EvenementsService;
import tools.Navigation;

/**
 * @author Ahmed Ben Abid
 */
public class StatController implements Initializable {

    @FXML
    private BarChart<String, Number> stat;
    @FXML
    private CategoryAxis xAxis;
    @FXML
    private NumberAxis yAxis;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        xAxis.setLabel("Événement");
        yAxis.setLabel("Places réservées");
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Places réservées par événement");
        new EvenementsService().countPlacesByEvent()
                .forEach((name, places) -> series.getData().add(new XYChart.Data<>(name, places)));
        stat.getData().add(series);
    }

    @FXML
    private void retour(ActionEvent event) {
        Navigation.goTo(stat, "AfficheReservation.fxml");
    }
}
