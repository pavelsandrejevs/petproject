package pavelsandrejevs.petproject.catalog.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@Slf4j
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User getUserById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    @Transactional
    public User saveUser(String firstName, String lastName) {
        return repository.save(new User(firstName, lastName));
    }

}
