package SpringDB.Project.Controller;

import SpringDB.Project.Service.AppUserService;
import SpringDB.Project.model.Address;
import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import tools.jackson.databind.json.JsonMapper;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppUserController.class)
public class AppUserControllerTest {

    @MockitoBean
    private AppUserService service;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private AppUser customer;

    AppUser updatedCustomer;

    private final List<Address> addresses = new ArrayList<>();

    private final List<CleaningRequest> requests = new ArrayList<>();

    @BeforeEach
    void setUp() {
        customer = AppUser.builder()
                .id(1).
                username("Josh Peck").
                password("12345").
                firstName("Josh").
                lastName("Peck").
                email("JoshP@gmail.com").
                phoneNumber("123-456-7890").
                role(Role.CUSTOMER).
                hasPet(false).
                createdAt(LocalDateTime.now()).
                addresses(addresses).
                request(requests).
                build();

        updatedCustomer = AppUser.builder()
                .id(1).
                username("Josh Peck").
                password("09876").
                firstName("Josh").
                lastName("Peck").
                email("JoshP@gmail.com").
                phoneNumber("729-456-7890").
                role(Role.CUSTOMER).
                hasPet(true).
                createdAt(LocalDateTime.now()).
                addresses(addresses).
                request(requests)
                .build();
    }

    // Finding user by id

    @Test
    @DisplayName("ShouldFindUserById")
    void findUserByIdTest() throws Exception {
        // Given
        when(service.getUserById(customer.getId())).thenReturn(customer);
        // When and Then
        mockMvc.perform(get("/users/{id}", customer.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));

        verify(service).getUserById(customer.getId());
    }

    @Test
    @DisplayName("ShouldFailToFindUserById")
    void findUserByIdFailTest() throws Exception {
        // Given
        when(service.getUserById(10)).thenThrow(new NoSuchElementException("Customer not found"));
        // When and Then
        mockMvc.perform(get("/users/10"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Customer not found"));
    }

    // ------------------------------------------

    // Creating new user

    @Test
    @DisplayName("ShouldCreateNewUser")
    void createUserTest() throws Exception {
        // Given
        when(service.createAppUser(any(AppUser.class))).thenReturn(customer);
        // When and Then
        mockMvc.perform(post("/users")
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(customer)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(customer.getId()));

        verify(service).createAppUser(any(AppUser.class));
    }

    @Test
    @DisplayName("ShouldFailToCreateNewUser")
    void createUserFailTest() throws Exception {
        // Given
        when(service.createAppUser(any(AppUser.class))).thenThrow(new IllegalArgumentException("Username or email already exists"));
        // When and Then
        mockMvc.perform(post("/users")
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(customer)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string("Username or email already exists"));
    }

    // ------------------------------------------

    // Finding user by username

    @Test
    @DisplayName("ShouldFindUserByUsername")
    void findUserByUsernameTest() throws Exception {
        // Given
        when(service.getUserByUsername(customer.getUsername())).thenReturn(customer);
        // When and Then
        mockMvc.perform(get("/users/username/{username}", customer.getUsername()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));

        verify(service).getUserByUsername(customer.getUsername());
    }

    @Test
    @DisplayName("ShouldFailToFindUserByUsername")
    void findUserByUsernameFailTest() throws Exception {
        // Given
        when(service.getUserByUsername(customer.getUsername())).thenThrow(new NoSuchElementException("Username not found"));
        // When and Then
        mockMvc.perform(get("/users/username/{username}", customer.getUsername()))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Username not found"));
    }

    // ------------------------------------------

    // Updating user

    @Test
    @DisplayName("ShouldUpdateUser")
    void updateUserTest() throws Exception {
        // Given
        when(service.updateAppUser(eq(customer.getId()), any(AppUser.class))).thenReturn(updatedCustomer);
        // When and Then
        mockMvc.perform(put("/users/{id}",  customer.getId())
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(updatedCustomer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(updatedCustomer.getId()));

        verify(service).updateAppUser(eq(customer.getId()), any(AppUser.class));
    }

    @Test
    @DisplayName("ShouldFailToUpdateUser")
    void updateUserFailTest() throws Exception {
        // Given
        when(service.updateAppUser(eq(34), any(AppUser.class))).thenThrow(new NoSuchElementException("User not found"));
        // When and Then
        mockMvc.perform(put("/users/34")
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(updatedCustomer)))
        .andExpect(status().isNotFound())
        .andExpect(content().string("User not found"));
    }

    // ------------------------------------------
}
