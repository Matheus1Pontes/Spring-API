package SpringDB.Project.Controller;

import SpringDB.Project.Service.AddressService;
import SpringDB.Project.model.Address;
import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AddressController.class)
public class AddressControllerTest {

    @MockitoBean
    private AddressService service;

    @Autowired
    private MockMvc mockMvc;

    private AppUser customer;

    private final List<Address> address = new ArrayList<>();

    private final List<CleaningRequest> request = new ArrayList<>();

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
                addresses(address).
                request(request).
                build();
    }

    // Finding Address by id

    @Test
    @DisplayName("ShouldFindAddressById")
    void findAddressByIdTest() throws Exception {
        // Given
        when(service.getAddressByCustomerId(customer.getId())).thenReturn(List.of());
        // When and Then
        mockMvc.perform(get("/addresses/customer/{customerId}", customer.getId()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(service).getAddressByCustomerId(customer.getId());
    }

    @Test
    @DisplayName("ShouldFailFindAddressById")
    void findAddressByIdFailTest() throws Exception {
        // Given
        when(service.getAddressByCustomerId(21)).thenThrow(new NoSuchElementException("Customer not found"));
        // When and Then
        mockMvc.perform(get("/addresses/customer/{customerId}", 21))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Customer not found"));
    }

    // -------------------------------------

    // Creating new address

    @Test
    @DisplayName("ShouldCreateAddress")
    void createAddressTest () {

    }

    @Test
    @DisplayName("ShouldFailCreateAddress")
    void createAddressFailTest () {

    }

    // -------------------------------------

    // Updating address

    @Test
    @DisplayName("ShouldUpdateAddress")
    void updateAddressTest () {

    }

    @Test
    @DisplayName("ShouldFailUpdateAddress")
    void updateAddressFailTest () {

    }

    // -------------------------------------

    // Deleting address

    @Test
    @DisplayName("ShouldDeleteAddress")
    void deleteAddressTest () {

    }

    @Test
    @DisplayName("ShouldFailDeleteAddress")
    void deleteAddressFailTest () {

    }

}
