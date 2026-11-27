package com.example.ticketapp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class AppUser {
    public enum Role {
        ADMIN, VIEWER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String username;
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
    private Boolean active = true;

    public boolean isActive() {
        return !Boolean.FALSE.equals(active);
    }

    public void setActive(boolean v) {
        active = v;
    }

    public void setRole(Role v) {
        role = v;
    }

    public void setPasswordHash(String v) {
        passwordHash = v;
    }

    protected AppUser() {
    }

    public AppUser(String username, String passwordHash, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }
}
