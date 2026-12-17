package SpringDB.Project.Repository;

import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.enums.Role;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("Test")
public class AppUserRepositoryTest {

    @Autowired
    EntityManager entityManager;

    @Autowired
    AppUserRepository repository;

    private AppUser customer;

    @BeforeEach
    void setup() {
        customer = AppUser.builder()
                .username("JohnD")
                .password("12345")
                .firstName("John")
                .lastName("Doe")
                .email("JohnD@gmail.com")
                .phoneNumber("123-456-7890")
                .role(Role.CUSTOMER)
                .hasPet(true)
                .createdAt(LocalDateTime.now().minusMonths(5))
                .build();

        entityManager.persist(customer);
    }

    @Test
    @DisplayName("ShouldFindByUsername")
    void findByUsernameTest() {
        Optional<AppUser> results = repository.findByUsername(customer.getUsername());

        assertEquals(customer.getUsername(), results.get().getUsername());
    }

    @Test
    @DisplayName("ShouldFailFindByUsername")
    void findByUsernameFailTest() {
        Optional<AppUser> results = repository.findByUsername("Mikael");

        assertEquals(Optional.empty(), results);
    }

    // -------------------------------------------

    @Test
    @DisplayName("ShouldFindByEmail")
    void findByEmailTest() {
        Optional<AppUser> results = repository.findByEmail(customer.getEmail());

        assertEquals(customer.getEmail(), results.get().getEmail());
    }

    @Test
    @DisplayName("ShouldFailFindByEmail")
    void findByEmailFailTest() {
        Optional<AppUser> results = repository.findByEmail("JoshP@gmail.com");

        assertEquals(Optional.empty(), results);
    }

}
