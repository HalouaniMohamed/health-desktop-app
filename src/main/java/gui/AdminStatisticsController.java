package gui;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.AnchorPane;
import services.OrderService;

/**
 * Shows the paid orders of our own database, day by day.
 *
 * @author ALPHA
 */
public class AdminStatisticsController implements Initializable {

    @FXML
    private AnchorPane apane;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        XYChart.Series<String, Number> sales = new XYChart.Series<>();
        new OrderService().salesByDay()
                .forEach((day, amount) -> sales.getData().add(new XYChart.Data<>(day.toString(), amount)));

        CategoryAxis days = new CategoryAxis();
        days.setLabel("Date");
        NumberAxis amounts = new NumberAxis();
        amounts.setLabel("Ventes en dinars");
        BarChart<String, Number> chart = new BarChart<>(days, amounts);
        chart.setTitle("Ventes par jour");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefSize(800, 600);
        chart.getData().add(sales);
        apane.getChildren().add(chart);
    }
}
