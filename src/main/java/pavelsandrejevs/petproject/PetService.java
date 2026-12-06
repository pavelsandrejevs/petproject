package pavelsandrejevs.petproject;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class PetService {

    private final PetRepository repository;

    public PetService(PetRepository repository) {
        this.repository = repository;
    }

    public Pet savePet(String name) {
        return repository.save(new Pet(name));
    }

    @Cacheable("pets")
    public Pet getPetById(Long id) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for ID: " + id);
        return repository.findById(id).orElseThrow();
    }
}