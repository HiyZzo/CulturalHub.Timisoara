package com.culturalhub.api.service;

import com.culturalhub.api.exception.ResourceNotFoundException;
import com.culturalhub.api.model.*;
import com.culturalhub.api.repository.EventRepository;
import com.culturalhub.api.repository.UserRepository;
import com.culturalhub.api.repository.VolunteerApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VolunteerApplicationService {
    private final VolunteerApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public VolunteerApplicationService(VolunteerApplicationRepository applicationRepository, UserRepository userRepository, EventRepository eventRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    public VolunteerApplication applyForEvent(User currentUser, String eventId, String motivation) {
        if (currentUser.getRole() == Role.ROLE_ADMIN) {
            throw new IllegalArgumentException("Administratorii nu pot aplica ca voluntari.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Evenimentul nu a fost găsit."));

        if (!"Voluntariat".equalsIgnoreCase(event.getCategory())) {
            throw new IllegalArgumentException("Acest eveniment nu acceptă înscrieri pentru voluntariat.");
        }

        if (applicationRepository.existsByUserIdAndEventId(currentUser.getId(), eventId)) {
            throw new IllegalArgumentException("Ai aplicat deja ca voluntar la acest eveniment.");
        }

        VolunteerApplication application = new VolunteerApplication();
        application.setUserId(currentUser.getId());
        application.setUserFullName(currentUser.getFullName());
        application.setUserEmail(currentUser.getEmail());
        application.setEventId(eventId);
        application.setEventTitle(event.getTitle());
        application.setMotivation(motivation);

        return applicationRepository.save(application);
    }

    public List<VolunteerApplication> getUserApplication(User currentUser)
    {
        return applicationRepository.findByUserId(currentUser.getId());
    }

    public List<VolunteerApplication> getAllApplication()
    {
        return applicationRepository.findAll();
    }

    public VolunteerApplication updateApplicationStatus(String applicationId, ApplicationStatus newStatus)
    {
        VolunteerApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Cererea de voluntariat nu a fost găsită."));

        application.setStatus(newStatus);

        if (newStatus == ApplicationStatus.APPROVED)
        {
            userRepository.findById(application.getUserId()).ifPresent(user ->
                    {
                        if (user.getRole() == Role.ROLE_USER)
                        {
                            user.setRole(Role.ROLE_VOLUNTEER);
                            userRepository.save(user);
                        }
                    });
        }
        return applicationRepository.save(application);
    }
}
