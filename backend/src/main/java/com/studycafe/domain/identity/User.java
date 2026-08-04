package com.studycafe.domain.identity;

import com.studycafe.domain.shared.BaseAggregate;
import com.studycafe.exception.BusinessRuleViolationException;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "app_user")
public class User extends BaseAggregate {
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false, unique = true)
    private String phone;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_role", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role_id")
    private Set<Long> roleIds = new HashSet<>();

    protected User() {
    }

    public User(String email, String phone, String passwordHash) {
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        status = UserStatus.ACTIVE;
        createdAt = LocalDateTime.now();
    }

    public void lock() {
        status = UserStatus.LOCKED;
    }

    public void unlock() {
        status = UserStatus.ACTIVE;
    }

    public void ensureActive() {
        if (status == UserStatus.LOCKED)
            throw new BusinessRuleViolationException("Locked user cannot perform this operation");
    }

    public void setPasswordHash(String value) {
        passwordHash = value;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Set<Long> getRoleIds() {
        return Collections.unmodifiableSet(roleIds);
    }
}
