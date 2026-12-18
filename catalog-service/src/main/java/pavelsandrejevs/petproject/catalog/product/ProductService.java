package pavelsandrejevs.petproject.catalog.product;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
@Slf4j
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Product saveProduct(String name, BigDecimal price) {
        return repository.save(new Product(name, price));
    }

    public Product getProductById(Long id) {
        return repository.findById(id).orElseThrow();
    }
}
