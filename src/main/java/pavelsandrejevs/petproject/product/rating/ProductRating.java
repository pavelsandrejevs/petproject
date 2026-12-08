package pavelsandrejevs.petproject.product.rating;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pavelsandrejevs.petproject.product.Product;
import pavelsandrejevs.petproject.user.User;

@Entity
@Table(
    name = "pp_product_rating",
    uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "user_id"})
)
public class ProductRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @Getter
    @Setter
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @Getter
    @Setter
    private User user;

    @Column(name = "score", nullable = false)
    @Getter
    @Setter
    private Short score;

    protected ProductRating() {}

    public ProductRating(Product product, User user, Short score) {
        this.product = product;
        this.user = user;
        this.score = score;
    }

    @Override
    public String toString() {
        // can't trigger loading of LAZY User and Product here
        return "ProductRating{id=" + id + ", score=" + score + "}";
    }
}
