package pavelsandrejevs.petproject.catalog.order;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pavelsandrejevs.petproject.catalog.product.Product;
import pavelsandrejevs.petproject.catalog.user.User;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    @Cacheable("orders")
    public Order getOrderById(Long id) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for ID: " + id);
        return repository.findById(id).orElseThrow();
    }

    @Transactional
    @CacheEvict(value = "ordersByUser", key = "#user.id")
    public Order saveOrder(Product product, User user) {
        return repository.save(new Order(product, user));
    }

    @Cacheable(value = "ordersByUser", key = "#user.id")
    public List<Order> getOrdersByUser(User user) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for User ID: " + user.getId());
        return repository.findAllByUserId(user.getId());
    }
}
