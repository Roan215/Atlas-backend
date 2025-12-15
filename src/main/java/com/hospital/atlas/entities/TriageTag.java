package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class TriageTag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private String tagColor; // This changes live (Red -> Green)
    
    // --- NEW FIELD ---
    private String initialSeverity; // This stays fixed for billing (e.g., always "RED")

    @Column(name = "patient_condition")
    private String condition;

    private String vitalSigns; 
    
    private LocalDateTime assignedAt;
    
    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Hospital hospital; 

    @PrePersist
    protected void onCreate() {
        assignedAt = LocalDateTime.now();
    }
}