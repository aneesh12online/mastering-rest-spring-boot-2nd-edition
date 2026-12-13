package com.aneesh.rest.secure;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    /** BCrypt hash, never the clear-text password. */
    @Column(nullable = false)
    private String passwordHash;

    /** Comma-separated roles without the ROLE_ prefix, e.g. "USER,ADMIN". */
    @Column(nullable = false)
    private String roles;

    protected AppUser() {
    }

    public AppUser(String username, String passwordHash, String roles) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.roles = roles;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRoles() { return roles; }
}
