package gui;

import entities.Product;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import services.ProductService;
import tools.Dialogs;
import tools.Navigation;

/**
 * @author ALPHA
 */
public class AdminProductsListController implements Initializable {

    private final ProductService products = new ProductService();

    @FXML
    private TableView<Product> productsView;
    @FXML
    private TableColumn<Product, String> idC;
    @FXML
    private TableColumn<Product, String> nameC;
    @FXML
    private TableColumn<Product, String> descriptionC;
    @FXML
    private TableColumn<Product, String> categoryC;
    @FXML
    private TableColumn<Product, String> priceC;
    @FXML
    private TableColumn<Product, String> quantityC;
    @FXML
    private TableColumn<Product, String> createdAtC;
    @FXML
    private TableColumn<Product, String> updatedAtC;
    @FXML
    private TableColumn<Product, String> updateC;
    @FXML
    private TableColumn<Product, String> deleteC;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idC.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameC.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionC.setCellValueFactory(new PropertyValueFactory<>("description"));
        categoryC.setCellValueFactory(new PropertyValueFactory<>("category"));
        priceC.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityC.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        createdAtC.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtC.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));
        IconColumn.trash(deleteC, this::delete);
        IconColumn.pencil(updateC, product -> Navigation.goTo(productsView, "UpdateProduct.fxml",
                (UpdateProductController next) -> next.setProduct(product)));
        refreshTable();
    }

    @FXML
    private void refreshTable() {
        productsView.setItems(FXCollections.observableArrayList(products.getAllProducts()));
    }

    private void delete(Product product) {
        if (Dialogs.confirm("Supprimer le produit " + product.getName() + " ?")) {
            products.delete(product);
            refreshTable();
        }
    }
}
