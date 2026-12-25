package gui;

import entities.ShoppingCartItem;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.ImageView;
import services.CartService;
import tools.ImageStore;
import tools.Navigation;
import tools.SessionManager;

/**
 * @author ALPHA
 */
public class UserCartController implements Initializable {

    private final CartService cart = new CartService();
    private List<ShoppingCartItem> items;

    @FXML
    private TableView<ShoppingCartItem> cartTable;
    @FXML
    private TableColumn<ShoppingCartItem, String> itemName;
    @FXML
    private TableColumn<ShoppingCartItem, String> itemImage;
    @FXML
    private TableColumn<ShoppingCartItem, String> itemPrice;
    @FXML
    private TableColumn<ShoppingCartItem, String> itemQuantity;
    @FXML
    private TableColumn<ShoppingCartItem, String> itemTotalPrice;
    @FXML
    private TableColumn<ShoppingCartItem, String> itemDelete;
    @FXML
    private Button btn;
    @FXML
    private Label prixTotale;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        itemName.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getProduct().getName()));
        itemPrice.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getProduct().getPrice().toPlainString()));
        itemQuantity.setCellValueFactory(row -> new SimpleStringProperty(
                String.valueOf(row.getValue().getQuantity())));
        itemTotalPrice.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getTotal().toPlainString()));
        itemImage.setCellFactory(column -> new PictureCell());
        IconColumn.trash(itemDelete, item -> {
            cart.remove(SessionManager.getCurrentUser().getId(), item.getProduct());
            refresh();
        });
        refresh();
    }

    void refresh() {
        items = cart.getCartItems(SessionManager.getCurrentUser().getId());
        cartTable.setItems(FXCollections.observableArrayList(items));
        prixTotale.setText(ShoppingCartItem.totalOf(items).toPlainString());
        btn.setDisable(items.isEmpty());
    }

    @FXML
    private void makeOrder(ActionEvent event) {
        Navigation.openWindow("CreditCard.fxml", (CreditCardController next) -> next.setCart(items, this::refresh)).show();
    }

    private static class PictureCell extends TableCell<ShoppingCartItem, String> {

        @Override
        protected void updateItem(String text, boolean empty) {
            super.updateItem(text, empty);
            if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                setGraphic(null);
                return;
            }
            ImageView view = new ImageView(ImageStore.load(getTableRow().getItem().getProduct().getImage()));
            view.setFitWidth(80);
            view.setFitHeight(80);
            view.setPreserveRatio(true);
            setGraphic(view);
        }
    }
}
