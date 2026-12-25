package services;

import entities.Category;
import entities.Product;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import tools.BusinessException;
import tools.Sql;

/**
 * @author ALPHA
 */
public class ProductService {

    // Each column has a clear name here, because product and category both have
    // an "id" and a "description".
    static final String COLUMNS = "p.id AS p_id, p.name, p.description AS p_description, p.price, p.image,"
            + " p.quantity AS p_quantity, p.created_at, p.updated_at AS p_updated_at,"
            + " c.id AS c_id, c.category_name, c.description AS c_description";

    private static final String SELECT = "SELECT " + COLUMNS + " FROM product p JOIN category c ON p.category_id = c.id";

    public void add(Product p) {
        LocalDate today = LocalDate.now();
        p.setId(Sql.insert("INSERT INTO product (name, description, price, image, quantity, created_at, updated_at,"
                + " category_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                p.getName(), p.getDescription(), p.getPrice(), p.getImage(), p.getQuantity(), today, today,
                p.getCategory().getId()));
    }

    public void update(Product p) {
        Sql.update("UPDATE product SET name = ?, description = ?, price = ?, image = ?, quantity = ?, updated_at = ?,"
                + " category_id = ? WHERE id = ?",
                p.getName(), p.getDescription(), p.getPrice(), p.getImage(), p.getQuantity(), LocalDate.now(),
                p.getCategory().getId(), p.getId());
    }

    public void delete(Product p) {
        if (Sql.count("SELECT COUNT(*) FROM commande_item WHERE product_id = ?", p.getId()) > 0) {
            throw new BusinessException("Le produit " + p.getName()
                    + " est dans une commande. Mettez sa quantité à 0 au lieu de le supprimer.");
        }
        Sql.update("DELETE FROM product WHERE id = ?", p.getId());
    }

    public List<Product> getAllProducts() {
        return Sql.query(SELECT + " ORDER BY p.id", ProductService::toProduct);
    }

    /**
     * True when another product has this name. Pass null as id for a new product.
     */
    public boolean nameTaken(String name, Integer id) {
        return Sql.count("SELECT COUNT(*) FROM product WHERE name = ? AND id <> ?", name, id == null ? 0 : id) > 0;
    }

    static Product toProduct(ResultSet row) throws SQLException {
        Category category = new Category(row.getString("category_name"), row.getString("c_description"));
        category.setId(row.getInt("c_id"));
        Product p = new Product(row.getString("name"), row.getString("p_description"), row.getBigDecimal("price"),
                row.getString("image"), row.getInt("p_quantity"), category);
        p.setId(row.getInt("p_id"));
        p.setCreatedAt(row.getObject("created_at", LocalDate.class));
        p.setUpdatedAt(row.getObject("p_updated_at", LocalDate.class));
        return p;
    }
}
