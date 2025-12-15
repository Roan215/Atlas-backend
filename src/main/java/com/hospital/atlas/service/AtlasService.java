package com.hospital.atlas.service;

import com.hospital.atlas.entities.*;
import com.hospital.atlas.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AtlasService {

    private final HospitalRepository hospitalRepo;
    private final PatientRepository patientRepo;
    private final TriageTagRepository tagRepo;

    // --- READ OPERATIONS ---

    public List<Hospital> getAllHospitals() {
        return hospitalRepo.findAll();
    }

    public Hospital getHospitalById(Long id) {
        return hospitalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospital not found"));
    }

    public List<TriageTag> getTriageFeed(Long hospitalId) {
        return tagRepo.findByHospitalId(hospitalId);
    }

    // --- WRITE OPERATIONS (Transactional) ---

    @Transactional // Ensures all these steps happen together or not at all
    public TriageTag admitPatientFromParamedic(Long hospitalId, Patient patientData, String severity, String condition, String vitals) {
        // 1. Find Hospital & Decrement Beds
        Hospital hosp = getHospitalById(hospitalId);
        
        if (hosp.getAvailableBeds() > 0) {
            hosp.setAvailableBeds(hosp.getAvailableBeds() - 1);
            hospitalRepo.save(hosp);
        } else {
            // Optional: Logic for when hospital is full (e.g., throw error or force override)
        }

        // 2. Handle Patient Data (Set defaults for critical unknowns)
        if (patientData.getFirstName() == null || patientData.getFirstName().isEmpty()) {
            patientData.setFirstName("Unknown");
            patientData.setLastName("Patient"); // Placeholder
            patientData.setAge(0);
            patientData.setGender("UNKNOWN");
        }
        
        Patient savedPatient = patientRepo.save(patientData);

        // 3. Create the Triage Ticket
        TriageTag tag = new TriageTag();
        tag.setPatient(savedPatient);
        tag.setHospital(hosp);
        tag.setTagColor(severity);
        tag.setCondition(condition);
        tag.setVitalSigns(vitals);
        
        return tagRepo.save(tag);
    }

    // --- UTILS ---
    
    @Transactional
    public String seedDatabase() {
        if (hospitalRepo.count() == 0) {
            Hospital h1 = new Hospital();
            h1.setName("Central City General");
            h1.setAddress("Downtown Metro");
            h1.setTotalBeds(100);
            h1.setAvailableBeds(50);
            h1.setContactNumber("555-0101");
            hospitalRepo.save(h1);

            Hospital h2 = new Hospital();
            h2.setName("St. Mary's Memorial");
            h2.setAddress("North District");
            h2.setTotalBeds(200);
            h2.setAvailableBeds(12);
            h2.setContactNumber("555-0102");
            hospitalRepo.save(h2);
            
            return "Database Seeded!";
        }
        return "Database already has data.";
    }
    
 // --- NEW METHOD: Update Patient Details ---
    @Transactional
    public Patient updatePatientDetails(Long id, Patient updatedData) {
        return patientRepo.findById(id).map(patient -> {
            // SAFE UPDATES: Only update if the new value is not null/empty
            if (updatedData.getFirstName() != null && !updatedData.getFirstName().isEmpty()) 
                patient.setFirstName(updatedData.getFirstName());
            
            if (updatedData.getLastName() != null && !updatedData.getLastName().isEmpty()) 
                patient.setLastName(updatedData.getLastName());
            
            if (updatedData.getAge() != 0) 
                patient.setAge(updatedData.getAge());
            
            if (updatedData.getGender() != null && !updatedData.getGender().isEmpty()) 
                patient.setGender(updatedData.getGender());
            
            if (updatedData.getContactNumber() != null) 
                patient.setContactNumber(updatedData.getContactNumber());
            
            // Allow updating Insurance
            if (updatedData.getInsuranceProvider() != null) 
                patient.setInsuranceProvider(updatedData.getInsuranceProvider());
            
            if (updatedData.getInsuranceNumber() != null) 
                patient.setInsuranceNumber(updatedData.getInsuranceNumber());
                
            if (updatedData.getInsuranceCoverage() != null) 
                patient.setInsuranceCoverage(updatedData.getInsuranceCoverage());
            
            return patientRepo.save(patient);
        }).orElseThrow(() -> new RuntimeException("Patient not found"));
    }
    
 // ... existing methods ...

    // NEW: Update Triage Color
    public TriageTag updateTriageStatus(Long id, String newColor) {
        return tagRepo.findById(id).map(tag -> {
            tag.setTagColor(newColor);
            return tagRepo.save(tag);
        }).orElseThrow(() -> new RuntimeException("Triage Tag not found with ID: " + id));
    }
}
