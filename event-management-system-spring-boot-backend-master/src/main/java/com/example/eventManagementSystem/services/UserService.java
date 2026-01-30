package com.example.eventManagementSystem.services;


import com.example.eventManagementSystem.dtos.ChangePasswordRequest;
import com.example.eventManagementSystem.dtos.LoginResponse;
import com.example.eventManagementSystem.dtos.RegisteredEventResponse;
import com.example.eventManagementSystem.entities.User;
import com.example.eventManagementSystem.repositories.EventRegistrationRepository;
import com.example.eventManagementSystem.repositories.EventRepository;
import com.example.eventManagementSystem.repositories.UserRepository;
import com.example.eventManagementSystem.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(User userRequest) {
        System.out.println("email:"+userRequest.getEmail());
        if (userRepository.findByEmail(userRequest.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User already exists"
            );
        }

        User user = new User();
        user.setName(userRequest.getName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));

        userRepository.save(user);
    }


    public LoginResponse login(String email, String rawPassword) {
        System.out.println("email:"+email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong password");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getName());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getName());

        return response;
    }


    public void changePassword(String userId,ChangePasswordRequest changePasswordRequest) {

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(String userId) {

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        System.out.println("User:"+userId);

        eventRegistrationRepository.deleteALlByUser(user);
        eventRepository.deleteAllByCreatedBy_UserId(user.getUserId());
        userRepository.deleteByUserId(userId);
    }

    public List<RegisteredEventResponse> getEventsRegisteredByUser(String userId) {

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return eventRegistrationRepository.findByUser(user)
                .stream()
                .map(reg -> {
                    RegisteredEventResponse dto = new RegisteredEventResponse();
                    dto.setEventId(reg.getEvent().getEventId());
                    dto.setTitle(reg.getEvent().getTitle());
                    dto.setEventDate(reg.getEvent().getEventDate());
                    dto.setRegisteredAt(reg.getRegisteredAt());
                    return dto;
                })
                .toList();
    }

}

