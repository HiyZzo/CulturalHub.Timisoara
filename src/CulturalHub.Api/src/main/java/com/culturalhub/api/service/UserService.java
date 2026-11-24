package com.culturalhub.api.service;

import com.culturalhub.api.exception.ResourceNotFoundException;
import com.culturalhub.api.model.Event;
import com.culturalhub.api.model.User;
import com.culturalhub.api.repository.EventRepository;
import com.culturalhub.api.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public UserService(UserRepository userRepository, EventRepository eventRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    public Set<String> toggleSavedEvent(User currentUser, String eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Evenimentul cu ID-ul " + eventId + " nu există.");
        }

        Set<String> savedIds = currentUser.getSavedEventIds();

        if (savedIds.contains(eventId)) {
            savedIds.remove(eventId);
        } else {
            savedIds.add(eventId);
        }

        userRepository.save(currentUser);
        return savedIds;
    }

    public List<Event> getSavedEvents(User currentUser) {
        Set<String> savedIds = currentUser.getSavedEventIds();
        return eventRepository.findAllById(savedIds);
    }
}