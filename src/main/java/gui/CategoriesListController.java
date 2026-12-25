package gui;

import entities.Category;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import services.CategoryService;
import tools.Dialogs;
import tools.Navigation;

/**
 * @author ALPHA
 */
public class CategoriesListController implements Initializable {

    private final CategoryService categories = new CategoryService();

    @FXML
    private TableView<Category> categoriesView;
    @FXML
    private TableColumn<Category, String> idC;
    @FXML
    private TableColumn<Category, String> nameC;
    @FXML
    private TableColumn<Category, String> descriptionC;
    @FXML
    private TableColumn<Category, String> createdAtC;
    @FXML
    private TableColumn<Category, String> updatedAtC;
    @FXML
    private TableColumn<Category, String> updateC;
    @FXML
    private TableColumn<Category, String> deleteC;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idC.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameC.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        descriptionC.setCellValueFactory(new PropertyValueFactory<>("description"));
        createdAtC.setCellValueFactory(new PropertyValueFactory<>("createAt"));
        updatedAtC.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));
        IconColumn.trash(deleteC, this::delete);
        IconColumn.pencil(updateC, category -> Navigation.goTo(categoriesView, "UpdateCategory.fxml",
                (UpdateCategoryController next) -> next.setCategory(category)));
        refreshTable();
    }

    @FXML
    private void refreshTable() {
        categoriesView.setItems(FXCollections.observableArrayList(categories.getAllCategories()));
    }

    private void delete(Category category) {
        if (Dialogs.confirm("Supprimer la catégorie " + category.getCategoryName() + " ?")) {
            categories.delete(category);
            refreshTable();
        }
    }
}
