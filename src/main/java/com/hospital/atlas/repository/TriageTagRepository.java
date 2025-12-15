package com.hospital.atlas.repository;

import com.hospital.atlas.entities.TriageTag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional; // Don't forget this import

public interface TriageTagRepository extends JpaRepository<TriageTag, Long> {
    List<TriageTag> findByHospitalId(Long hospitalId);
    
    // ADD THIS MISSING METHOD:
    Optional<TriageTag> findByPatientId(Long patientId);
}