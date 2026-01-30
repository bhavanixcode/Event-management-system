package com.example.eventManagementSystem.services;

import com.example.eventManagementSystem.dtos.ApiResponse;
import com.example.eventManagementSystem.entities.Event;
import com.example.eventManagementSystem.entities.User;
import com.example.eventManagementSystem.repositories.EventRegistrationRepository;
import com.example.eventManagementSystem.repositories.EventRepository;
import com.example.eventManagementSystem.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    public EventService(EventRepository eventRepository,
                        UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    // Create Event
    public Event createEvent(String creatorId, Event event) {
        User creator = userRepository.findByUserId(creatorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        event.setCreatedBy(creator);
        return eventRepository.save(event);
    }

    // Get all events
    public List<Event> getAllEvents(String userId) {
        return eventRepository.findByCreatedBy_UserIdNot(userId);
    }

    // Get events created by a user
    public List<Event> getEventsCreatedByUser(String userId) {
        return eventRepository.findByCreatedBy_UserId(userId);
    }

    // Update event details
    public Event updateEvent(String eventId, String userId, Event updatedEvent) {
        Event event = eventRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"event not found"));

        // Optional rule: only creator can update
        if (!event.getCreatedBy().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"You are not allowed to update this event");
        }

        event.setTitle(updatedEvent.getTitle());
        event.setDescription(updatedEvent.getDescription());
        event.setEventDate(updatedEvent.getEventDate());
        event.setMaxRegistrations(updatedEvent.getMaxRegistrations());

        return eventRepository.save(event);
    }

    // Delete event
    @Transactional
    public ResponseEntity<ApiResponse> deleteEvent(String eventId, String userId) {
        Event event = eventRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"event not found"));

        if (!event.getCreatedBy().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"You are not allowed to delete this event");
        }


        eventRegistrationRepository.deleteAllByEvent(event);
        eventRepository.delete(event);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(new ApiResponse("Event deleted successfully"));

    }

    public Optional<Event> getEvent(String eventId) {
        return eventRepository.findByEventId(eventId);
    }
}

