package SpringDB.Project.Service;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import SpringDB.Project.Repository.AddressRepository;
import SpringDB.Project.Repository.AppUserRepository;
import SpringDB.Project.Repository.CleaningRequestRepository;
import SpringDB.Project.model.Address;
import SpringDB.Project.model.AppUser;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.RequestStatus;

@Service
// Applies business rules for creating and changing cleaning requests
public class CleaningRequestService {
    @Autowired
    private CleaningRequestRepository requestRepository;
    @Autowired
    private final AppUserRepository userRepository;
    @Autowired
    private final AddressRepository addressRepository;

    public CleaningRequestService(CleaningRequestRepository requestRepository, AppUserRepository userRepository, AddressRepository addressRepository) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
    }

    // Verifies both records and ensures the selected address belongs to the customer
    public CleaningRequest createCleaningRequest(Integer customerId, Integer addressId, CleaningRequest request) {
        AppUser customer = userRepository.findById(customerId).orElseThrow(() -> new NoSuchElementException("Customer does not exist!"));

        Address address = addressRepository.findById(addressId).orElseThrow(() -> new NoSuchElementException("Address does not exist!"));

        if (!address.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("This address does not belong to this customer!");
        }

        request.setCustomer(customer);
        request.setAddress(address);

        return requestRepository.save(request);
    }

    // Returns requests associated with the specified customer
    public List<CleaningRequest> getCleaningRequestByUser(Integer customerId) {
        return requestRepository.findByCustomer_Id(customerId);
    }

    // Admin use only
    // Returns every request in the database for administrative workflows
    public List<CleaningRequest> getAllCleaningRequests() {
        return requestRepository.findAll();
    }

    // Changes and saves the status of an existing request
    public CleaningRequest updateRequestStatus(Integer requestId, RequestStatus status) {
        CleaningRequest request = requestRepository.findById(requestId).orElseThrow(() -> new NoSuchElementException("This request does not exist in our database!"));

        request.setStatus(status);

        return requestRepository.save(request);
    }

    // Uses the standard status update operation to cancel the request
    public CleaningRequest cancelCleaningRequest(Integer requestId) {
        return updateRequestStatus(requestId, RequestStatus.CANCELLED);
    }

}
