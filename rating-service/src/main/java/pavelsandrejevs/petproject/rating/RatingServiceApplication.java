package pavelsandrejevs.petproject.rating;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
//@EnableCaching
@Slf4j
public class RatingServiceApplication {

    @Autowired
    private ProductRatingService ratingService;

    public static void main(String[] args) {
        SpringApplication.run(RatingServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner runOnStartup() {
        return args -> {
            log.info("Hello from the Rating Service! Application is running.");

            ProductRating rating = ratingService.rateProduct(Long.valueOf(1L), Long.valueOf(1L), (short)5);

            log.info("Rating saved to PostgreSQL: {}", rating);

        };
    }
}
