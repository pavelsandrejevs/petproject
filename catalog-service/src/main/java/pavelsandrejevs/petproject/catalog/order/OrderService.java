package pavelsandrejevs.petproject.catalog.order;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pavelsandrejevs.petproject.catalog.product.Product;
import pavelsandrejevs.petproject.catalog.user.User;

import java.util.List;

@Service
@Transactional(readOnly = true)
@Slf4j
public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public Order getOrderById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<Order> getOrdersByUser(User user) {
        return repository.findAllByUserId(user.getId());
    }

    @Transactional
    public Order saveOrder(Product product, User user) {
        return repository.save(new Order(product, user));
    }

}
