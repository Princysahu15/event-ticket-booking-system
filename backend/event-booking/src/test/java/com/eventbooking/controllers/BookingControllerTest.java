
package com.eventbooking.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.eventbooking.configs.SecurityConfig;
import com.eventbooking.configs.PasswordConfig;
import com.eventbooking.services.BookingService;
import com.eventbooking.services.CustomUserDetailsService;
import com.eventbooking.services.JwtService;
import com.eventbooking.repositories.UserRepository;

@WebMvcTest(BookingController.class)
@Import({SecurityConfig.class, PasswordConfig.class})
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void normalUserShouldNotAccessAllBookings() throws Exception {

        mockMvc.perform(get("/api/bookings/admin/all"))
                .andExpect(status().isForbidden());
    }
    
    
    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void adminShouldBeAbleToAccessAllBookings() throws Exception {

        mockMvc.perform(get("/api/bookings/admin/all"))
                .andExpect(status().isOk());
    }
}
