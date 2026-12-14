
package com.meeting.scheduling.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.meeting.scheduling.model.Meeting;
import com.meeting.scheduling.model.Participation;
import com.meeting.scheduling.model.User;
import com.meeting.scheduling.repository.MeetingRepository;
import com.meeting.scheduling.repository.ParticipationRepository;
import com.meeting.scheduling.repository.UserRepository;

@Service
public class MeetingService {

    private final MeetingRepository meetingRepository;
    private final ParticipationRepository participationRepository;
    private final UserRepository userRepository;

    public MeetingService(
            MeetingRepository meetingRepository,
            ParticipationRepository participationRepository,
            UserRepository userRepository) {

        this.meetingRepository = meetingRepository;
        this.participationRepository = participationRepository;
        this.userRepository = userRepository;
    }

    // Create a meeting
    public Meeting createMeeting(Meeting meeting) {

        if (meeting.getStartTime() == null ||
                meeting.getEndTime() == null ||
                !meeting.getEndTime().isAfter(meeting.getStartTime())) {

            throw new IllegalArgumentException(
                    "Meeting end time must be after start time");
        }

        User organizer = userRepository.findById(meeting.getOrganizerId())
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));

        if (!"ORGANIZER".equals(organizer.getRole())) {
            throw new IllegalArgumentException(
                    "Only organizers can create meetings");
        }

        return meetingRepository.save(meeting);
    }

    // Assign participant to a meeting
    public Participation assignParticipant(
            String meetingId, String participantId) {

        Meeting newMeeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new IllegalArgumentException("Meeting not found"));

        User participant = userRepository.findById(participantId)
                .orElseThrow(() -> new IllegalArgumentException("Participant not found"));

        if (!"PARTICIPANT".equals(participant.getRole())) {
            throw new IllegalArgumentException(
                    "Only participants can be assigned to meetings");
        }

        if (participationRepository.existsByMeetingIdAndParticipantId(
                meetingId, participantId)) {

            throw new IllegalArgumentException(
                    "Participant is already assigned to this meeting");
        }

        // Check for overlapping meetings
        List<Participation> existingAssignments = participationRepository.findByParticipantId(participantId);

        for (Participation assignment : existingAssignments) {

            Meeting existingMeeting = meetingRepository
                    .findById(assignment.getMeetingId())
                    .orElse(null);

            if (existingMeeting == null) {
                continue;
            }

            boolean overlapping = existingMeeting.getStartTime()
                    .isBefore(newMeeting.getEndTime()) &&
                    existingMeeting.getEndTime()
                            .isAfter(newMeeting.getStartTime());

            if (overlapping) {
                throw new IllegalArgumentException(
                        "Scheduling conflict! Participant already has a meeting "
                                + "during this time.");
            }
        }

        Participation participation = Participation.builder()
                .meetingId(meetingId)
                .participantId(participantId)
                .build();

        return participationRepository.save(participation);
    }

    // Get all meetings
    public List<Meeting> getAllMeetings() {
        return meetingRepository.findAll();
    }

    // Get meetings assigned to a participant
    public List<Meeting> getMeetingsForParticipant(String participantId) {

        List<Participation> assignments = participationRepository.findByParticipantId(participantId);

        return assignments.stream()
                .map(assignment -> meetingRepository
                        .findById(assignment.getMeetingId())
                        .orElse(null))
                .filter(meeting -> meeting != null)
                .toList();
    }

    // Get meetings created by an organizer
    public List<Meeting> getMeetingsByOrganizer(String organizerId) {
        return meetingRepository.findByOrganizerId(organizerId);
    }
}
