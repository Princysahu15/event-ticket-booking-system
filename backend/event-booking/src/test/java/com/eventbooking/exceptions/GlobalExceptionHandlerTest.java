
package com.eventbooking.exceptions;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import com.eventbooking.configs.SecurityConfig;
import com.eventbooking.configs.PasswordConfig;
import com.eventbooking.controllers.EventController;
import com.eventbooking.services.EventService;
import com.eventbooking.services.JwtService;
import com.eventbooking.services.CustomUserDetailsService;

@WebMvcTest(EventController.class)
@Import({SecurityConfig.class, PasswordConfig.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void shouldReturnFriendlyMessageWhenEventIsNotFound() throws Exception {

        when(eventService.getEventById(1L))
                .thenThrow(new IllegalArgumentException("Event not found with id: 1"));

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Event not found with id: 1"));
    }
}
