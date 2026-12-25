package gui;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

/**
 * A table column with an icon to click in each row.
 *
 * @author ALPHA
 */
final class IconColumn {

    private IconColumn() {
    }

    static <T> void trash(TableColumn<T, String> column, Consumer<T> action) {
        show(column, FontAwesomeIcon.TRASH, "#ff1744", action);
    }

    static <T> void pencil(TableColumn<T, String> column, Consumer<T> action) {
        show(column, FontAwesomeIcon.PENCIL_SQUARE, "#00E676", action);
    }

    private static <T> void show(TableColumn<T, String> column, FontAwesomeIcon icon, String color, Consumer<T> action) {
        column.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                FontAwesomeIconView view = new FontAwesomeIconView(icon);
                view.setStyle("-fx-cursor: hand; -glyph-size: 28px; -fx-fill: " + color + ";");
                // The row of the icon, not the selected row: they can be different
                view.setOnMouseClicked(event -> action.accept(getTableRow().getItem()));
                setAlignment(Pos.CENTER);
                setGraphic(view);
            }
        });
    }
}
