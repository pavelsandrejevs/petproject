package pavelsandrejevs.petproject.product.rating;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pavelsandrejevs.petproject.product.Product;
import pavelsandrejevs.petproject.product.ProductRepository;
import pavelsandrejevs.petproject.user.User;
import pavelsandrejevs.petproject.user.UserRepository;

@Service
@Transactional(readOnly = true)
public class ProductRatingService {

    private final ProductRatingRepository ratingRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductRatingService(
            ProductRatingRepository ratingRepository,
            ProductRepository productRepository,
            UserRepository userRepository)
    {
        this.ratingRepository = ratingRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Cacheable("productRatings")
    public ProductRating getById(Long id) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for ID: " + id);
        return ratingRepository.findById(id).orElseThrow();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "productRatings", allEntries = true),
            @CacheEvict(value = "products", key = "#productId")
    })
    public ProductRating rateProduct(Long productId, Long userId, short score) {
        validateScore(score);

        Product product = productRepository.findById(productId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        ProductRating rating = ratingRepository.findByProductIdAndUserId(productId, userId)
                .map(existing -> {
                    existing.setScore(score);
                    return existing;
                })
                .orElseGet(() -> new ProductRating(product, user, score));

        ProductRating saved = ratingRepository.save(rating);
        ratingRepository.flush();

        product.setAverageRating(recalculateProductRating(product.getId()));
        productRepository.save(product);

        return saved;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "productRatings", allEntries = true),
            @CacheEvict(value = "products", key = "#productId")
    })
    public void deleteRating(Long productId, Long userId) {
        ProductRating rating = ratingRepository.findByProductIdAndUserId(productId, userId).orElseThrow();
        Product product = productRepository.findById(productId).orElseThrow();

        ratingRepository.delete(rating);
        ratingRepository.flush();

        product.setAverageRating(recalculateProductRating(product.getId()));
        productRepository.save(product);
    }

    private BigDecimal recalculateProductRating(Long productId) {
        BigDecimal avg = ratingRepository.findAverageScoreByProductId(productId);
        return (avg == null)
                ? null
                : avg.setScale(2, RoundingMode.HALF_UP);
    }

    private void validateScore(short score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5");
        }
    }
}
