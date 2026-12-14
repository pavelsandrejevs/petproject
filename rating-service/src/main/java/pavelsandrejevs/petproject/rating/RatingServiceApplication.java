package pavelsandrejevs.petproject.rating;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableCaching
public class RatingServiceApplication {

    @Autowired
    private ProductRatingService ratingService;

    public static void main(String[] args) {
        SpringApplication.run(RatingServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner runOnStartup() {
        return args -> {
            System.out.println("Hello from the Rating Service! Application is running.");

            ProductRating savedRating = ratingService.rateProduct(Long.valueOf(1L), Long.valueOf(1L), (short)5);
            System.out.println("1. Rating saved to PostgreSQL: " + savedRating);
            System.out.println("2. First fetch (hits PostgreSQL, stores in Redis):");
            System.out.println("   Result: " + ratingService.getById(savedRating.getId()));
            System.out.println("3. Second fetch (served straight from Redis cache):");
            System.out.println("   Result: " + ratingService.getById(savedRating.getId()));

        };
    }
}
