package gui;

import entities.Post;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import services.PostService;
import tools.Navigation;

/**
 * @author asus
 */
public class ZiwController implements Initializable {

    private final PostService service = new PostService();

    @FXML
    private GridPane gridPane;
    @FXML
    private TextField id_recherche;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();
    }

    private void refresh() {
        String wanted = id_recherche.getText() == null ? "" : id_recherche.getText().toLowerCase(Locale.ROOT);
        gridPane.getChildren().clear();
        List<Post> posts = service.afficher();
        int shown = 0;
        for (Post post : posts) {
            String text = String.join(" ", post.getDescription(), post.getPublication(), post.getNom_utilisateur());
            if (text.toLowerCase(Locale.ROOT).contains(wanted)) {
                gridPane.add(createCard(post), shown % 2, shown / 2);
                shown++;
            }
        }
    }

    private VBox createCard(Post post) {
        Label text = new Label(post.toString());
        text.setWrapText(true);
        Button like = iconButton("/images/like.png", () -> service.like(post));
        Button dislike = iconButton("/images/dislike.png", () -> service.dislike(post));
        VBox card = new VBox(8, text, new HBox(10, like, dislike));
        card.setStyle("-fx-padding: 10;");
        return card;
    }

    private Button iconButton(String picture, Runnable action) {
        ImageView icon = new ImageView(getClass().getResource(picture).toExternalForm());
        icon.setFitWidth(24);
        icon.setFitHeight(24);
        Button button = new Button(null, icon);
        button.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        button.setOnAction(event -> {
            action.run();
            refresh();
        });
        return button;
    }

    @FXML
    private void cherchepost(ActionEvent event) {
        refresh();
    }

    @FXML
    private void goQ(ActionEvent event) {
        Navigation.goTo(gridPane, "AffichePuser.fxml");
    }

    @FXML
    private void addP(ActionEvent event) {
        Navigation.goTo(gridPane, "Post.fxml");
    }
}
