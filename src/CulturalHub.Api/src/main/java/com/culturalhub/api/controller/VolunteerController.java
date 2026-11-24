package com.culturalhub.api.controller;

import com.culturalhub.api.model.ApplicationStatus;
import com.culturalhub.api.model.User;
import com.culturalhub.api.model.VolunteerApplication;
import com.culturalhub.api.service.VolunteerApplicationService;
import com.culturalhub.api.service.VolunteerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/volunteers")
public class VolunteerController {

    private final VolunteerApplicationService volunteerService;

    public VolunteerController(VolunteerApplicationService volunteerService) {
        this.volunteerService = volunteerService;
    }

    public record ApplyRequest(
            @NotBlank(message = "Mesajul de motivație este obligatoriu") String motivation
    ) {}

    public record StatusUpdateRequest(
            ApplicationStatus status
    ) {}

    @PostMapping("/apply/{eventId}")
    public ResponseEntity<VolunteerApplication> apply(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String eventId,
            @Valid @RequestBody ApplyRequest request) {
        VolunteerApplication saved = volunteerService.applyForEvent(currentUser, eventId, request.motivation());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/my-applications")
    public ResponseEntity<List<VolunteerApplication>> getMyApplications(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(volunteerService.getUserApplication(currentUser));
    }

    @GetMapping("/applications")
    public ResponseEntity<List<VolunteerApplication>> getAllApplications() {
        return ResponseEntity.ok(volunteerService.getAllApplication());
    }

    @PatchMapping("/applications/{applicationId}/status")
    public ResponseEntity<VolunteerApplication> updateStatus(
            @PathVariable String applicationId,
            @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(volunteerService.updateApplicationStatus(applicationId, request.status()));
    }
}