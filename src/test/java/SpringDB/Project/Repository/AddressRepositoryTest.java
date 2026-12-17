package SpringDB.Project.Repository;

import SpringDB.Project.model.Address;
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
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("Test")
public class AddressRepositoryTest {

    @Autowired
    EntityManager entityManager;

    @Autowired
    AddressRepository repository;

    private AppUser customer;

    private Address address;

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

        address = Address.builder()
                .customer(customer)
                .street("123 Main Street")
                .city("Detroit")
                .state("IL")
                .zipCode("12345")
                .build();

        entityManager.persist(address);
    }

    @Test
    @DisplayName("ShouldFindCustomerById")
    void findByCustomer_IdTest() {

        List<Address> results = repository.findByCustomer_Id(customer.getId());

        assertEquals(1, results.size());
        assertEquals(address.getId(), results.getFirst().getId());

    }

    @Test
    @DisplayName("ShouldFailFindCustomerById")
    void findByCustomer_IdFailTest() {
        List<Address> results = repository.findByCustomer_Id(60);

        assertEquals(0, results.size());
        assertTrue(results.isEmpty());
    }

}
