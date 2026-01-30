package com.example.eventManagementSystem.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;


@Service
public class JwtUtil {


    private final SecretKey accessKey;

    private final long accessTtlSec;

    public JwtUtil(
            @Value("${secret}") @NotNull String accessSecret,
            @Value("${expiration}") long accessTtlSec
    ) {
        this.accessKey = Keys.hmacShaKeyFor(accessSecret.getBytes(StandardCharsets.UTF_8));
        this.accessTtlSec = accessTtlSec;
    }



    public String generateToken(String userId, String name) {
        Duration expiry =  Duration.ofDays(1);
        return Jwts.builder()
                .subject(userId)
                .claim("name", name)
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(expiry.toSeconds())))
                .signWith(accessKey)
                .compact();
    }

    public String validateToken(String token) {
        return Jwts.parser()
                .verifyWith(accessKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }


}
