package services;

import java.math.BigDecimal;
import java.util.logging.Logger;

/**
 * Accepts every payment and takes no money. The application uses it when there is
 * no Stripe key, and the payment page says so.
 */
public class DemoGateway implements PaymentGateway {

    private static final Logger LOG = Logger.getLogger(DemoGateway.class.getName());

    @Override
    public void pay(BigDecimal amount, Card card, String description) {
        LOG.info("Demo payment, no money taken: " + amount);
    }
}
