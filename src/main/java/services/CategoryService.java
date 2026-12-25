package services;

import entities.Category;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import tools.BusinessException;
import tools.Sql;

/**
 * @author ALPHA
 */
public class CategoryService {

    public void add(Category c) {
        LocalDate today = LocalDate.now();
        c.setId(Sql.insert("INSERT INTO category (category_name, description, create_at, updated_at) VALUES (?, ?, ?, ?)",
                c.getCategoryName(), c.getDescription(), today, today));
    }

    public void update(Category c) {
        Sql.update("UPDATE category SET category_name = ?, description = ?, updated_at = ? WHERE id = ?",
                c.getCategoryName(), c.getDescription(), LocalDate.now(), c.getId());
    }

    public void delete(Category c) {
        if (Sql.count("SELECT COUNT(*) FROM product WHERE category_id = ?", c.getId()) > 0) {
            throw new BusinessException("La catégorie " + c.getCategoryName()
                    + " ne peut pas être supprimée car elle est associée à des produits.");
        }
        Sql.update("DELETE FROM category WHERE id = ?", c.getId());
    }

    public List<Category> getAllCategories() {
        return Sql.query("SELECT * FROM category ORDER BY category_name", CategoryService::toCategory);
    }

    /**
     * True when another category has this name. Pass null as id for a new category.
     */
    public boolean nameTaken(String name, Integer id) {
        return Sql.count("SELECT COUNT(*) FROM category WHERE category_name = ? AND id <> ?",
                name, id == null ? 0 : id) > 0;
    }

    private static Category toCategory(ResultSet row) throws SQLException {
        Category c = new Category(row.getString("category_name"), row.getString("description"));
        c.setId(row.getInt("id"));
        c.setCreateAt(row.getObject("create_at", LocalDate.class));
        c.setUpdatedAt(row.getObject("updated_at", LocalDate.class));
        return c;
    }
}
