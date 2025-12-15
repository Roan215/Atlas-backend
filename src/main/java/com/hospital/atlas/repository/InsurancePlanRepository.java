package com.hospital.atlas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.atlas.entities.InsurancePlan;

public interface InsurancePlanRepository extends JpaRepository<InsurancePlan, Long> {

}
