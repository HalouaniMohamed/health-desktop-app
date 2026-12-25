package gui;

import java.io.File;
import javafx.scene.Node;
import javafx.stage.FileChooser;

/**
 * Asks the user for a picture on their computer.
 *
 * @author rayen
 */
final class PictureDialog {

    private PictureDialog() {
    }

    /**
     * @return the file, or null when the user cancels
     */
    static File choose(Node node) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir une image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        return chooser.showOpenDialog(node.getScene().getWindow());
    }
}
