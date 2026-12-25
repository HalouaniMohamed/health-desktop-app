package gui;

import java.io.File;
import java.io.IOException;
import java.util.List;
import javafx.scene.Node;
import javafx.stage.FileChooser;
import tools.Dialogs;
import tools.PdfReport;

/**
 * Asks the user where to save a PDF, then writes it.
 *
 * @author ALPHA
 */
final class PdfDialog {

    private PdfDialog() {
    }

    static void save(Node node, String fileName, String title, String introduction,
            List<String> headers, List<List<String>> rows) throws IOException {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.setInitialFileName(fileName);
        File file = chooser.showSaveDialog(node.getScene().getWindow());
        if (file != null) {
            PdfReport.write(file, title, introduction, headers, rows, "");
            Dialogs.info("Le fichier est prêt : " + file.getAbsolutePath());
        }
    }
}
