package com.hospital.atlas.repository;

import com.hospital.atlas.entities.Bill;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
	Optional<Bill> findByPatientId(Long patientId);
}