package gui;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import services.CabinetService;

/**
 * @author Mongi
 */
public class StatistiqueController implements Initializable {

    @FXML
    private BarChart<String, Number> stats;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Rendez-vous");
        new CabinetService().countRendezVousByCabinet()
                .forEach((name, count) -> series.getData().add(new XYChart.Data<>(name, count)));
        stats.setTitle("Rendez-vous par cabinet");
        stats.getXAxis().setLabel("Cabinet");
        stats.getYAxis().setLabel("Nombre de rendez-vous");
        stats.getData().add(series);
    }
}
