package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Matches frontend 'firstName', 'lastName'
    private String firstName;
    private String lastName;
    private int age;
    private String gender; // MALE, FEMALE, OTHER
    
    private String contactNumber;
    private String address;

    // Insurance (for Billing)
    private String insuranceProvider;
    private String insuranceNumber;
    private Double insuranceCoverage; // e.g., 0.80 for 80%

    private LocalDateTime admissionDate;

    @PrePersist
    protected void onCreate() {
        if (admissionDate == null) admissionDate = LocalDateTime.now();
    }
}