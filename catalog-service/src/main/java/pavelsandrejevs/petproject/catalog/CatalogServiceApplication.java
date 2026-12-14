package pavelsandrejevs.petproject.catalog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.cache.annotation.EnableCaching;
import pavelsandrejevs.petproject.catalog.order.Order;
import pavelsandrejevs.petproject.catalog.order.OrderService;
import pavelsandrejevs.petproject.catalog.product.Product;
import pavelsandrejevs.petproject.catalog.product.ProductService;
import pavelsandrejevs.petproject.catalog.user.User;
import pavelsandrejevs.petproject.catalog.user.UserService;

import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
@EnableCaching
public class CatalogServiceApplication {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    public static void main(String[] args) {
        SpringApplication.run(CatalogServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner runOnStartup() {
        return args -> {
            System.out.println("Hello from the pet project! Application is running.");

            Product savedProduct = productService.saveProduct("Buddy", BigDecimal.valueOf(10.0));
            System.out.println("1. Product saved to PostgreSQL: " + savedProduct);
            System.out.println("2. First fetch (hits PostgreSQL, stores in Redis):");
            System.out.println("   Result: " + productService.getProductById(savedProduct.getId()));
            System.out.println("3. Second fetch (served straight from Redis cache):");
            System.out.println("   Result: " + productService.getProductById(savedProduct.getId()));

            User savedUser = userService.saveUser("John", "Doe");
            System.out.println("1. User saved to PostgreSQL: " + savedUser);
            System.out.println("2. First fetch (hits PostgreSQL, stores in Redis):");
            System.out.println("   Result: " + userService.getUserById(savedUser.getId()));
            System.out.println("3. Second fetch (served straight from Redis cache):");
            System.out.println("   Result: " + userService.getUserById(savedUser.getId()));

            Order savedOrder = orderService.saveOrder(savedProduct, savedUser);
            System.out.println("1. Order saved to PostgreSQL: " + savedOrder);
            System.out.println("2. First fetch (hits PostgreSQL, stores in Redis):");
            System.out.println("   Result: " + orderService.getOrderById(savedOrder.getId()));
            System.out.println("3. Second fetch (served straight from Redis cache):");
            System.out.println("   Result: " + orderService.getOrderById(savedOrder.getId()));

            List<Order> orders1 = orderService.getOrdersByUser(savedUser);
            for (Order o : orders1) {
                System.out.println("X.1. Order retrieved from PostgreSQL: " + o);
            }

            List<Order> orders2 = orderService.getOrdersByUser(savedUser);
            for (Order o : orders2) {
                System.out.println("X.2. Order retrieved from PostgreSQL: " + o);
            }
        };
    }
}
