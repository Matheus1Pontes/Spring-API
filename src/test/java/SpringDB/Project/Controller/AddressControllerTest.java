package SpringDB.Project.Controller;

import SpringDB.Project.Service.AddressService;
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

@WebMvcTest(AddressController.class)
public class AddressControllerTest {

    @MockitoBean
    private AddressService service;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private AppUser customer;

    private Address address;

    Address updatedAddress;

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

        address = Address.builder()
                .id(2)
                .customer(customer)
                .street("123 Main Street")
                .city("Boston")
                .state("MA")
                .zipCode("01801")
                .build();

        updatedAddress = Address.builder()
                .id(2)
                .customer(customer)
                .street("WhereAreWe Street")
                .city("Boston")
                .state("MA")
                .zipCode("01841")
                .build();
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
    void createAddressTest () throws Exception {
        // Given
        when(service.addAddressToCustomer(eq(customer.getId()), any(Address.class))).thenReturn(address);
        // When and Then
        mockMvc.perform(post("/addresses/customer/{customerId}", customer.getId())
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                                .content(jsonMapper.writeValueAsString(address)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(address.getId()));

        verify(service).addAddressToCustomer(eq(customer.getId()), any(Address.class));
    }

    @Test
    @DisplayName("ShouldFailCreateAddress")
    void createAddressFailTest () throws Exception {
        // Given
        when(service.addAddressToCustomer(eq(customer.getId()), any(Address.class))).thenThrow(new NoSuchElementException("Customer not found"));
        // When and Then
        mockMvc.perform(post("/addresses/customer/{customerId}", customer.getId())
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(address)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Customer not found"));
    }

    // -------------------------------------

    // Updating address

    @Test
    @DisplayName("ShouldUpdateAddress")
    void updateAddressTest () throws Exception {
        // Given
        when(service.updateAddress(eq(address.getId()), any(Address.class))).thenReturn(updatedAddress);
        // When and Then
        mockMvc.perform(put("/addresses/{addressId}", updatedAddress.getId())
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(updatedAddress)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(updatedAddress.getId()))
                .andExpect(jsonPath("$.street").value(updatedAddress.getStreet()))
                .andExpect(jsonPath("$.zipCode").value(updatedAddress.getZipCode()));

        verify(service).updateAddress(eq(updatedAddress.getId()), any(Address.class));
    }

    @Test
    @DisplayName("ShouldFailUpdateAddress")
    void updateAddressFailTest () throws Exception {
        // Given
        when(service.updateAddress(eq(address.getId()), any(Address.class))).thenThrow(new NoSuchElementException("Address not found"));
        // When and Then
        mockMvc.perform(put("/addresses/{addressId}", updatedAddress.getId())
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(updatedAddress)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Address not found"));
    }

    // -------------------------------------

    // Deleting address

    @Test
    @DisplayName("ShouldDeleteAddress")
    void deleteAddressTest () throws Exception {
        // Given, When and Then
        mockMvc.perform(delete("/addresses/{addressId}", address.getId()))
                .andExpect(status().isNoContent());

        verify(service).deleteAddress(address.getId());
    }

    @Test
    @DisplayName("ShouldFailDeleteAddress")
    void deleteAddressFailTest () throws Exception {
        // Given, When and Then
        doThrow(new  NoSuchElementException("Address not found")).when(service).deleteAddress(90);
        mockMvc.perform(delete("/addresses/90"))
                .andExpect(status().isNotFound());

        verify(service).deleteAddress(90);

    }

}
