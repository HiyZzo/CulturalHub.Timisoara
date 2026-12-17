package com.culturalhub.api.service;

import com.culturalhub.api.exception.ResourceNotFoundException;
import com.culturalhub.api.model.Event;
import com.culturalhub.api.repository.EventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final MongoTemplate mongoTemplate;

    public EventService(EventRepository eventRepository, MongoTemplate mongoTemplate) {
        this.eventRepository = eventRepository;
        this.mongoTemplate = mongoTemplate;
    }
    public Map<String, List<String>> getAvailableFilters() {
        List<String> categories = mongoTemplate.findDistinct(new Query(), "category", Event.class, String.class)
                .stream()
                .filter(s -> s != null && !s.isBlank())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        List<String> organizers = mongoTemplate.findDistinct(new Query(), "organizer", Event.class, String.class)
                .stream()
                .filter(s -> s != null && !s.isBlank())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        return Map.of(
                "categories", categories,
                "organizers", organizers
        );
    }

    public Page<Event> getFilteredEvents(String search, String category, String organizer, Pageable pageable)
    {
        Query query = new Query();
        List<Criteria> criteriaList = new ArrayList<>();

        if (search != null && !search.isBlank())
        {
            Criteria searchCriteria = new Criteria().orOperator(
                    Criteria.where("title").regex(search,"i"),
                    Criteria.where("location").regex(search,"i")
            );
            criteriaList.add(searchCriteria);
        }

        if (category != null && !category.isBlank())
        {
            criteriaList.add(Criteria.where("category").is(category));
        }

        if (organizer != null && !organizer.isBlank())
        {
            criteriaList.add(Criteria.where("organizer").is(organizer));
        }

        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        }

        long total = mongoTemplate.count(query,Event.class);

        query.with(pageable);
        List<Event> events = mongoTemplate.find(query,Event.class);

        return new PageImpl<>(events,pageable,total);
    }

    public Event getEventById(String id)
    {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evenimentul cu ID-ul " + id + " nu a fost găsit."));
    }

    public Event createEvent(Event event) {
        boolean alreadyExists = eventRepository.existsByTitleIgnoreCaseAndDate(
                event.getTitle().trim(),
                event.getDate()
        );

        if (alreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Evenimentul există deja: " + event.getTitle()
            );
        }

        return eventRepository.save(event);
    }

    public Event updateEvent(String id, Event updatedEvent) {
        Event existing = getEventById(id);
        existing.setTitle(updatedEvent.getTitle());
        existing.setOrganizer(updatedEvent.getOrganizer());
        existing.setCategory(updatedEvent.getCategory());
        existing.setImageUrl(updatedEvent.getImageUrl());
        existing.setLocation(updatedEvent.getLocation());
        existing.setDate(updatedEvent.getDate());
        existing.setIsFree(updatedEvent.getIsFree());
        existing.setExternalTicketUrl(updatedEvent.getExternalTicketUrl());
        existing.setDescription(updatedEvent.getDescription());
        return eventRepository.save(existing);
    }

    public void deleteEvent(String id) {
        if (!eventRepository.existsById(id)) {
            throw new ResourceNotFoundException("Evenimentul cu ID-ul " + id + " nu a fost găsit.");
        }
        eventRepository.deleteById(id);
    }
}
