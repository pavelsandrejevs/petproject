package pavelsandrejevs.petproject.catalog.product.category;

import java.util.List;
import java.util.Locale;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductCategoryService {

    private final ProductCategoryRepository repository;

    public ProductCategoryService(ProductCategoryRepository repository) {
        this.repository = repository;
    }

    public List<ProductCategory> findAll() {
        return repository.findAll();
    }

    @Cacheable("productCategories")
    public ProductCategory getById(Long id) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for ID: " + id);
        return repository.findById(id).orElseThrow();
    }

    @Transactional
    public ProductCategory createCategory(String name) {
        String normalizedName = checkAndNormalizeName(name);
        if (repository.existsByNameIgnoreCase(normalizedName)) {
            throw new IllegalArgumentException("Product category already exists: " + normalizedName);
        }
        return repository.save(new ProductCategory(normalizedName));
    }

    @Transactional
    public ProductCategory getOrCreateCategory(String name) {
        String normalizedName = checkAndNormalizeName(name);
        return repository.findByNameIgnoreCase(normalizedName)
                .orElseGet(() -> repository.save(new ProductCategory(normalizedName)));
    }

    @Transactional
    @CacheEvict(value = "productCategories", key = "#id")
    public ProductCategory renameCategory(Long id, String newName) {
        String normalizedName = checkAndNormalizeName(newName);
        ProductCategory category = getById(id);

        if (!category.getName().equalsIgnoreCase(normalizedName)
                && repository.existsByNameIgnoreCase(normalizedName)) {
            throw new IllegalArgumentException("Product category already exists: " + normalizedName);
        }

        category.setName(normalizedName);
        repository.save(category);

        return category;
    }

    @Transactional
    @CacheEvict(value = "productCategories", key = "#id")
    public void deleteCategory(Long id) {
        ProductCategory category = getById(id);
        try {
            repository.delete(category);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException(
                "Cannot delete product category " + id + " because products still reference it", ex);
        }
    }

    private String checkAndNormalizeName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isBlank()) {
            throw new IllegalArgumentException("Product category name must not be null or blank");
        }

        String lower = trimmed.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
