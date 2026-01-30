package com.example.eventManagementSystem.repositories;

import com.example.eventManagementSystem.entities.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, String> {
    List<Event> findByCreatedBy_UserId(String userId);
    List<Event> findByCreatedBy_UserIdNot(String userId);
    Optional<Event> findByEventId(String eventId);

    void deleteAllByCreatedBy_UserId(String userId);
}

