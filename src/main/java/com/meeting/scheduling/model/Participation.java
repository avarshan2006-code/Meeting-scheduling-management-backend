
package com.meeting.scheduling.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "participations")
@CompoundIndex(name = "meeting_participant_unique", def = "{'meetingId': 1, 'participantId': 1}", unique = true)
public class Participation {

    @Id
    private String id;

    @NotBlank
    private String meetingId;

    @NotBlank
    private String participantId;

    @Builder.Default
    private Instant assignedAt = Instant.now();
}
