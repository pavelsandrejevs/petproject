package pavelsandrejevs.petproject.catalog.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pavelsandrejevs.petproject.catalog.product.Product;
import pavelsandrejevs.petproject.catalog.product.ProductRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
@Slf4j
public class ProductRatingEventConsumer {

    private final ProductRepository productRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    public ProductRatingEventConsumer(
            ProductRepository productRepository,
            ProcessedEventRepository processedEventRepository,
            ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topics.product-rating-updated}")
    @Transactional
    public void onRatingUpdated(String message) {
        ProductRatingUpdatedEvent event;
        try {
            event = objectMapper.readValue(message, ProductRatingUpdatedEvent.class);
        } catch (JacksonException ex) {
            log.error("Unparseable message: {}", message, ex);
            throw new IllegalArgumentException("Invalid rating event JSON", ex);
        }

        log.info("Consumer received the event: ");
        log.info("message: {}", message);
        log.info("event: {}", event);

        if (event.eventId() == null || event.productId() == null || event.occurredAt() == null) {
            throw new IllegalArgumentException("Missing required fields in rating event: " + event);
        }

        Product product = productRepository.findById(event.productId())
                .orElseThrow(() -> new IllegalStateException("Product not found: " + event.productId()));

        int inserted = processedEventRepository.insertIfNotExists(event.eventId(), Instant.now());
        if (inserted == 0) {
            log.debug("Skipping duplicate rating event eventId={}", event.eventId());
            return;
        }

        if (product.getRatingUpdatedAt() != null
                && event.occurredAt().isBefore(product.getRatingUpdatedAt())) {
            log.info("Ignoring out-of-order rating event eventId={}, occurredAt={}, current={}",
                    event.eventId(), event.occurredAt(), product.getRatingUpdatedAt());
            return;
        }

        product.setAverageRating(event.averageRating());
        product.setRatingUpdatedAt(event.occurredAt());
        productRepository.save(product);
    }

}
