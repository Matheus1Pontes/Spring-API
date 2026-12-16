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
import java.util.NoSuchElementException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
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
    @DisplayName("ShouldCreateAppUser")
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
        when(repository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        // When and Then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.createAppUser(user));
        assertEquals("Username or email already exists!", ex.getMessage());
    }

    // -------------------------------------

    // Getting User by ID

    @Test
    @DisplayName("ShouldGetUserById")
    void getUserByIdTest() {
        // Given
        when(repository.findById(user.getId())).thenReturn(Optional.of(user));
        // When
        AppUser result = service.getUserById(user.getId());
        // Then
        assertSame(user, result);
    }

    @Test
    @DisplayName("ShouldThrowGetUserById")
    void getUserByIdExceptionTest() {
        // Given
        when(repository.findById(user.getId())).thenReturn(Optional.empty());
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.getUserById(user.getId()));
        assertEquals("User not found!", ex.getMessage());
    }

    // -------------------------------------

    // Getting User by Username

    @Test
    @DisplayName("ShouldGetUserByUsername")
    void getUserByUsernameTest() {
        // Given
        when(repository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        // When
        AppUser result = service.getUserByUsername(user.getUsername());
        // Then
        assertSame(user, result);
    }

    @Test
    @DisplayName("ShouldThrowGetUserByUsername")
    void getUserByUsernameExceptionTest() {
        // Given
        when(repository.findByUsername(user.getUsername())).thenReturn(Optional.empty());
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.getUserByUsername(user.getUsername()));
        assertEquals("User not found!", ex.getMessage());
    }

    // -------------------------------------

    // Updating App User

    @Test
    @DisplayName("ShouldUpdateAppUser")
    void updateAppUserTest() {
        // Given
        when(repository.existsById(2)).thenReturn(true);
        when(repository.save(user)).thenReturn(user);
        // When
        AppUser result = service.updateAppUser(2, user);
        // Then
        assertSame(user, result);
        assertEquals(2, result.getId());
        verify(repository).save(user);
    }

    @Test
    @DisplayName("ShouldThrowUpdateAppUser")
    void updateAppUserExceptionTest() {
        // Given
        when(repository.existsById(2)).thenReturn(false);
        // When
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.updateAppUser(2, user));
        // Then
        assertEquals("User does not exist!", ex.getMessage());
    }

    // -------------------------------------

}
