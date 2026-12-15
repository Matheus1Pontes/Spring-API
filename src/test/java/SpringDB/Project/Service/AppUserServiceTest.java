package SpringDB.Project.Service;

import SpringDB.Project.Repository.AppUserRepository;
import SpringDB.Project.model.Address;
import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AppUserServiceTest {

    @Mock
    private AppUserRepository repository;

    @InjectMocks
    private AppUserService service;

    private AppUser user;

    @BeforeEach
    void setUp() {

        List<Address> addresses = new ArrayList<>();
        List<CleaningRequest> cleaningRequests = new ArrayList<>();

        this.user = AppUser.builder()
                .id(1)
                .username("JohnD")
                .password("12345")
                .firstName("John")
                .lastName("Doe")
                .email("JohnDoe@gmail.com")
                .phoneNumber("123-456-7890")
                .role(Role.CUSTOMER)
                .hasPet(true)
                .createdAt(LocalDateTime.now().minusMonths(11))
                .addresses(addresses)
                .request(cleaningRequests)
                .build();
    }

    // Creating App User

    @Test
    @DisplayName("ShouldCreateAppUserSuccessfully")
    void createAppUserTest() {
        // Given
        when(repository.save(user)).thenReturn(user);
        // When
        AppUser result = service.createAppUser(user);
        // Then
        assertSame(user, result);
    }

    @Test
    @DisplayName("ShouldThrowCreateAppUser")
    void createAppUserExceptionTest() {
        // Given

        // When

        // Then
    }

    // -------------------------------------

    // Getting User by ID

    @Test
    @DisplayName("ShouldGetUserByIdSuccessfully")
    void getUserByIdTest() {
        // Given

        // When

        // Then
    }

    @Test
    @DisplayName("ShouldThrowGetUserById")
    void getUserByIdExceptionTest() {
        // Given

        // When

        // Then
    }

    // -------------------------------------

    // Getting User by Username

    @Test
    @DisplayName("ShouldGetUserByUsernameSuccessfully")
    void getUserByUsernameTest() {
        // Given

        // When

        // Then
    }

    @Test
    @DisplayName("ShouldThrowGetUserByUsername")
    void getUserByUsernameExceptionTest() {
        // Given

        // When

        // Then
    }

    // -------------------------------------

    // Updating App User

    @Test
    @DisplayName("ShouldUpdateAppUserSuccessfully")
    void updateAppUserTest() {
        // Given

        // When

        // Then
    }

    @Test
    @DisplayName("ShouldThrowUpdateAppUser")
    void updateAppUserExceptionTest() {
        // Given

        // When

        // Then
    }

    // -------------------------------------

}
