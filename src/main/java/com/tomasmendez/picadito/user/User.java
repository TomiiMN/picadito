package com.tomasmendez.picadito.user;

import java.time.Instant;

import com.tomasmendez.picadito.shared.exception.ConflictException;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String fullName;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    private OwnerStatus ownerStatus;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    public User(String email, String passwordHash, String fullName, String phone, Role role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.ownerStatus = role == Role.OWNER ? OwnerStatus.PENDING : null;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public Role getRole() { return role; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public OwnerStatus getOwnerStatus() { return ownerStatus; }

    public void approveOwner() {
        ensurePendingOwner();
        this.ownerStatus = OwnerStatus.APPROVED;
    }

    public void rejectOwner() {
        ensurePendingOwner();
        this.ownerStatus = OwnerStatus.REJECTED;
    }

    public boolean isApprovedOwner() {
        return role == Role.OWNER && ownerStatus == OwnerStatus.APPROVED;
    }

    private void ensurePendingOwner() {
        if (role != Role.OWNER || ownerStatus != OwnerStatus.PENDING) {
            throw new ConflictException(ErrorCode.OWNER_NOT_PENDING,
                    "Only pending owners can be approved or rejected");
        }
    }
}
