package ma.inpt.registry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(length = 24)
    private String id;

    @Column(length = 5, nullable = false)
    private String title = "";

    @Column(length = 50, nullable = false)
    private String firstName;

    @Column(length = 50, nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 100)
    private String organization;

    private LocalDate dateOfBirth;

    @Column(nullable = false, updatable = false)
    private Instant registerDate;

    /** Derniere modification (Devoir 3 : en-tete Last-Modified et requetes conditionnelles). */
    private Instant updatedAt;

    @Column(length = 50)
    private String phone;

    @Column(length = 500)
    private String picture;

    @Embedded
    private Location location;

    /** id et registerDate sont generes automatiquement a l'insertion. */
    @PrePersist
    void onCreate() {
        if (id == null) {
            id = Ids.newId();
        }
        if (registerDate == null) {
            registerDate = Ids.now();
        }
        updatedAt = registerDate;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Ids.now();
    }

    /** Marque la ressource comme modifiee (aussi quand seule une collection, comme les tags, change). */
    public void touch() {
        updatedAt = Ids.now();
    }

    /** Date de derniere modification (la date de creation pour les lignes plus anciennes). */
    public Instant getLastModified() {
        return updatedAt == null ? registerDate : updatedAt;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public Instant getRegisterDate() { return registerDate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPicture() { return picture; }
    public void setPicture(String picture) { this.picture = picture; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
}
