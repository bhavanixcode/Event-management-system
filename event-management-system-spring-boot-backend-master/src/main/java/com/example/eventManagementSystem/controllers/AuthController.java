package com.example.eventManagementSystem.controllers;


import com.example.eventManagementSystem.dtos.ApiResponse;
import com.example.eventManagementSystem.dtos.LoginRequest;
import com.example.eventManagementSystem.dtos.LoginResponse;
import com.example.eventManagementSystem.entities.User;
import com.example.eventManagementSystem.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth/")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody User user) {
        System.out.println(user.getName()+" "+ user.getEmail()+" "+user.getPassword());
        userService.register(user);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse("User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        System.out.println(loginRequest.getEmail()+" "+loginRequest.getPassword());
        LoginResponse response =
                userService.login(loginRequest.getEmail(), loginRequest.getPassword());
        return ResponseEntity.ok(response);
    }
}
