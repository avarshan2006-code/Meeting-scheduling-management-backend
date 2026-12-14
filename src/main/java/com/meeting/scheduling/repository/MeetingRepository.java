
package com.meeting.scheduling.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.meeting.scheduling.model.Meeting;

public interface MeetingRepository extends MongoRepository<Meeting, String> {

    List<Meeting> findByOrganizerId(String organizerId);
}
