package com.hospital.atlas.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Hospital {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int totalBeds;
    private int availableBeds; // The paramedic decreases this
    private String contactNumber;
    private String address;
}