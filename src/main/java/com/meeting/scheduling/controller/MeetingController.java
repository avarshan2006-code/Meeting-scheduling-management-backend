
package com.meeting.scheduling.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.meeting.scheduling.model.Meeting;
import com.meeting.scheduling.model.User;
import com.meeting.scheduling.repository.UserRepository;
import com.meeting.scheduling.service.MeetingService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/meetings")
@SecurityRequirement(name = "bearerAuth")
public class MeetingController {

    private final MeetingService meetingService;
    private final UserRepository userRepository;

    public MeetingController(
            MeetingService meetingService,
            UserRepository userRepository) {

        this.meetingService = meetingService;
        this.userRepository = userRepository;
    }

    // Create meeting - ORGANIZER only
    @PostMapping
    public ResponseEntity<Meeting> createMeeting(
            @Valid @RequestBody Meeting meeting,
            Authentication authentication) {

        User organizer = userRepository.findByEmail(
                authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));

        if (!"ORGANIZER".equals(organizer.getRole())) {
            throw new IllegalArgumentException(
                    "Only organizers can create meetings");
        }

        meeting.setOrganizerId(organizer.getId());

        Meeting savedMeeting = meetingService.createMeeting(meeting);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedMeeting);
    }

    // Get all meetings
    @GetMapping
    public ResponseEntity<List<Meeting>> getAllMeetings() {

        return ResponseEntity.ok(
                meetingService.getAllMeetings());
    }

    // Get meetings created by logged-in organizer
    @GetMapping("/my-meetings")
    public ResponseEntity<List<Meeting>> getMyMeetings(
            Authentication authentication) {

        User organizer = userRepository.findByEmail(
                authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));

        return ResponseEntity.ok(
                meetingService.getMeetingsByOrganizer(organizer.getId()));
    }
}
