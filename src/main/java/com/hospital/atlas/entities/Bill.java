package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Data
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String billNumber; // e.g. INV-2025-001

    @OneToOne(fetch = FetchType.EAGER)
    private Patient patient;

    private BigDecimal totalAmount;
    private BigDecimal insuranceCoverage;
    private BigDecimal patientPayable;
    
    // Status: 'PENDING', 'PAID', 'INSURANCE_PENDING'
    private String status;
    
    private LocalDateTime generatedAt;
    private LocalDateTime dueDate;
}