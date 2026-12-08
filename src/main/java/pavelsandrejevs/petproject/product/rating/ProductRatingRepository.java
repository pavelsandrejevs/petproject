package pavelsandrejevs.petproject.product.rating;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRatingRepository extends JpaRepository<ProductRating, Long> {

    Optional<ProductRating> findByProductIdAndUserId(Long productId, Long userId);

    boolean existsByProductIdAndUserId(Long productId, Long userId);

    @Query("SELECT AVG(r.score) FROM ProductRating r WHERE r.product.id = :productId")
    BigDecimal findAverageScoreByProductId(@Param("productId") Long productId);

    @Query("SELECT DISTINCT r.product.id FROM ProductRating r WHERE r.user.id = :userId")
    List<Long> findDistinctProductIdsByUserId(@Param("userId") Long userId);

    void deleteAllByUserId(Long userId);
}
