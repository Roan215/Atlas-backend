package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsurancePlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String providerName; // e.g., "BlueCross"
    private String planName;     // e.g., "Gold Standard"
    private double coveragePercentage; // e.g., 0.80 for 80%
}