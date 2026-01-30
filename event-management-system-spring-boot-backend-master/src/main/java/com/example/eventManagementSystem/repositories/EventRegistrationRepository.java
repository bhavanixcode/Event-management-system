package com.example.eventManagementSystem.repositories;

import com.example.eventManagementSystem.entities.Event;
import com.example.eventManagementSystem.entities.EventRegistration;
import com.example.eventManagementSystem.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventRegistrationRepository
        extends JpaRepository<EventRegistration, String> {

    boolean existsByUserAndEvent(User user, Event event);

    Optional<EventRegistration> findByUserAndEvent(User user, Event event);

    long countByEvent(Event event);

    List<EventRegistration> findByUser(User user);

    List<EventRegistration> findByEvent(Event event);

    void deleteALlByUser(User user);

    void deleteAllByEvent(Event event);
}

