package pavelsandrejevs.petproject.rating;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(
    name = "pp_product_rating",
    uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "user_id"})
)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProductRating implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Column(name = "product_id", nullable = false)
    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private Long productId;

    @Column(name = "user_id", nullable = false)
    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private Long userId;

    @Column(name = "score", nullable = false)
    @Getter
    @Setter
    private Short score;

    protected ProductRating() {}
    public ProductRating(Long productId, Long userId, Short score) {
        this.productId = productId;
        this.userId = userId;
        this.score = score;
    }

    @Override
    public String toString() {
        return "ProductRating{id=" + id + ", userId=" + userId + ", productId=" + productId + ", score=" + score + "}";
    }
}
