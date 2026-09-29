package SpringDB.Project.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import SpringDB.Project.model.Address;

// Provides CRUD operations and customer-based address lookup through Spring Data JPA
public interface AddressRepository extends JpaRepository<Address, Integer> {
    // Spring Data derives a query from the customer's ID property path
    List<Address> findByCustomer_Id(Integer customerId);
}
