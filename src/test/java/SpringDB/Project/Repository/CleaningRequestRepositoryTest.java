package SpringDB.Project.Repository;

import SpringDB.Project.model.Address;
import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.Frequency;
import SpringDB.Project.model.enums.RequestStatus;
import SpringDB.Project.model.enums.Role;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("Test")
public class CleaningRequestRepositoryTest {

    @Autowired
    EntityManager entityManager;

    @Autowired
    CleaningRequestRepository repository;

    private CleaningRequest request;

    private AppUser customer;

    private Address address;

    @BeforeEach
    public void setup() {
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

        request = CleaningRequest.builder()
                .customer(customer)
                .address(address)
                .frequency(Frequency.WEEKLY)
                .numberOfRooms(4)
                .numberOfBathrooms(2)
                .preferredDate(LocalDate.now().plusDays(23))
                .status(RequestStatus.PENDING)
                .build();

        entityManager.persist(request);
    }

    @Test
    @DisplayName("ShouldFindByStatus")
    void findByStatusTest() {
        List<CleaningRequest> result = repository.findByStatus(RequestStatus.PENDING);

        assertEquals(RequestStatus.PENDING, result.getFirst().getStatus());
    }

    @Test
    @DisplayName("ShouldFailFindByStatus")
    void findByStatusFailTest() {
        List<CleaningRequest> result = repository.findByStatus(RequestStatus.PENDING);

        assertNotSame(RequestStatus.CONFIRMED, result.getFirst().getStatus());
    }

    // -------------------------------------------

    @Test
    @DisplayName("ShouldFindByCustomerId")
    void findByCustomer_IdTest() {
        List<CleaningRequest> result = repository.findByCustomer_Id(customer.getId());

        assertEquals(customer.getId(), result.getFirst().getCustomer().getId());
    }

    @Test
    @DisplayName("ShouldFailFindByCustomerId")
    void findByCustomer_IdFailTest() {
        List<CleaningRequest> result = repository.findByCustomer_Id(55);

        assertTrue(result.isEmpty());
    }

}
