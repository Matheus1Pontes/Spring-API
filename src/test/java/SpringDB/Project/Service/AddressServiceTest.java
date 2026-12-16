package SpringDB.Project.Service;

import SpringDB.Project.Repository.AddressRepository;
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

@ExtendWith(MockitoExtension .class)
public class AddressServiceTest {

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private AddressService service;

    AppUser user;

    Address address;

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

        this.address = Address.builder()
                .id(2)
                .customer(user)
                .street("123 Main St")
                .city("New York City")
                .state("NY")
                .zipCode("12345")
                .build();
    }

    // Adding new address to customer

    @Test
    @DisplayName("ShouldAddAddressToCustomer")
    void addAddressToCustomerTest() {
        // Given
        address.setCustomer(null);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.save(address)).thenReturn(address);
        // When
        Address result = service.addAddressToCustomer(user.getId(), address);
        // Then
        assertSame(address, result);
        assertSame(user, address.getCustomer());
        verify(addressRepository).save(address);
    }

    @Test
    @DisplayName("ShouldThrowAddAddressToCustomer")
    void addAddressToCustomerExceptionTest() {
        // Given
        when(userRepository.findById(user.getId())).thenReturn(Optional.empty());
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.addAddressToCustomer(user.getId(), address));
        assertEquals("That customer does not exist!", ex.getMessage());
    }

    // -------------------------------------

    // Getting addresses by customer id

    @Test
    @DisplayName("ShouldGetAddressByCustomerId")
    void getAddressByCustomerIdTest() {
        // Given
        when(addressRepository.findByCustomer_Id(user.getId())).thenReturn(List.of(address));
        // When
        List<Address> result = service.getAddressByCustomerId(user.getId());
        // Then
        assertEquals(1, result.size());
        assertSame(address, result.getFirst());
    }

    // -------------------------------------

    // Updating customer address

    @Test
    @DisplayName("ShouldUpdateAddress")
    void updateAddressTest() {
        // Given
        when(addressRepository.existsById(address.getId())).thenReturn(true);
        when(addressRepository.save(address)).thenReturn(address);
        // When
        Address result = service.updateAddress(address.getId(), address);
        // Then
        assertSame(address, result);
        assertEquals(address.getId(), result.getId());
        verify(addressRepository).save(address);
    }

    @Test
    @DisplayName("ShouldThrowUpdateAddress")
    void updateAddressExceptionTest() {
        // Given
        when(addressRepository.existsById(address.getId())).thenReturn(false);
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.updateAddress(address.getId(), address));
        assertEquals("This address does not exist!", ex.getMessage());
    }

    // -------------------------------------

    // Deleting customer address

    @Test
    @DisplayName("ShouldDeleteAddress")
    void deleteAddressTest() {
        // Given
        when(addressRepository.existsById(address.getId())).thenReturn(true);
        // When
        service.deleteAddress(address.getId());
        // Then
        verify(addressRepository).deleteById(address.getId());
    }

    @Test
    @DisplayName("ShouldThrowDeleteAddress")
    void deleteAddressExceptionTest() {
        // Given
        when(addressRepository.existsById(address.getId())).thenReturn(false);
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.deleteAddress(address.getId()));
        assertEquals("This address does not exist!", ex.getMessage());
    }

    // -------------------------------------

}
