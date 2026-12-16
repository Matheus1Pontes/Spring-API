package SpringDB.Project.Service;

import SpringDB.Project.Repository.AddressRepository;
import SpringDB.Project.Repository.AppUserRepository;
import SpringDB.Project.Repository.CleaningRequestRepository;
import SpringDB.Project.model.Address;
import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.Frequency;
import SpringDB.Project.model.enums.RequestStatus;
import SpringDB.Project.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CleaningRequestServiceTest {

    @Mock
    private CleaningRequestRepository requestRepository;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private AddressRepository addressRepository;

    @InjectMocks
    CleaningRequestService service;

    AppUser user;

    Address address;

    CleaningRequest request;

    @BeforeEach
    public void setUp() {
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

        this.request = CleaningRequest.builder()
                .id(3)
                .address(address)
                .frequency(Frequency.WEEKLY)
                .numberOfRooms(1)
                .numberOfBathrooms(1)
                .customerMessage("Nice job!")
                .preferredDate(LocalDate.now().plusDays(5))
                .status(RequestStatus.PENDING)
                .build();
    }

    // Creating cleaning request

    @Test
    @DisplayName("ShouldCreateCleaningRequest")
    void createCleaningRequestTest() {
        // Given
        request.setAddress(null);
        request.setCustomer(null);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findById(address.getId())).thenReturn(Optional.of(address));
        when(requestRepository.save(request)).thenReturn(request);
        // When
        CleaningRequest result = service.createCleaningRequest(user.getId(),  address.getId(), request);
        // Then
        assertSame(request, result);
        assertSame(user, result.getCustomer());
        assertSame(address, result.getAddress());
        verify(requestRepository).save(request);
    }

    @Test
    @DisplayName("ShouldThrowCUSTOMERCleaningRequest")
    void createCleaningRequestCustomerExceptionTest() {
        // Given
        when(userRepository.findById(user.getId())).thenReturn(Optional.empty());
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.createCleaningRequest(user.getId(),  address.getId(), request));
        assertEquals("Customer does not exist!", ex.getMessage());
    }

    @Test
    @DisplayName("ShouldThrowADDRESSCleaningRequest")
    void createCleaningRequestAddressExceptionTest() {
        // Given
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findById(address.getId())).thenReturn(Optional.empty());
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.createCleaningRequest(user.getId(),  address.getId(), request));
        assertEquals("Address does not exist!", ex.getMessage());
    }

    @Test
    @DisplayName("ShouldThrowMISMATCHCleaningRequest")
    void createCleaningRequestMismatchExceptionTest() {
        // Given
        address.setCustomer(AppUser.builder().id(5).build()); // different customer
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findById(address.getId())).thenReturn(Optional.of(address));
        // When and Then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.createCleaningRequest(user.getId(), address.getId(), request));
        assertEquals("This address does not belong to this customer!", ex.getMessage());
    }

    // -------------------------------------

    // Getting cleaning request by user

    @Test
    @DisplayName("ShouldGetCleaningRequestByUser")
    void getCleaningRequestByUserTest() {
        // Given
        when(requestRepository.findByCustomer_Id(user.getId())).thenReturn(List.of(request));
        // When
        List<CleaningRequest> result = service.getCleaningRequestByUser(user.getId());
        // Then
        assertEquals(1, result.size());
        assertSame(request, result.getFirst());
    }

    // -------------------------------------

    // Getting ALL cleaning requests

    @Test
    @DisplayName("ShouldGet_ALL_CleaningRequests")
    void getAllCleaningRequestsTest() {
        // Given
        when(requestRepository.findAll()).thenReturn(List.of(request));
        // When
        List<CleaningRequest> result = service.getAllCleaningRequests();
        // Then
        assertEquals(1, result.size());
        assertSame(request, result.getFirst());
    }

    // -------------------------------------

    // Updating request status

    @Test
    @DisplayName("ShouldUpdateRequestStatus")
    void updateRequestStatusTest() {
        // Given
        request.setStatus(RequestStatus.PENDING);
        when(requestRepository.findById(request.getId())).thenReturn(Optional.of(request));
        when(requestRepository.save(request)).thenReturn(request);
        // When
        CleaningRequest result = service.updateRequestStatus(request.getId(), RequestStatus.CONFIRMED);
        // Then
        assertSame(request, result);
        assertEquals(RequestStatus.CONFIRMED, result.getStatus());
        verify(requestRepository).save(request);
    }

    @Test
    @DisplayName("ShouldThrowUpdateRequestStatus")
    void updateRequestStatusExceptionTest() {
        // Given
        when(requestRepository.findById(request.getId())).thenReturn(Optional.empty());
        // When and Then
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.updateRequestStatus(request.getId(), RequestStatus.PENDING));
        assertEquals("This request does not exist!", ex.getMessage());
    }

    // -------------------------------------

    // Cancelling cleaning request

    @Test
    @DisplayName("ShouldCancelCleaningRequest")
    void cancelCleaningRequestTest() {
        // Given
        when(requestRepository.findById(request.getId())).thenReturn(Optional.of(request));
        when(requestRepository.save(request)).thenReturn(request);
        // When
        CleaningRequest result = service.cancelCleaningRequest(request.getId());
        // Then
        assertSame(request, result);
        assertEquals(RequestStatus.CANCELLED, result.getStatus());
        verify(requestRepository).save(request);
    }

    // -------------------------------------

}
