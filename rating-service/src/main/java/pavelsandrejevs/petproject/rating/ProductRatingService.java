package pavelsandrejevs.petproject.rating;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;
import pavelsandrejevs.petproject.rating.messaging.ProductRatingUpdatedEvent;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(readOnly = true)
@Slf4j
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

    public ProductRating getById(Long id) {
        return ratingRepository.findById(id).orElseThrow();
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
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

        computeAverageAndSendEvent(productId);

        return rating;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void deleteRating(Long productId, Long userId) {
        ProductRating rating = ratingRepository.findByProductIdAndUserId(productId, userId)
                .orElseThrow();
        ratingRepository.delete(rating);
        ratingRepository.flush();

        computeAverageAndSendEvent(productId);
    }

    private void computeAverageAndSendEvent(Long productId) {
        ProductRatingRepository.Aggregate agg = ratingRepository.findAggregateByProductId(productId);

        long count = agg.getCount();
        BigDecimal average = (count == 0 || agg.getAverage() == null)
            ? null
            : agg.getAverage().setScale(2, RoundingMode.HALF_UP);

        ProductRatingUpdatedEvent event = new ProductRatingUpdatedEvent(
                UUID.randomUUID(),
                productId,
                average,
                count,
                Instant.now()
        );
        publishAfterCommit(event);
    }

    private void validateScore(short score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5");
        }
    }

    private void publishAfterCommit(ProductRatingUpdatedEvent event) {
        String message = objectMapper.writeValueAsString(event);

        log.info("Producer sending the event: ");
        log.info("event: {}", event);
        log.info("message: {}", message);

        Runnable sendTask = () -> {
            kafkaTemplate.send(topicName, event.productId().toString(), message)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to send rating event", ex);
                        } else {
                            log.info("Sent rating event");
                        }
                    });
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

}
