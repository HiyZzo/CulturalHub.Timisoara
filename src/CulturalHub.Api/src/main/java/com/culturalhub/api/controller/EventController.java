package com.culturalhub.api.controller;

import com.culturalhub.api.exception.ResourceNotFoundException;
import com.culturalhub.api.model.Event;
import com.culturalhub.api.repository.EventRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable String id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evenimentul nu a fost găsit cu id-ul: " + id));
    }

    @GetMapping("/search")
    public List<Event> searchEventsByTitle(@RequestParam String title) {
        return eventRepository.findByTitleContainingIgnoreCase(title);
    }

    @GetMapping("/search/location")
    public List<Event> searchEventsByLocation(@RequestParam String location) {
        return eventRepository.findByLocationContainingIgnoreCase(location);
    }

    @GetMapping("/search/category")
    public List<Event> searchEventsByCategory(@RequestParam String category) {
        return eventRepository.findByCategoryIgnoreCase(category);
    }

    @PostMapping
    public Event createEvent(@Valid @RequestBody Event event) {
        return eventRepository.save(event);
    }

    @PutMapping("/{id}")
    public Event updateEvent(@PathVariable String id, @Valid @RequestBody Event updatedEvent) {
        return eventRepository.findById(id).map(existingEvent -> {
            existingEvent.setTitle(updatedEvent.getTitle());
            existingEvent.setCategory(updatedEvent.getCategory());
            existingEvent.setDescription(updatedEvent.getDescription());
            existingEvent.setLocation(updatedEvent.getLocation());
            existingEvent.setDate(updatedEvent.getDate());
            return eventRepository.save(existingEvent);
        }).orElseThrow(() -> new ResourceNotFoundException("Evenimentul nu a fost găsit cu id-ul: " + id));
    }

    @DeleteMapping("/{id}")
    public void deleteEvent(@PathVariable String id) {
        eventRepository.deleteById(id);
    }
}