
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
public class ParticipationService {

    private final MeetingRepository meetingRepository;
    private final ParticipationRepository participationRepository;
    private final UserRepository userRepository;

    public ParticipationService(
            MeetingRepository meetingRepository,
            ParticipationRepository participationRepository,
            UserRepository userRepository) {

        this.meetingRepository = meetingRepository;
        this.participationRepository = participationRepository;
        this.userRepository = userRepository;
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
                    "Only participants can be assigned");
        }

        if (participationRepository
                .existsByMeetingIdAndParticipantId(meetingId, participantId)) {

            throw new IllegalArgumentException(
                    "Participant is already assigned");
        }

        // Check overlapping meetings
        List<Participation> assignments = participationRepository.findByParticipantId(participantId);

        for (Participation assignment : assignments) {

            Meeting existingMeeting = meetingRepository
                    .findById(assignment.getMeetingId())
                    .orElse(null);

            if (existingMeeting == null) {
                continue;
            }

            boolean conflict = existingMeeting.getStartTime()
                    .isBefore(newMeeting.getEndTime()) &&
                    existingMeeting.getEndTime()
                            .isAfter(newMeeting.getStartTime());

            if (conflict) {
                throw new IllegalArgumentException(
                        "Scheduling conflict! Participant already has a meeting.");
            }
        }

        Participation participation = Participation.builder()
                .meetingId(meetingId)
                .participantId(participantId)
                .build();

        return participationRepository.save(participation);
    }

    // Get all participants assigned to a meeting
    public List<Participation> getParticipantsByMeeting(String meetingId) {

        return participationRepository.findByMeetingId(meetingId);
    }

    // Get all meeting assignments of a participant
    public List<Participation> getAssignmentsByParticipant(
            String participantId) {

        return participationRepository.findByParticipantId(participantId);
    }
}
