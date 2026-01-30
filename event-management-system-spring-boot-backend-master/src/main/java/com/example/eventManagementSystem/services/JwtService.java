package com.example.eventManagementSystem.services;

import com.example.eventManagementSystem.security.JwtUtil;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class JwtService {

    @Autowired
    private JwtUtil jwtUtil;

    public String validateAndGetUserId(String authHeader) {
        System.out.println("auth "+authHeader);
        if (authHeader == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Missing or invalid Authorization header"
            );
        }

        try {
//            String token = authHeader.substring(7);
            return jwtUtil.validateToken(authHeader);

        } catch (JwtException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );
        }
    }
}
