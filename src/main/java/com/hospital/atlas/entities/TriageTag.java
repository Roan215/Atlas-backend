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

    private String tagColor; 
    
    // --- FIX START ---
    @Column(name = "patient_condition") // "condition" is a reserved word, so we map it to "patient_condition"
    private String condition;
    // --- FIX END ---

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