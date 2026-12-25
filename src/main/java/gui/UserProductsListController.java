package gui;

import entities.Product;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import services.CartService;
import services.ProductService;
import tools.Dialogs;
import tools.ImageStore;
import tools.SessionManager;

/**
 * @author ALPHA
 */
public class UserProductsListController implements Initializable {

    private static final int PER_PAGE = 8;
    private static final int PER_ROW = 4;

    private final CartService cart = new CartService();
    private List<Product> products;
    private int page;

    @FXML
    private GridPane gridPane;
    @FXML
    private HBox pagination;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        products = new ProductService().getAllProducts();
        showPage(0);
    }

    private void showPage(int wanted) {
        if (wanted < 0 || wanted >= pageCount()) {
            return;
        }
        page = wanted;
        gridPane.getChildren().clear();
        int first = page * PER_PAGE;
        int last = Math.min(first + PER_PAGE, products.size());
        for (int i = first; i < last; i++) {
            gridPane.add(createCard(products.get(i)), (i - first) % PER_ROW, (i - first) / PER_ROW);
        }

        pagination.getChildren().clear();
        for (int i = 0; i < pageCount(); i++) {
            int target = i;
            Button button = new Button(String.valueOf(i + 1));
            button.setStyle(i == page
                    ? "-fx-background-color: #26ace2; -fx-text-fill: white;"
                    : "-fx-background-color: white; -fx-text-fill: black;");
            button.setOnAction(event -> showPage(target));
            pagination.getChildren().add(button);
        }
    }

    private int pageCount() {
        return (products.size() + PER_PAGE - 1) / PER_PAGE;
    }

    private Node createCard(Product product) {
        ImageView picture = new ImageView(ImageStore.load(product.getImage()));
        picture.setFitWidth(150);
        picture.setFitHeight(150);
        picture.setPreserveRatio(true);

        boolean available = product.getQuantity() > 0;
        Label stock = new Label(available ? "disponible" : "non disponible");
        stock.setTextFill(available ? Color.GREEN : Color.RED);

        Button buy = new Button("Ajouter au panier");
        buy.setStyle("-fx-background-color: #26ace2; -fx-text-fill: white; -fx-font-size: 14px;");
        buy.setDisable(!available || !SessionManager.isLoggedIn());
        buy.setOnAction(event -> {
            cart.add(SessionManager.getCurrentUser().getId(), product);
            Dialogs.notify("Panier", product.getName() + " est dans votre panier.");
        });

        VBox card = new VBox(8, picture, new Label(product.getName()),
                new Label(product.getPrice() + " DT"), stock, buy);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5; -fx-border-width: 2;");
        return card;
    }

    @FXML
    private void handlePrevButton(ActionEvent event) {
        showPage(page - 1);
    }

    @FXML
    private void handleNextButton(ActionEvent event) {
        showPage(page + 1);
    }
}
