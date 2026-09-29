package SpringDB.Project.Repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import SpringDB.Project.model.AppUser;

// Provides CRUD operations and unique-field lookups for users
public interface AppUserRepository extends JpaRepository<AppUser, Integer> {
    // Returns an empty Optional when no user has this username
    Optional<AppUser> findByUsername(String username);

    // Returns an empty Optional when no user has this email address
    Optional<AppUser> findByEmail(String email);
}
