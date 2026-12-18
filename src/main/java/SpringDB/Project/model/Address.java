package SpringDB.Project.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tab_address")
@NoArgsConstructor
@AllArgsConstructor
@Builder
// JPA entity representing a customer's service address
public class Address {
    // Database-generated primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_address")
    private Integer id;

    // Required link to the customer who owns this address
    @ManyToOne
    @JoinColumn(name = "id_user", nullable = false)
    private AppUser customer;

    // Street portion of the service address
    @Column(length = 50, nullable = false)
    private String street;

    // City portion of the service address
    @Column(length = 50, nullable = false)
    private String city;

    // State or region portion of the service address
    @Column(length = 30, nullable = false)
    private String state;

    // Postal code stored as text to preserve leading zeroes and letters
    @Column(length = 15, nullable = false)
    private String zipCode;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    } 

    public AppUser getCustomer() {
        return customer;
    }

    public void setCustomer(AppUser customer) {
        this.customer = customer;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

}
