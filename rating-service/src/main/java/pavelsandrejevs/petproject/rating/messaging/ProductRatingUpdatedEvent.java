package pavelsandrejevs.petproject.rating.messaging;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductRatingUpdatedEvent(
    UUID eventId,
    Long productId,
    BigDecimal averageRating,
    long ratingCount,
    Instant occurredAt
)
{}
