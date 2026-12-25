package services;

import entities.ShoppingCartItem;
import entities.User;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import tools.BusinessException;
import tools.Config;
import tools.DataAccessException;

/**
 * Buys a cart: stock first, payment second, final order last.
 */
public class CheckoutService {

    private static final Logger LOG = Logger.getLogger(CheckoutService.class.getName());

    private final OrderService orders;
    private final PaymentGateway payment;

    public CheckoutService(OrderService orders, PaymentGateway payment) {
        this.orders = orders;
        this.payment = payment;
    }

    public static CheckoutService create() {
        PaymentGateway gateway = isDemo()
                ? new DemoGateway()
                : new StripeGateway(Config.require("STRIPE_SECRET_KEY"));
        return new CheckoutService(new OrderService(), gateway);
    }

    public static boolean isDemo() {
        return !Config.isSet("STRIPE_SECRET_KEY");
    }

    /**
     * @return the number of the order
     */
    public int buy(User user, List<ShoppingCartItem> items, PaymentGateway.Card card) {
        int orderId = orders.reserve(user.getId(), user.getAddress(), items);
        try {
            payment.pay(ShoppingCartItem.totalOf(items), card, "Commande " + orderId);
        } catch (RuntimeException ex) {
            orders.cancel(orderId);
            throw ex;
        }
        try {
            orders.confirm(orderId);
        } catch (DataAccessException ex) {
            // The money is taken, so the stock must stay reserved.
            LOG.log(Level.SEVERE, "Order " + orderId + " is paid but not confirmed", ex);
            throw new BusinessException("Le paiement est accepté, mais la commande " + orderId
                    + " n'est pas confirmée. Ne payez pas une deuxième fois et contactez-nous.");
        }
        return orderId;
    }
}
