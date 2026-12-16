package SpringDB.Project.Service;

import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import SpringDB.Project.Repository.AppUserRepository;
import SpringDB.Project.model.AppUser;

@Service
// Contains application rules for creating, finding, and updating users
public class AppUserService {
    @Autowired
    private AppUserRepository repository;

    public AppUserService(AppUserRepository repository) {
        this.repository = repository;
    }

    // Prevents duplicate usernames or email addresses before saving a user
    public AppUser createAppUser(AppUser user) {
        if (repository.findByUsername(user.getUsername()).isPresent()
            || 
            repository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Username or email already exists!");
        }

        return repository.save(user);
    }

    // Finds a user by database ID or throws when there is no match
    public AppUser getUserById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("User not found!"));
    }

    // Finds a user by username or throws when there is no match
    public AppUser getUserByUsername(String username) {
        return repository.findByUsername(username).orElseThrow(() -> new NoSuchElementException("User not found!"));
    }

    // Saves changes to an existing user while preserving the requested ID
    public AppUser updateAppUser(Integer id, AppUser updatedUser) {
        if (repository.existsById(id)) {
            updatedUser.setId(id);
            return repository.save(updatedUser);
        } else {
            throw new NoSuchElementException("User does not exist!");
        }
    } 
}
