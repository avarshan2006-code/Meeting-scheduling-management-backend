
package com.meeting.scheduling.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.meeting.scheduling.model.Participation;

public interface ParticipationRepository extends MongoRepository<Participation, String> {

    List<Participation> findByParticipantId(String participantId);

    List<Participation> findByMeetingId(String meetingId);

    boolean existsByMeetingIdAndParticipantId(String meetingId, String participantId);
}
