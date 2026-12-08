package pavelsandrejevs.petproject;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Product saveProduct(String name, BigDecimal price) {
        return repository.save(new Product(name, price));
    }

    @Cacheable("products")
    public Product getProductById(Long id) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for ID: " + id);
        return repository.findById(id).orElseThrow();
    }
}
