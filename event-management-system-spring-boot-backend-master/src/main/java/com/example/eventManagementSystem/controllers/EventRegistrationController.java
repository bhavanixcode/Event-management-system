package com.example.eventManagementSystem.controllers;

import com.example.eventManagementSystem.dtos.ApiResponse;
import com.example.eventManagementSystem.entities.Event;
import com.example.eventManagementSystem.services.EventRegistrationService;
import com.example.eventManagementSystem.services.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events/{eventId}")
public class EventRegistrationController {

    private final EventRegistrationService registrationService;
    private final JwtService jwtService;

    public EventRegistrationController(EventRegistrationService registrationService,
                                       JwtService jwtService) {
        this.registrationService = registrationService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerToEvent(
            @RequestHeader("Authorization") String auth,
            @PathVariable String eventId) {

        String userId = jwtService.validateAndGetUserId(auth);
        registrationService.register(userId, eventId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse("Registered to event successfully"));
    }

    @DeleteMapping("/cancel-registration")
    public ResponseEntity<ApiResponse> cancelRegistration(
            @RequestHeader("Authorization") String auth,
            @PathVariable String eventId) {

        String userId = jwtService.validateAndGetUserId(auth);
        registrationService.cancelRegistration(userId, eventId);

        return ResponseEntity.ok(
                new ApiResponse("Registration cancelled successfully"));
    }
}
