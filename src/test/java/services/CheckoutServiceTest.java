package services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Product;
import entities.ShoppingCartItem;
import entities.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.BusinessException;
import tools.Sql;

/**
 * The demo cart has 2 notebooks at 24.90 and 1 ball at 9.90.
 */
class CheckoutServiceTest extends DatabaseTest {

    private static final PaymentGateway.Card CARD = new PaymentGateway.Card("4242424242424242", 1, 2099, "123");
    private static final PaymentGateway REFUSES = (amount, card, description) -> {
        throw new BusinessException("refused");
    };

    private final CartService cart = new CartService();
    private final OrderService orders = new OrderService();

    private int stockOf(int productId) {
        return Sql.count("SELECT quantity FROM product WHERE id = ?", productId);
    }

    private Product product(int id) {
        return new ProductService().getAllProducts().get(id - 1);
    }

    @Test
    void theTotalIsExact() {
        assertEquals(new BigDecimal("59.70"), ShoppingCartItem.totalOf(cart.getCartItems(PATIENT)));
    }

    @Test
    void aPaidOrderIsSavedAndTheCartIsEmpty() {
        BigDecimal[] charged = new BigDecimal[1];
        CheckoutService checkout = new CheckoutService(orders, (amount, card, text) -> charged[0] = amount);

        int orderId = checkout.buy(patient(), cart.getCartItems(PATIENT), CARD);

        assertEquals(new BigDecimal("59.70"), charged[0]);
        assertEquals(1, Sql.count("SELECT is_confirmed FROM commande WHERE id = ?", orderId));
        assertEquals(2, Sql.count("SELECT COUNT(*) FROM commande_item WHERE commande_id = ?", orderId));
        assertEquals(13, stockOf(1));
        assertEquals(39, stockOf(3));
        assertTrue(cart.getCartItems(PATIENT).isEmpty());
    }

    @Test
    void aRefusedPaymentGivesTheStockBackAndKeepsTheCart() {
        CheckoutService checkout = new CheckoutService(orders, REFUSES);

        assertThrows(BusinessException.class, () -> checkout.buy(patient(), cart.getCartItems(PATIENT), CARD));

        assertEquals(15, stockOf(1));
        assertEquals(40, stockOf(3));
        assertEquals(2, cart.getCartItems(PATIENT).size());
        assertEquals(1, Sql.count("SELECT COUNT(*) FROM commande"));
    }

    @Test
    void whenOneProductIsMissingNothingIsReservedAndNobodyPays() {
        List<ShoppingCartItem> items = cart.getCartItems(PATIENT);
        Sql.update("UPDATE product SET quantity = 0 WHERE id = 3");
        CheckoutService checkout = new CheckoutService(orders, (amount, card, text) -> {
            throw new AssertionError("must not pay");
        });

        assertThrows(BusinessException.class, () -> checkout.buy(patient(), items, CARD));

        assertEquals(15, stockOf(1));
    }

    @Test
    void theCartNeverHoldsMoreThanTheStock() {
        cart.add(PATIENT, product(2));
        cart.add(PATIENT, product(2));
        assertEquals(2, Sql.count("SELECT quantity FROM shopping_cart_item WHERE product_id = 2"));

        Sql.update("UPDATE product SET quantity = 2 WHERE id = 2");
        assertThrows(BusinessException.class, () -> cart.add(PATIENT, product(2)));
        assertThrows(BusinessException.class, () -> cart.add(PATIENT, product(4)));
    }

    @Test
    void statisticsCountOnlyPaidOrders() {
        orders.reserve(PATIENT, "Ariana", cart.getCartItems(PATIENT));

        assertEquals(new BigDecimal("39.50"), orders.salesByDay().get(LocalDate.now()));
    }

    @Test
    void stripeReceivesCents() {
        assertEquals(5970, StripeGateway.toCents(new BigDecimal("59.70")));
    }

    private User patient() {
        return new UserService().findById(PATIENT).orElseThrow();
    }
}
