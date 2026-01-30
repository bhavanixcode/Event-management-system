package com.example.eventManagementSystem.controllers;

import com.example.eventManagementSystem.dtos.ApiResponse;
import com.example.eventManagementSystem.dtos.ChangePasswordRequest;
import com.example.eventManagementSystem.dtos.RegisteredEventResponse;
import com.example.eventManagementSystem.repositories.EventRegistrationRepository;
import com.example.eventManagementSystem.repositories.EventRepository;
import com.example.eventManagementSystem.services.JwtService;
import com.example.eventManagementSystem.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/")
public class UserController {

    private final UserService userService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private JwtService jwtService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @DeleteMapping("/delete-account")
    public ResponseEntity<ApiResponse> deleteUser(@RequestHeader("Authorization") String auth) {
        String userId = jwtService.validateAndGetUserId(auth);

        userService.deleteUser(userId);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(new ApiResponse("Account deleted successfully"));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@RequestHeader("Authorization") String auth,@RequestBody ChangePasswordRequest changePasswordRequest){
        String userId = jwtService.validateAndGetUserId(auth);
        userService.changePassword(userId,changePasswordRequest);
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(new ApiResponse("Password changed successfully"));
    }

    @GetMapping("/registered-events")
    public List<RegisteredEventResponse> getEventsRegisteredByUser(@RequestHeader("Authorization") String auth) {
        String userId = jwtService.validateAndGetUserId(auth);
        return userService.getEventsRegisteredByUser(userId);
    }

}
