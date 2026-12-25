package gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import tools.Navigation;

/**
 * @author rayen
 */
public class SideMenuController {

    @FXML
    private VBox menu;

    @FXML
    private void showCategories(ActionEvent event) {
        Navigation.goTo(menu, "CategoriesList.fxml");
    }

    @FXML
    private void addCategory(ActionEvent event) {
        Navigation.goTo(menu, "AddCategory.fxml");
    }

    @FXML
    private void showProducts(ActionEvent event) {
        Navigation.goTo(menu, "AdminProductsList.fxml");
    }

    @FXML
    private void addProduct(ActionEvent event) {
        Navigation.goTo(menu, "AddProduct.fxml");
    }

    @FXML
    private void redirectToAddE(ActionEvent event) {
        Navigation.goTo(menu, "AddE.fxml");
    }

    @FXML
    private void redirectToUsers(ActionEvent event) {
        Navigation.goTo(menu, "User_List.fxml");
    }

    @FXML
    private void redirectToPost(ActionEvent event) {
        Navigation.goTo(menu, "AdminPost.fxml");
    }

    @FXML
    private void redirectToCommentaire(ActionEvent event) {
        Navigation.goTo(menu, "AdminCommentaire.fxml");
    }

    @FXML
    private void redirectToStatistics(ActionEvent event) {
        Navigation.goTo(menu, "AdminStatistics.fxml");
    }
}
