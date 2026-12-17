package com.culturalhub.api.repository;

import com.culturalhub.api.model.Event;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends MongoRepository<Event, String> {
    List<Event> findByTitleContainingIgnoreCase(String title);
    List<Event> findByLocationContainingIgnoreCase(String location);
    List<Event> findByCategoryIgnoreCase(String category);
    boolean existsByTitleIgnoreCaseAndDate(String title, LocalDateTime date);
    boolean existsByExternalTicketUrl(String externalTicketUrl);
}