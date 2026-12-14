
package com.meeting.scheduling.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.meeting.scheduling.model.Participation;
import com.meeting.scheduling.model.User;
import com.meeting.scheduling.repository.UserRepository;
import com.meeting.scheduling.service.ParticipationService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/participations")
@SecurityRequirement(name = "bearerAuth")
public class ParticipationController {

    private final ParticipationService participationService;
    private final UserRepository userRepository;

    public ParticipationController(
            ParticipationService participationService,
            UserRepository userRepository) {

        this.participationService = participationService;
        this.userRepository = userRepository;
    }

    // Join a meeting - PARTICIPANT only
    @PostMapping("/{meetingId}/join")
    public ResponseEntity<Participation> joinMeeting(
            @PathVariable String meetingId,
            Authentication authentication) {

        User participant = userRepository.findByEmail(
                authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!"PARTICIPANT".equals(participant.getRole())) {
            throw new IllegalArgumentException(
                    "Only participants can join meetings");
        }

        Participation participation = participationService.assignParticipant(
                meetingId, participant.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(participation);
    }

    // Get participants of a meeting
    @GetMapping("/meeting/{meetingId}")
    public ResponseEntity<List<Participation>> getParticipants(
            @PathVariable String meetingId) {

        return ResponseEntity.ok(
                participationService.getParticipantsByMeeting(meetingId));
    }

    // Get logged-in participant's assignments
    @GetMapping("/my")
    public ResponseEntity<List<Participation>> getMyParticipations(
            Authentication authentication) {

        User participant = userRepository.findByEmail(
                authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return ResponseEntity.ok(
                participationService.getAssignmentsByParticipant(
                        participant.getId()));
    }
}
