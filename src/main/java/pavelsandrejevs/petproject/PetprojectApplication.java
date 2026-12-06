package pavelsandrejevs.petproject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class PetprojectApplication {

    @Autowired
    private PetService petService;

    public static void main(String[] args) {
        SpringApplication.run(PetprojectApplication.class, args);
    }

    @Bean
    public CommandLineRunner runOnStartup() {
        return args -> {
            System.out.println("Hello from Petproject! Application is running.");

            Pet saved = petService.savePet("Buddy");
            System.out.println("1. Saved to PostgreSQL: " + saved);

            System.out.println("2. First fetch (hits PostgreSQL, stores in Redis):");
            System.out.println("   Result: " + petService.getPetById(saved.getId()));

            System.out.println("3. Second fetch (served straight from Redis cache):");
            System.out.println("   Result: " + petService.getPetById(saved.getId()));

        };
    }
}
