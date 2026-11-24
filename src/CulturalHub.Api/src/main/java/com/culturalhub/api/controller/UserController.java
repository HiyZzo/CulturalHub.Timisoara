package com.culturalhub.api.controller;

import com.culturalhub.api.model.Event;
import com.culturalhub.api.model.User;
import com.culturalhub.api.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/saved-events/{eventId}")
    public ResponseEntity<Set<String>> toggleSavedEvent(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String eventId) {
        Set<String> updatedSavedIds = userService.toggleSavedEvent(currentUser, eventId);
        return ResponseEntity.ok(updatedSavedIds);
    }

    @GetMapping("/saved-events")
    public ResponseEntity<List<Event>> getSavedEvents(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(userService.getSavedEvents(currentUser));
    }

    @GetMapping("/saved-events/ids")
    public ResponseEntity<Set<String>> getSavedEventIds(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(currentUser.getSavedEventIds());
    }
}