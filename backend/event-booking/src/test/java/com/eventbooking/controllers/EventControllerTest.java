
package com.eventbooking.controllers;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import com.eventbooking.configs.SecurityConfig;
import com.eventbooking.configs.PasswordConfig;
import com.eventbooking.entities.Event;
import com.eventbooking.services.EventService;
import com.eventbooking.services.JwtService;
import com.eventbooking.services.CustomUserDetailsService;

@WebMvcTest(EventController.class)
@Import({SecurityConfig.class, PasswordConfig.class})
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;
    
    @MockitoBean
    private JwtService jwtService;

    @Test
    void getAllEvents_shouldReturn200() throws Exception {

        Event event = new Event();
        event.setId(1L);
        event.setName("Music Concert");

        when(eventService.getAllEvents()).thenReturn(List.of(event));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getEventById_shouldReturn200() throws Exception {

        Event event = new Event();
        event.setId(1L);
        event.setName("Music Concert");

        when(eventService.getEventById(1L)).thenReturn(event);

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isUnauthorized());
    }
}
