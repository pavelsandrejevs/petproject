package pavelsandrejevs.petproject.rating;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRatingRepository extends JpaRepository<ProductRating, Long> {

    Optional<ProductRating> findByProductIdAndUserId(Long productId, Long userId);

    boolean existsByProductIdAndUserId(Long productId, Long userId);

    long countByProductId(Long productId);

    @Query("SELECT AVG(r.score) FROM ProductRating r WHERE r.productId = :productId")
    BigDecimal averageScoreByProductId(@Param("productId") Long productId);

    @Query("SELECT DISTINCT r.productId FROM ProductRating r WHERE r.userId = :userId")
    List<Long> findDistinctProductIdsByUserId(@Param("userId") Long userId);

    void deleteAllByUserId(Long userId);

    interface Aggregate {
        long getCount();
        BigDecimal getAverage();
    }

    @Query("""
        SELECT COUNT(r) AS count, AVG(r.score) AS average
        FROM ProductRating r
        WHERE r.productId = :productId
        """)
    Aggregate findAggregateByProductId(@Param("productId") Long productId);
}
