package com.culturalhub.api.model;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "volunteer_application")
public class VolunteerApplication {
    @Id
    private String id;

    private String userId;
    private String userFullName;
    private String userEmail;

    private String eventId;
    private String eventTitle;

    @NotBlank(message = "Mesajul de motivație sau disponibilitatea este obligatorie")
    private String motivation;

    private ApplicationStatus status = ApplicationStatus.PENDING;
    private LocalDateTime appliedAt = LocalDateTime.now();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public @NotBlank(message = "Mesajul de motivație sau disponibilitatea este obligatorie") String getMotivation() {
        return motivation;
    }

    public void setMotivation(@NotBlank(message = "Mesajul de motivație sau disponibilitatea este obligatorie") String motivation) {
        this.motivation = motivation;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }
}
