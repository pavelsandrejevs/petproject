package pavelsandrejevs.petproject.catalog.user;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public User saveUser(String firstName, String lastName) {
        return repository.save(new User(firstName, lastName));
    }

    @Cacheable("users")
    public User getUserById(Long id) {
        System.out.println("--> Cache MISS! Querying PostgreSQL for ID: " + id);
        return repository.findById(id).orElseThrow();
    }
}
