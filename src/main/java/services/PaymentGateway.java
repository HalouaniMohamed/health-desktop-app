package services;

import java.math.BigDecimal;

/**
 * Takes the money. The rest of the application knows only this interface, so the
 * tests and the demo mode do not need Stripe.
 */
public interface PaymentGateway {

    /**
     * @throws tools.BusinessException when the payment is refused
     */
    void pay(BigDecimal amount, Card card, String description);

    record Card(String number, int month, int year, String cvc) {

        // Never write a card number in a log
        @Override
        public String toString() {
            return "Card[hidden]";
        }
    }
}
