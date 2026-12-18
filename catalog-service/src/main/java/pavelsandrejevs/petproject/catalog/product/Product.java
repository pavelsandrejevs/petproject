package pavelsandrejevs.petproject.catalog.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pavelsandrejevs.petproject.catalog.product.category.ProductCategory;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "pp_product")
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Column(nullable = false)
    @Getter
    @Setter
    private String name;

    @Column(name = "price", precision = 12, scale = 2, nullable = false)
    @Getter
    @Setter
    private BigDecimal price;

    @Column(name = "description", length = 1000, nullable = true)
    @Getter
    @Setter
    private String description;

    @Column(name = "average_rating", precision = 3, scale = 2, nullable = true) // 1.00 to 5.00
    @Getter
    @Setter
    private BigDecimal averageRating;

    @Column(name = "rating_updated_at", nullable = true)
    @Getter
    @Setter
    private Instant ratingUpdatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "category_id", nullable = true)
    @Getter
    @Setter
    private ProductCategory category;

    public Product() {}
    public Product(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    @Override
    public String toString() {
        // can't trigger loading of LAZY ProductCategory here
        return "Product{id=" + id + ", name=" + name + ", price=" + price + "}";
    }

}
