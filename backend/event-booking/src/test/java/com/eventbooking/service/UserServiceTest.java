
package com.eventbooking.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.eventbooking.entities.User;
import com.eventbooking.repositories.UserRepository;
import com.eventbooking.services.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_shouldRegisterSuccessfully() {

        User user = new User();
        user.setName("Princy");
        user.setEmail("princy@example.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail("princy@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.registerUser(user);

        assertNotNull(savedUser);
        assertEquals("princy@example.com", savedUser.getEmail());
        assertEquals("hashedPassword", savedUser.getPassword());
        assertEquals("USER", savedUser.getRole().name());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_shouldRejectDuplicateEmail() {

        User user = new User();
        user.setName("Princy");
        user.setEmail("princy@example.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail("princy@example.com"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(user));

        verify(userRepository, never()).save(any(User.class));
    }
}
