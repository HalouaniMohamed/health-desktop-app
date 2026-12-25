package gui;

import entities.Category;
import entities.Product;
import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import services.CategoryService;
import services.ProductService;
import tools.Dialogs;
import tools.ImageStore;
import tools.Navigation;
import tools.Validation;

/**
 * Adds a product. The page "update" uses the same class: see UpdateProductController.
 *
 * @author ALPHA
 */
public class AddProductController implements Initializable {

    private final ProductService products = new ProductService();
    private Product product = new Product();
    private File picture;

    @FXML
    private TextField tfName;
    @FXML
    private TextArea tfDescription;
    @FXML
    private TextField tfPrice;
    @FXML
    private TextField tfQuantity;
    @FXML
    private ChoiceBox<Category> cbCategorie;
    @FXML
    private Label imageLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        imageLabel.setText("Pas d'image");
        cbCategorie.getItems().setAll(new CategoryService().getAllCategories());
    }

    void setProduct(Product product) {
        this.product = product;
        tfName.setText(product.getName());
        tfDescription.setText(product.getDescription());
        tfPrice.setText(product.getPrice().toPlainString());
        tfQuantity.setText(String.valueOf(product.getQuantity()));
        cbCategorie.setValue(product.getCategory());
        if (product.getImage() != null) {
            imageLabel.setText("Image déjà choisie");
        }
    }

    /**
     * Saves the product: a new one has no id yet.
     */
    @FXML
    private void addProduct(ActionEvent event) {
        String name = tfName.getText() == null ? "" : tfName.getText().trim();
        BigDecimal price = Validation.parsePrice(tfPrice.getText());
        Integer quantity = Validation.parseInt(tfQuantity.getText(), 0);

        if (name.length() < 3) {
            Dialogs.error("Le nom doit contenir au moins 3 caractères.");
        } else if (price == null) {
            Dialogs.error("Le prix est invalide.");
        } else if (quantity == null) {
            Dialogs.error("La quantité est invalide.");
        } else if (cbCategorie.getValue() == null) {
            Dialogs.error("Choisissez une catégorie.");
        } else if (products.nameTaken(name, product.getId())) {
            Dialogs.error("Ce nom existe déjà.");
        } else {
            product.setName(name);
            product.setDescription(tfDescription.getText());
            product.setPrice(price);
            product.setQuantity(quantity);
            product.setCategory(cbCategorie.getValue());
            save();
        }
    }

    private void save() {
        if (picture != null) {
            product.setImage(ImageStore.save(picture));
        }
        if (product.getId() == null) {
            products.add(product);
        } else {
            products.update(product);
        }
        Navigation.goTo(tfName, "AdminProductsList.fxml");
        Dialogs.info("Produit enregistré.");
    }

    @FXML
    private void handleUploadImage(ActionEvent event) {
        File chosen = PictureDialog.choose(tfName);
        if (chosen != null) {
            picture = chosen;
            imageLabel.setText(chosen.getName());
        }
    }
}
