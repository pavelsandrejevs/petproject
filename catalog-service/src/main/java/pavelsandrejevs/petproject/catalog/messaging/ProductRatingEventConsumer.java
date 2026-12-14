package pavelsandrejevs.petproject.catalog.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pavelsandrejevs.petproject.catalog.product.ProductRepository;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Service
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
    public void onRatingUpdated(String message) throws Exception {
        ProductRatingUpdatedEvent event = objectMapper.readValue(message, ProductRatingUpdatedEvent.class);

        if (processedEventRepository.existsById(event.eventId())) {
            return; // Duplicate event: safe no-op
        }

        productRepository.findById(event.productId()).ifPresent(product -> {
            product.setAverageRating(event.averageRating());
            productRepository.save(product);
        });

        processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
    }

}
