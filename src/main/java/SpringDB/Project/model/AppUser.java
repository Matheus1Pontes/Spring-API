package SpringDB.Project.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import SpringDB.Project.model.enums.Role;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tab_user")
@NoArgsConstructor
@AllArgsConstructor
@Builder
// JPA entity representing an application user and their related records
public class AppUser {
    // Database-generated primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Integer id;

    // Unique sign-in name for this account
    @Column(length = 25, nullable = false, unique = true)
    private String username;

    // Password value stored in the password_hash database column
    @Column(name = "password_hash", length = 100, nullable = false)
    private String password;

    @Column(length = 20, nullable = false)
    private String firstName;

    @Column(length = 20, nullable = false)
    private String lastName;

    @Column(length = 50, nullable = false, unique = true)
    private String email;

    @Column(length = 20, nullable = false)
    private String phoneNumber;

    // User's assigned application role, stored by enum name
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Indicates whether the customer has a pet at the service location
    @Column(nullable = false)
    private boolean hasPet;

    // Timestamp filled automatically when this entity is first saved
    @Column(nullable = false, updatable = false)
    LocalDateTime createdAt;

    // Addresses are persisted and removed along with their owning customer
    @Builder.Default
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Address> addresses = new ArrayList<>();

    // Cleaning requests are persisted and removed along with their customer
    @Builder.Default
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    List<CleaningRequest> request = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    } 

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean getHasPet() {
        return hasPet;
    }

    public void setHasPet(boolean hasPet) {
        this.hasPet = hasPet;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Supplies the creation timestamp before the entity is first inserted
    @PrePersist
    protected void setCreatedAt() {
        createdAt = LocalDateTime.now();
    }

    public List<Address> getAddress() {
        return addresses;
    }

    public void setAddress(List<Address> addresses) {
        this.addresses = addresses;
    }

    public List<CleaningRequest> getCleaningRequest() {
        return request;
    }

    public void setCleaningRequest(List<CleaningRequest> request) {
        this.request = request;
    }

}
