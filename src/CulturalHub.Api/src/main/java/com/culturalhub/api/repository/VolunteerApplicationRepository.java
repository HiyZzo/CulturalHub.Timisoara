package com.culturalhub.api.repository;

import com.culturalhub.api.model.VolunteerApplication;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VolunteerApplicationRepository extends MongoRepository<VolunteerApplication, String> {
    boolean existsByUserIdAndEventId(String userId, String eventId);
    List<VolunteerApplication> findByUserId(String userId);
    List<VolunteerApplication> findByEventId(String eventId);
}