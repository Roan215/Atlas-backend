package com.hospital.atlas.repository;
import com.hospital.atlas.entities.MedicalResource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalResourceRepository extends JpaRepository<MedicalResource, Long> {}