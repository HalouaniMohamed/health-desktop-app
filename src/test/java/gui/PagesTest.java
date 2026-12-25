package gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Product;
import entities.Role;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import services.DatabaseTest;
import services.ProductService;
import services.UserService;
import tools.Navigation;
import tools.SessionManager;

/**
 * Opens the real pages. FXML files are not compiled, so a wrong file name or a
 * missing method only shows when the page opens.
 */
class PagesTest extends DatabaseTest {

    private Stage stage;

    @BeforeAll
    static void startJavaFx() {
        Platform.setImplicitExit(false);
        Platform.startup(() -> {
        });
    }

    @AfterEach
    void closeWindow() throws Exception {
        onScreen(() -> {
            if (stage != null) {
                stage.close();
            }
            SessionManager.logout();
            return null;
        });
    }

    static List<String> allPages() throws Exception {
        try (Stream<Path> files = Files.list(Path.of("src/main/resources/gui"))) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(".fxml")).sorted().collect(Collectors.toList());
        }
    }

    @ParameterizedTest
    @MethodSource("allPages")
    void everyPageOpensWithAllItsPictures(String page) throws Exception {
        logInAs("patient@example.com");
        onScreen(() -> {
            Parent root = Navigation.load(page, controller -> {
            });
            for (Node node : root.lookupAll("*")) {
                if (node instanceof ImageView && ((ImageView) node).getImage() != null) {
                    assertFalse(((ImageView) node).getImage().isError(), "broken picture in " + page);
                }
            }
            return null;
        });
    }

    @Test
    void theHomePageOpensWithoutAnAccount() throws Exception {
        open("Home.fxml");
        click("Produits");
        assertEquals(4, onScreen(() -> find(GridPane.class).getChildren().size()));
    }

    @Test
    void aPatientLogsInAndSeesTheirOwnData() throws Exception {
        logInOnTheScreen("patient@example.com");

        assertTrue(SessionManager.hasRole(Role.PATIENT));
        onScreen(() -> {
            Navigation.goTo(stage.getScene().getRoot(), "UserCart.fxml");
            return null;
        });
        assertEquals(2, onScreen(() -> find(TableView.class).getItems().size()));
    }

    @Test
    void anAdministratorArrivesOnTheUserList() throws Exception {
        logInOnTheScreen("admin@example.com");

        assertEquals(3, onScreen(() -> find(ListView.class).getItems().size()));
    }

    @ParameterizedTest
    @CsvSource({
        "Utilisateurs, #User_Listfx", "Post, #listViewQuestion", "Commentaires, #listViewCommentaire",
        "Ajouter Evénements, #tfLocation", "Liste des Catégories, #categoriesView", "Ajouter Catégorie, #tfDescription",
        "Liste des Produits, #productsView", "Ajouter Produit, #cbCategorie", "Statistiques, #apane"})
    void theAdminMenuOpensEachPage(String button, String marker) throws Exception {
        logInAs("admin@example.com");
        open("AdminProductsList.fxml");
        Scene before = stage.getScene();

        click(button);

        assertTrue(stage.getScene() != before, "nothing happened after a click on " + button);
        assertNotNull(stage.getScene().getRoot().lookup(marker), button + " opened the wrong page");
    }

    @Test
    void theProductFormShowsTheProduct() throws Exception {
        logInAs("admin@example.com");
        onScreen(() -> {
            Product product = new ProductService().getAllProducts().get(0);
            Parent root = Navigation.load("UpdateProduct.fxml",
                    (UpdateProductController next) -> next.setProduct(product));
            assertEquals("24.90", ((TextField) root.lookup("#tfPrice")).getText());
            assertNotNull(((ChoiceBox<?>) root.lookup("#cbCategorie")).getValue());
            return null;
        });
    }

    // ---------------------------------------------------------------- helpers

    private static void logInAs(String email) {
        SessionManager.setCurrentUser(new UserService().authenticate(email, "demo-password").orElseThrow());
    }

    private void logInOnTheScreen(String email) throws Exception {
        open("Front_Login.fxml");
        onScreen(() -> {
            ((TextField) stage.getScene().lookup("#emaillogin")).setText(email);
            ((TextField) stage.getScene().lookup("#passwordlogin")).setText("demo-password");
            return null;
        });
        click("Se connecter");
    }

    private void open(String page) throws Exception {
        onScreen(() -> {
            stage = Navigation.openWindow(page, controller -> {
            });
            stage.show();
            return null;
        });
    }

    private void click(String text) throws Exception {
        onScreen(() -> {
            stage.getScene().getRoot().lookupAll(".button").stream()
                    .filter(node -> text.equals(((Button) node).getText())).findFirst()
                    .map(Button.class::cast).orElseThrow(() -> new AssertionError("no button " + text)).fire();
            stage.getScene().getRoot().applyCss();
            stage.getScene().getRoot().layout();
            return null;
        });
    }

    private <T extends Node> T find(Class<T> type) {
        return stage.getScene().getRoot().lookupAll("*").stream()
                .filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    /** Runs the code in the JavaFX thread and gives its result, or its error. */
    private static <T> T onScreen(Callable<T> code) throws Exception {
        FutureTask<T> task = new FutureTask<>(code);
        Platform.runLater(task);
        return task.get();
    }
}
