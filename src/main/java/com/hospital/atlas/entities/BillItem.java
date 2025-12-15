package com.hospital.atlas.entities;

import com.fasterxml.jackson.annotation.JsonIgnore; // Import this
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class BillItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bill_id")
    @JsonIgnore // <--- ADD THIS! This stops the infinite loop.
    private Bill bill;

    @ManyToOne
    @JoinColumn(name = "resource_id")
    private MedicalResource resource;

    private int quantity;
    private double totalPrice;

    public BillItem(Bill bill, MedicalResource resource, int quantity) {
        this.bill = bill;
        this.resource = resource;
        this.quantity = quantity;
        this.totalPrice = resource.getUnitPrice() * quantity;
    }
}