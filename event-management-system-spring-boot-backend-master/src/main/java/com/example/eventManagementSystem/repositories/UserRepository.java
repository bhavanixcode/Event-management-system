package com.example.eventManagementSystem.repositories;

import com.example.eventManagementSystem.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,String> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUserId(String userId);
    Boolean existsByUserId(String userId);
    void deleteByUserId(String userId);
}
