
package com.eventbooking.controllers;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.eventbooking.entities.User;
import com.eventbooking.services.UserService;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void registerUser_shouldReturn201() throws Exception {

        User user = new User();
        user.setId(1L);
        user.setName("Princy");
        user.setEmail("princy@example.com");

        when(userService.registerUser(any(User.class)))
                .thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content("""
                    {
                        "name": "Princy",
                        "email": "princy@example.com",
                        "password": "password123"
                    }
                    """))
                .andExpect(status().isCreated());
    }
}
