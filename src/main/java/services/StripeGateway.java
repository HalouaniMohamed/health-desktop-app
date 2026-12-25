package services;

import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.Token;
import com.stripe.net.RequestOptions;
import java.math.BigDecimal;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import tools.BusinessException;

/**
 * Pays with Stripe, in test mode.
 *
 * @author ALPHA
 */
public class StripeGateway implements PaymentGateway {

    private static final Logger LOG = Logger.getLogger(StripeGateway.class.getName());

    // The shop shows prices in dinars, but the test account charges dollars.
    private static final String CURRENCY = "usd";

    private final RequestOptions options;

    public StripeGateway(String secretKey) {
        this.options = RequestOptions.builder().setApiKey(secretKey).build();
    }

    @Override
    public void pay(BigDecimal amount, Card card, String description) {
        try {
            Token token = Token.create(Map.of("card", Map.of(
                    "number", card.number(),
                    "exp_month", card.month(),
                    "exp_year", card.year(),
                    "cvc", card.cvc())), options);
            Charge.create(Map.of(
                    "amount", toCents(amount),
                    "currency", CURRENCY,
                    "source", token.getId(),
                    "description", description), options);
        } catch (StripeException ex) {
            LOG.log(Level.WARNING, "Stripe refused the payment", ex);
            throw new BusinessException("Le paiement a été refusé : " + ex.getUserMessage());
        }
    }

    /**
     * Stripe wants a whole number of cents.
     */
    static long toCents(BigDecimal amount) {
        return amount.movePointRight(2).longValueExact();
    }
}
