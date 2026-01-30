package com.example.eventManagementSystem.services;

import com.example.eventManagementSystem.entities.Event;
import com.example.eventManagementSystem.entities.EventRegistration;
import com.example.eventManagementSystem.entities.User;
import com.example.eventManagementSystem.repositories.EventRegistrationRepository;
import com.example.eventManagementSystem.repositories.EventRepository;
import com.example.eventManagementSystem.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventRegistrationService {

    private final EventRegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public EventRegistrationService(EventRegistrationRepository registrationRepository,
                                    UserRepository userRepository,
                                    EventRepository eventRepository) {
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    // Register user to event
    public void register(String userId, String eventId) {

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));

        Event event = eventRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Event not found"));

        if (registrationRepository.existsByUserAndEvent(user, event)) {
            throw new RuntimeException("User already registered for this event");
        }

        long count = registrationRepository.countByEvent(event);
        if (count >= event.getMaxRegistrations()) {
            throw new RuntimeException("Event is full");
        }

        EventRegistration registration = new EventRegistration();
        registration.setUser(user);
        registration.setEvent(event);
        registration.setRegisteredAt(LocalDateTime.now());

        registrationRepository.save(registration);
    }

    // Cancel registration
    public void cancelRegistration(String userId, String eventId) {

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        Event event = eventRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found"));

        EventRegistration registration = registrationRepository
                .findByUserAndEvent(user, event)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registration not found"));

        registrationRepository.delete(registration);
    }

    // Get events registered by a user
    public List<Event> getEventsRegisteredByUser(String userId) {

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        return registrationRepository.findByUser(user)
                .stream()
                .map(EventRegistration::getEvent)
                .toList();
    }

    // Get users registered for an event
    public List<User> getUsersRegisteredForEvent(String eventId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        return registrationRepository.findByEvent(event)
                .stream()
                .map(EventRegistration::getUser)
                .toList();
    }
}

