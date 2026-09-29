package SpringDB.Project.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import SpringDB.Project.model.CleaningRequest;
import SpringDB.Project.model.enums.RequestStatus;

// Provides standard CRUD methods and request-specific lookup methods
public interface CleaningRequestRepository extends JpaRepository<CleaningRequest, Integer> {
    // Finds requests with the given workflow status
    List<CleaningRequest> findByStatus(RequestStatus status);

    // Finds requests associated with the specified customer's ID
    List<CleaningRequest> findByCustomer_Id(Integer customerId);
}
