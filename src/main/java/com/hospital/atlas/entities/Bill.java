package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String billNumber;

    @OneToOne(fetch = FetchType.EAGER)
    private Patient patient;

    // --- NEW FIELDS ---
    private double ambulanceFee = 100.00; // Standard Charge
    
    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<BillItem> items = new ArrayList<>();
    // ------------------

    private double totalAmount;
    private double insuranceCoverage;
    private double patientPayable;
    
    private String status;
    private LocalDateTime generatedAt;
    private LocalDateTime dueDate;
}