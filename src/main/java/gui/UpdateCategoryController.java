package gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

/**
 * @author ALPHA
 */
public class UpdateCategoryController extends AddCategoryController {

    @FXML
    private void updateCategory(ActionEvent event) {
        addCategory(event);
    }
}
