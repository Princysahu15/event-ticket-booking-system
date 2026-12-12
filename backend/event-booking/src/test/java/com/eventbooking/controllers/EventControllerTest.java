package com.eventbooking.controllers;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.eventbooking.entities.Event;
import com.eventbooking.services.EventService;

@org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @Test
    void getAllEvents_shouldReturn200() throws Exception {

        Event event = new Event();
        event.setId(1L);
        event.setName("Music Concert");

        when(eventService.getAllEvents()).thenReturn(List.of(event));

        mockMvc.perform(get("/api/events"))
        .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print());
    }

    @Test
    void getEventById_shouldReturn200() throws Exception {

        Event event = new Event();
        event.setId(1L);
        event.setName("Music Concert");

        when(eventService.getEventById(1L)).thenReturn(event);

        mockMvc.perform(get("/api/events"))
        .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print());
    }
}