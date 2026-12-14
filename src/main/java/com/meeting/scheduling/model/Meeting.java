
package com.meeting.scheduling.model;

import java.time.LocalDateTime;
import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "meetings")
public class Meeting {

    @Id
    private String id;

    @NotBlank
    private String title;

    private String description;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String organizerId;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;

    @Builder.Default
    private Instant createdAt = Instant.now();
}
