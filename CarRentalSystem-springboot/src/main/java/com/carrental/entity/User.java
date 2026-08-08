package com.carrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 64)
    private String fullname;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true, length = 64)
    private String email;

    /** BCrypt-hashed password. Never store plaintext (the original app did). */
    @NotBlank
    @Column(nullable = false)
    private String password;

    @Column(length = 128)
    private String address;

    private Integer pincode;

    /** ROLE_USER or ROLE_ADMIN */
    @Column(nullable = false, length = 20)
    private String role = "ROLE_USER";

    private boolean enabled = true;

    public User(String fullname, String email, String password, String address, Integer pincode, String role) {
        this.fullname = fullname;
        this.email = email;
        this.password = password;
        this.address = address;
        this.pincode = pincode;
        this.role = role;
        this.enabled = true;
    }
}
