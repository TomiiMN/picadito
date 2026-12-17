package com.tomasmendez.picadito.club;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "clubs")
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long ownerId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String cityNormalized;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected Club() {
    }

    public Club(Long ownerId, String name, String address, String city, String phone) {
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.city = city;
        this.cityNormalized = SearchText.normalize(city);
        this.phone = phone;
        this.active = true;
    }

    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    String getCityNormalized() { return cityNormalized; }
    public String getPhone() { return phone; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(String name, String address, String city, String phone) {
        this.name = name;
        this.address = address;
        this.city = city;
        this.cityNormalized = SearchText.normalize(city);
        this.phone = phone;
    }

    public boolean isOwnedBy(Long userId) {
        return ownerId.equals(userId);
    }
}
