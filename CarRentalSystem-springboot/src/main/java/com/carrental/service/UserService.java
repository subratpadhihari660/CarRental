package com.carrental.service;

import com.carrental.entity.User;
import com.carrental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registers a new USER account.
     * @return the created User
     * @throws IllegalArgumentException if the email is already registered
     */
    public User registerUser(String fullname, String email, String rawPassword, String address, Integer pincode) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        User user = new User(
                fullname,
                email,
                passwordEncoder.encode(rawPassword),
                address,
                pincode,
                "ROLE_USER"
        );
        return userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
}
