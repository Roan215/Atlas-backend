package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String policyNumber; // The unique ID you search for (e.g., "POL-123")

    // Link to the specific plan details
    @ManyToOne
    @JoinColumn(name = "plan_id")
    private InsurancePlan plan;

    // Subscriber details (Used for Auto-Fill)
    private String subscriberFirstName;
    private String subscriberLastName;
    private int subscriberAge;
}