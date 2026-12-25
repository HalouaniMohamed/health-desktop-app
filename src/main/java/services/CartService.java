package services;

import entities.Product;
import entities.ShoppingCartItem;
import java.util.List;
import tools.BusinessException;
import tools.Sql;

/**
 * @author ALPHA
 */
public class CartService {

    public List<ShoppingCartItem> getCartItems(int userId) {
        return Sql.query("SELECT i.quantity, " + ProductService.COLUMNS + " FROM shopping_cart_item i"
                + " JOIN product p ON i.product_id = p.id JOIN category c ON p.category_id = c.id"
                + " WHERE i.user_id = ? ORDER BY i.id",
                row -> new ShoppingCartItem(row.getInt("i.quantity"), ProductService.toProduct(row)), userId);
    }

    /**
     * Adds one unit of the product. If it is already in the cart, its quantity
     * goes up by one. The request adds nothing when the stock is too low.
     */
    public void add(int userId, Product product) {
        int changed = Sql.update("INSERT INTO shopping_cart_item (user_id, product_id, quantity)"
                + " SELECT ?, p.id, 1 FROM product p"
                + " LEFT JOIN shopping_cart_item i ON i.product_id = p.id AND i.user_id = ?"
                + " WHERE p.id = ? AND p.quantity > COALESCE(i.quantity, 0)"
                + " ON DUPLICATE KEY UPDATE quantity = shopping_cart_item.quantity + 1",
                userId, userId, product.getId());
        if (changed == 0) {
            throw new BusinessException("Il n'y a pas assez de stock pour " + product.getName() + ".");
        }
    }

    public void remove(int userId, Product product) {
        Sql.update("DELETE FROM shopping_cart_item WHERE user_id = ? AND product_id = ?", userId, product.getId());
    }
}
