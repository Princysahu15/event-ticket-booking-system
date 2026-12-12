
package com.eventbooking.services;

import org.springframework.stereotype.Service;

import com.eventbooking.entities.Role;
import com.eventbooking.entities.User;
import com.eventbooking.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User registerUser(User user) {

        // Check whether email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Hash the password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Assign default USER role
        user.setRole(Role.USER);

        // Save user in database
        return userRepository.save(user);
    }
}
