package pavelsandrejevs.petproject.rating;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;
import pavelsandrejevs.petproject.rating.messaging.ProductRatingUpdatedEvent;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(readOnly = true)
public class ProductRatingService {

    private final ProductRatingRepository ratingRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topicName;

    public ProductRatingService(
            ProductRatingRepository ratingRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.topics.product-rating-updated}") String topicName)
    {
        this.ratingRepository = ratingRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topicName = topicName;
    }

    @Cacheable("productRatings")
    public ProductRating getById(Long id) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for ID: " + id);
        return ratingRepository.findById(id).orElseThrow();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "productRatings", allEntries = true),
    })
    public ProductRating rateProduct(Long productId, Long userId, short score) {
        validateScore(score);

        ProductRating rating = ratingRepository.findByProductIdAndUserId(productId, userId)
                .orElseGet(() -> {
                    ProductRating created = new ProductRating();
                    created.setProductId(productId);
                    created.setUserId(userId);
                    return created;
                });

        rating.setScore(score);
        ratingRepository.save(rating);
        ratingRepository.flush();

        long count = ratingRepository.countByProductId(productId);
        BigDecimal average = (count == 0)
            ? null
            : ratingRepository.averageScoreByProductId(productId)
                    .setScale(2, RoundingMode.HALF_UP);

        ProductRatingUpdatedEvent event = new ProductRatingUpdatedEvent(
            UUID.randomUUID(),
            productId,
            average,
            count,
            Instant.now()
        );
        publishAfterCommit(event);

        return rating;
    }

    private void validateScore(short score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5");
        }
    }

    private void publishAfterCommit(ProductRatingUpdatedEvent event) {
        Runnable sendTask = () -> {
            try {
                String json = objectMapper.writeValueAsString(event);
                kafkaTemplate.send(topicName, event.productId().toString(), json);
            } catch (Exception ex) {
                throw new RuntimeException("Failed to serialize or send rating event", ex);
            }
        };

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendTask.run();
                }
            });
        } else {
            sendTask.run();
        }
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "productRatings", allEntries = true),
    })
    public void deleteRating(Long productId, Long userId) {
        ProductRating rating = ratingRepository.findByProductIdAndUserId(productId, userId)
                .orElseThrow();
        ratingRepository.delete(rating);
    }

}
