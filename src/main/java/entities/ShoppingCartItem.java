package entities;

import java.math.BigDecimal;
import java.util.List;

/**
 * A product in the cart, and how many of it.
 *
 * @author ALPHA
 */
public class ShoppingCartItem {

    private int quantity;
    private Product product;

    public ShoppingCartItem() {
    }

    public ShoppingCartItem(int quantity, Product product) {
        this.quantity = quantity;
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public BigDecimal getTotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public static BigDecimal totalOf(List<ShoppingCartItem> items) {
        return items.stream().map(ShoppingCartItem::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
