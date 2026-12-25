package entities;

import java.time.LocalDate;
import java.util.Objects;

/**
 * @author ALPHA
 */
public class Category {

    private Integer id;
    private String categoryName;
    private String description;
    private LocalDate createAt;
    private LocalDate updatedAt;

    public Category() {
    }

    public Category(String categoryName, String description) {
        this.categoryName = categoryName;
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDate createAt) {
        this.createAt = createAt;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Two objects are the same category when they have the same id, so that a
    // list can find the category of a product.
    @Override
    public boolean equals(Object other) {
        return other instanceof Category && id != null && id.equals(((Category) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return categoryName;
    }
}
