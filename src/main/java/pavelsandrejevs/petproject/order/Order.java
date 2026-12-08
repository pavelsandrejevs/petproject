package pavelsandrejevs.petproject.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pavelsandrejevs.petproject.product.Product;
import pavelsandrejevs.petproject.user.User;

import java.io.Serializable;

@Entity
@Table(name = "pp_order")
public class Order implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @Getter
    @Setter
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @Getter
    @Setter
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    @Getter
    @Setter
    private OrderStatus status;

    public Order() {}
    public Order(Product product, User user) {
        this.user = user;
        this.product = product;
        this.status = OrderStatus.PENDING;
    }
    public Order(Product product, User user, OrderStatus status) {
        this.product = product;
        this.user = user;
        this.status = status;
    }

    @Override
    public String toString() {
        // can't trigger loading of LAZY User and Product here
        return "Order{id=" + id + ", status='" + status + "'}";
    }

}
