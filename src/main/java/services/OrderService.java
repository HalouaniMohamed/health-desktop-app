package services;

import entities.ShoppingCartItem;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.BusinessException;
import tools.Database;
import tools.Sql;

/**
 * Saves the orders and keeps the stock right.
 * <p>
 * An order has two steps. First {@link #reserve} takes the stock, before the
 * payment. Then the payment decides: {@link #confirm} if it worked,
 * {@link #cancel} if it failed.
 *
 * @author ALPHA
 */
public class OrderService {

    /**
     * Takes the stock and saves the order, not paid yet. All or nothing: if one
     * product is missing, the stock of the others does not change.
     *
     * @return the number of the order
     */
    public int reserve(int userId, String address, List<ShoppingCartItem> items) {
        if (items.isEmpty()) {
            throw new BusinessException("Votre panier est vide.");
        }
        return Database.inTransaction(connection -> {
            int orderId = Sql.insert(connection,
                    "INSERT INTO commande (user_id, addresse, created_at, is_confirmed) VALUES (?, ?, ?, FALSE)",
                    userId, address, LocalDate.now());
            for (ShoppingCartItem item : items) {
                takeStock(connection, item);
                Sql.update(connection,
                        "INSERT INTO commande_item (commande_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                        orderId, item.getProduct().getId(), item.getQuantity(), item.getProduct().getPrice());
            }
            return orderId;
        });
    }

    /**
     * The payment worked: the order is final and the cart is empty again.
     */
    public void confirm(int orderId) {
        Database.inTransaction(connection -> {
            Sql.update(connection, "UPDATE commande SET is_confirmed = TRUE WHERE id = ?", orderId);
            return Sql.update(connection, "DELETE i FROM shopping_cart_item i"
                    + " JOIN commande o ON o.user_id = i.user_id"
                    + " JOIN commande_item ci ON ci.commande_id = o.id AND ci.product_id = i.product_id"
                    + " WHERE o.id = ?", orderId);
        });
    }

    /**
     * The payment failed: the products go back to the stock, the cart stays.
     */
    public void cancel(int orderId) {
        Database.inTransaction(connection -> {
            Sql.update(connection, "UPDATE product p JOIN commande_item ci ON ci.product_id = p.id"
                    + " JOIN commande o ON o.id = ci.commande_id"
                    + " SET p.quantity = p.quantity + ci.quantity WHERE o.id = ? AND NOT o.is_confirmed", orderId);
            return Sql.update(connection, "DELETE FROM commande WHERE id = ? AND NOT is_confirmed", orderId);
        });
    }

    /**
     * The money of the paid orders, day by day.
     */
    public Map<LocalDate, BigDecimal> salesByDay() {
        Map<LocalDate, BigDecimal> sales = new LinkedHashMap<>();
        Sql.query("SELECT o.created_at, SUM(ci.quantity * ci.unit_price) FROM commande o"
                + " JOIN commande_item ci ON ci.commande_id = o.id WHERE o.is_confirmed"
                + " GROUP BY o.created_at ORDER BY o.created_at",
                row -> sales.put(row.getObject(1, LocalDate.class), row.getBigDecimal(2)));
        return sales;
    }

    private static void takeStock(Connection connection, ShoppingCartItem item) throws SQLException {
        int changed = Sql.update(connection,
                "UPDATE product SET quantity = quantity - ? WHERE id = ? AND quantity >= ?",
                item.getQuantity(), item.getProduct().getId(), item.getQuantity());
        if (changed == 0) {
            throw new BusinessException("Il n'y a plus assez de stock pour " + item.getProduct().getName() + ".");
        }
    }
}
