package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String incidentCode; // INC-001
    private String location;
    private String incidentType; // ACCIDENT, FIRE, etc.
    private String severity;     // CRITICAL, HIGH, LOW
    private String status;       // PENDING, ASSIGNED, CLOSED
    private int casualtyCount;
    private String description;
    
    private LocalDateTime reportedAt;

    @PrePersist
    protected void onCreate() {
        reportedAt = LocalDateTime.now();
    }
}