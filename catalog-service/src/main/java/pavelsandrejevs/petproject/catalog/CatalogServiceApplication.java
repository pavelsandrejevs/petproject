package pavelsandrejevs.petproject.catalog;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import pavelsandrejevs.petproject.catalog.order.OrderService;
import pavelsandrejevs.petproject.catalog.product.Product;
import pavelsandrejevs.petproject.catalog.product.ProductService;
import pavelsandrejevs.petproject.catalog.user.UserService;

import java.math.BigDecimal;

@SpringBootApplication
//@EnableCaching
@Slf4j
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
            log.info("Hello from the pet project! Application is running.");

            Product savedProduct = productService.saveProduct("Buddy", BigDecimal.valueOf(10.0));
            log.info("Product saved to PostgreSQL: {}", savedProduct);
            log.info("Product fetched from PostgreSQL: {}", productService.getProductById(savedProduct.getId()));

        };
    }
}
