package com.example.eventManagementSystem.controllers;

import com.example.eventManagementSystem.dtos.ApiResponse;
import com.example.eventManagementSystem.entities.Event;
import com.example.eventManagementSystem.security.JwtUtil;
import com.example.eventManagementSystem.services.EventService;
import com.example.eventManagementSystem.services.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/")
public class EventController {

    private final EventService eventService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtService jwtService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping("/create-event")
    public Event createEvent(@RequestBody Event event,
                             @RequestHeader("Authorization") String auth) {
        String userId = jwtService.validateAndGetUserId(auth);
        return eventService.createEvent(userId,event);
    }

    @GetMapping("/get-events")
    public List<Event> getAllEvents(@RequestHeader("Authorization") String auth) {
        String userId = jwtService.validateAndGetUserId(auth);

        return eventService.getAllEvents(userId);
    }

    @GetMapping("/created-by")
    public List<Event> getEventsCreatedByUser(@RequestHeader("Authorization") String auth) {
        String userId = jwtService.validateAndGetUserId(auth);
        return eventService.getEventsCreatedByUser(userId);
    }

    @PutMapping("/{eventId}")
    public Event updateEvent(@RequestHeader("Authorization") String auth,@PathVariable String eventId,
                             @RequestBody Event event) {
        String userId = jwtService.validateAndGetUserId(auth);
        return eventService.updateEvent(eventId, userId,event);
    }

    @DeleteMapping("/delete-event/{eventId}")
    public ResponseEntity<ApiResponse> deleteEvent(@PathVariable String eventId, @RequestHeader("Authorization") String auth) {
        String userId = jwtService.validateAndGetUserId(auth);
        return eventService.deleteEvent(eventId,userId);
    }

    @GetMapping("/{eventId}")
    public Optional<Event> getEvent(@PathVariable String eventId, @RequestHeader("Authorization") String auth) {
        String userId = jwtService.validateAndGetUserId(auth);
        return eventService.getEvent(eventId);
    }


}

