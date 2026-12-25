package gui;

import entities.Category;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import services.CategoryService;
import tools.Dialogs;
import tools.Navigation;

/**
 * Adds a category. The page "update" uses the same class: see UpdateCategoryController.
 *
 * @author ALPHA
 */
public class AddCategoryController {

    private final CategoryService categories = new CategoryService();
    protected Category category = new Category();

    @FXML
    private TextField tfName;
    @FXML
    private TextArea tfDescription;

    void setCategory(Category category) {
        this.category = category;
        tfName.setText(category.getCategoryName());
        tfDescription.setText(category.getDescription());
    }

    /**
     * Saves the category: a new one has no id yet.
     */
    @FXML
    protected void addCategory(ActionEvent event) {
        String name = tfName.getText() == null ? "" : tfName.getText().trim();
        if (name.length() < 3) {
            Dialogs.error("Le nom doit contenir au moins 3 caractères.");
            return;
        }
        if (categories.nameTaken(name, category.getId())) {
            Dialogs.error("Ce nom existe déjà.");
            return;
        }
        category.setCategoryName(name);
        category.setDescription(tfDescription.getText());
        if (category.getId() == null) {
            categories.add(category);
        } else {
            categories.update(category);
        }
        Navigation.goTo(tfName, "CategoriesList.fxml");
        Dialogs.info("Catégorie enregistrée.");
    }
}
