package com.hospital.atlas.repository;

import com.hospital.atlas.entities.InsuranceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface InsuranceRecordRepository extends JpaRepository<InsuranceRecord, Long> {
    Optional<InsuranceRecord> findByPolicyNumber(String policyNumber);

    // --- NEW SEARCH METHOD ---
    @Query("SELECT r FROM InsuranceRecord r WHERE LOWER(r.subscriberFirstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(r.subscriberLastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<InsuranceRecord> searchByName(@Param("name") String name);
}