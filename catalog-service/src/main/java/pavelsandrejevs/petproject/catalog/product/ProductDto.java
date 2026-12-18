package pavelsandrejevs.petproject.catalog.product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductDto(
        Long id,
        String name,
        BigDecimal price,
        String description,
        BigDecimal averageRating,
        Instant ratingUpdatedAt,
        Long categoryId
) {
    public static ProductDto from(Product p) {
        return new ProductDto(
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getDescription(),
                p.getAverageRating(),
                p.getRatingUpdatedAt(),
                p.getCategory() != null ? p.getCategory().getId() : null
        );
    }
}
