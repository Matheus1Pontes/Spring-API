package SpringDB.Project.Controller;

import SpringDB.Project.Service.CleaningRequestService;
import SpringDB.Project.model.Address;
import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.Frequency;
import SpringDB.Project.model.enums.RequestStatus;
import SpringDB.Project.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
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

@WebMvcTest(CleaningRequestController.class)
public class CleaningRequestControllerTest {

    @MockitoBean
    private CleaningRequestService service;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private AppUser customer;

    private Address address;

    CleaningRequest request;

    private final List<Address> addresses = new ArrayList<>();

    private final List<CleaningRequest> requests = new ArrayList<>();

    @BeforeEach
    public void setup() {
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
                .zipCode("01901")
                .build();

        request = CleaningRequest.builder()
                .id(3)
                .customer(customer)
                .address(address)
                .frequency(Frequency.MONTHLY)
                .numberOfRooms(4)
                .numberOfBathrooms(3)
                .customerMessage("Wonderful!")
                .preferredDate(LocalDate.now().plusDays(10))
                .status(RequestStatus.PENDING)
                .build();
    }

    // Finding request by customer id

    @Test
    @DisplayName("ShouldFindRequestByCustomerId")
    void findRequestByCustomerIdTest() throws Exception {
        // Given
        when(service.getCleaningRequestByUser(customer.getId())).thenReturn(requests);
        // When and Then
        mockMvc.perform(get("/cleaning-requests/customer/{customerId}", customer.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));

        verify(service).getCleaningRequestByUser(customer.getId());
    }

    @Test
    @DisplayName("ShouldFailToFindRequestByCustomerId")
    void findRequestByCustomerIdFailTest() throws Exception {
        // Given
        when(service.getCleaningRequestByUser(63)).thenThrow(new NoSuchElementException("User not found"));
        // When and Then
        mockMvc.perform(get("/cleaning-requests/customer/63"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found"));
    }

    // ------------------------------------------

    // Creating request

    @Test
    @DisplayName("ShouldCreateRequest")
    void createRequestTest() throws Exception {
        // Given
        when(service.createCleaningRequest(eq(customer.getId()), eq(address.getId()), any(CleaningRequest.class))).thenReturn(request);
        // When and Then
        mockMvc.perform(post("/cleaning-requests/customer/{customerId}/address/{addressId}", customer.getId(), address.getId())
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(request.getId()));

        verify(service).createCleaningRequest(eq(customer.getId()), eq(address.getId()), any(CleaningRequest.class));
    }

    @Test
    @DisplayName("ShouldFailToCreateRequest")
    void createRequestFailTest() throws Exception {
        // Given
        when(service.createCleaningRequest(eq(90), eq(100),
                any(CleaningRequest.class))).thenThrow(new IllegalArgumentException("Request already exists"));
        // When and Then
        mockMvc.perform(post("/cleaning-requests/customer/90/address/100")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string("Request already exists"));
    }

    // ------------------------------------------

    // Finding all requests

    @Test
    @DisplayName("ShouldFind_ALL_Requests")
    void findAllRequestsTest() throws Exception {
        // Given
        when(service.getAllCleaningRequests()).thenReturn(requests);
        // When and Then
        mockMvc.perform(get("/cleaning-requests"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));

        verify(service).getAllCleaningRequests();
    }

    @Test
    @DisplayName("ShouldFailToFind_ALL_Requests")
    void findAllRequestsFailTest() throws Exception {
        // Given
        when(service.getAllCleaningRequests()).thenThrow(new NoSuchElementException("Requests not found"));
        // When and Then
        mockMvc.perform(get("/cleaning-requests"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Requests not found"));
    }

    // ------------------------------------------

    // Updating request status

    @Test
    @DisplayName("ShouldUpdateStatus")
    void updateStatusTest() throws Exception {
        // Given
        when(service.updateRequestStatus(eq(request.getId()), eq(RequestStatus.PENDING))).thenReturn(request);
        // When and Then
        mockMvc.perform(patch("/cleaning-requests/{requestId}/status/{status}", request.getId(), RequestStatus.PENDING)
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(request.getId()));

        verify(service).updateRequestStatus(eq(request.getId()), eq(RequestStatus.PENDING));
    }

    @Test
    @DisplayName("ShouldFailToUpdateStatus")
    void updateStatusFailTest() throws Exception {
        // Given
        when(service.updateRequestStatus(eq(81), eq(RequestStatus.COMPLETED))).thenThrow(new NoSuchElementException("Requests not found"));
        // When and Then
        mockMvc.perform(patch("/cleaning-requests/{requestId}/status/{status}", 81, RequestStatus.COMPLETED)
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Requests not found"));
    }

    // ------------------------------------------

    // Canceling request

    @Test
    @DisplayName("ShouldCancelRequest")
    void cancelRequestTest() throws Exception {
        // Given
        when(service.cancelCleaningRequest(request.getId())).thenReturn(request);
        // When and Then
        mockMvc.perform(patch("/cleaning-requests/{requestId}/cancel", request.getId())
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(request.getId()));

        verify(service).cancelCleaningRequest(request.getId());
    }

    @Test
    @DisplayName("ShouldFailToCancelRequest")
    void cancelRequestFailTest() throws Exception {
        // Given
        when(service.cancelCleaningRequest(543)).thenThrow(new NoSuchElementException("Requests not found"));
        // When and Then
        mockMvc.perform(patch("/cleaning-requests/543/cancel")
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Requests not found"));
    }

    // ------------------------------------------
}
