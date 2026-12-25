package gui;

import entities.ShoppingCartItem;
import entities.User;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.YearMonth;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import services.CheckoutService;
import services.PaymentGateway;
import tools.Dialogs;
import tools.Mailer;
import tools.PdfReport;
import tools.SessionManager;
import tools.Validation;

/**
 * @author ALPHA
 */
public class CreditCardController implements Initializable {

    private static final Logger LOG = Logger.getLogger(CreditCardController.class.getName());

    private List<ShoppingCartItem> items;
    private Runnable afterOrder;

    @FXML
    private TextField tfEmail;
    @FXML
    private TextField tfCardNumber;
    @FXML
    private TextField tftCVC;
    @FXML
    private TextField tfMonth;
    @FXML
    private TextField tfYear;
    @FXML
    private Label totalPriceLabel;
    @FXML
    private Label demoLabel;
    @FXML
    private Button done;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tfEmail.setText(SessionManager.getCurrentUser().getEmail());
        demoLabel.setVisible(CheckoutService.isDemo());
    }

    void setCart(List<ShoppingCartItem> items, Runnable afterOrder) {
        this.items = items;
        this.afterOrder = afterOrder;
        totalPriceLabel.setText(ShoppingCartItem.totalOf(items) + " DT");
    }

    @FXML
    private void cancelStripe(ActionEvent event) {
        close();
    }

    @FXML
    private void stripeCheckout(ActionEvent event) {
        String error = findError();
        if (error != null) {
            Dialogs.error(error);
            return;
        }
        PaymentGateway.Card card = new PaymentGateway.Card(tfCardNumber.getText().replace(" ", ""),
                Integer.parseInt(tfMonth.getText()), Integer.parseInt(tfYear.getText()), tftCVC.getText());
        User user = SessionManager.getCurrentUser();
        String email = tfEmail.getText().trim();

        // The payment goes through the internet: do it outside the screen thread,
        // and block the button so that a second click cannot pay twice.
        done.setDisable(true);
        CompletableFuture.supplyAsync(() -> CheckoutService.create().buy(user, items, card))
                .whenComplete((orderId, failure) -> Platform.runLater(() -> {
                    done.setDisable(false);
                    if (failure != null) {
                        Dialogs.showUnexpected(failure);
                    } else {
                        orderDone(orderId, email);
                    }
                }));
    }

    private void orderDone(int orderId, String email) {
        sendInvoice(orderId, email);
        afterOrder.run();
        close();
        Dialogs.info("Merci ! Votre commande n° " + orderId + " est confirmée.");
    }

    private void sendInvoice(int orderId, String email) {
        try {
            File invoice = File.createTempFile("facture-" + orderId + "-", ".pdf");
            invoice.deleteOnExit();
            List<List<String>> rows = items.stream()
                    .map(item -> List.of(item.getProduct().getName(), String.valueOf(item.getQuantity()),
                            item.getTotal().toPlainString()))
                    .collect(Collectors.toList());
            PdfReport.write(invoice, "Commande n° " + orderId, "Merci de nous faire confiance !",
                    List.of("Nom du produit", "Quantité", "Prix"), rows,
                    "Prix total : " + ShoppingCartItem.totalOf(items) + " DT");
            Mailer.sendInBackground(email, "Commande confirmée",
                    "Bonjour, votre commande est confirmée. Vous trouvez la facture dans le fichier joint.", invoice);
        } catch (IOException ex) {
            // The order is paid. A missing invoice must not look like a failed order.
            LOG.log(Level.WARNING, "Invoice not written for order " + orderId, ex);
        }
    }

    private String findError() {
        if (!Validation.isEmail(tfEmail.getText().trim())) {
            return "L'adresse email est invalide.";
        }
        if (!tfCardNumber.getText().replace(" ", "").matches("\\d{16}")) {
            return "Le numéro de carte doit contenir 16 chiffres.";
        }
        if (!tfMonth.getText().matches("0[1-9]|1[0-2]") || !tfYear.getText().matches("\\d{4}")) {
            return "La date de la carte doit être au format MM et AAAA.";
        }
        YearMonth expiry = YearMonth.of(Integer.parseInt(tfYear.getText()), Integer.parseInt(tfMonth.getText()));
        if (expiry.isBefore(YearMonth.now())) {
            return "Votre carte est expirée.";
        }
        if (!tftCVC.getText().matches("\\d{3}")) {
            return "Le code CVC doit contenir 3 chiffres.";
        }
        return null;
    }

    private void close() {
        ((Stage) totalPriceLabel.getScene().getWindow()).close();
    }
}
