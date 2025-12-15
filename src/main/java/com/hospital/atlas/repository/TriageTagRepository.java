package com.hospital.atlas.repository;

import com.hospital.atlas.entities.TriageTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TriageTagRepository extends JpaRepository<TriageTag, Long> {
    // This is the custom query to filter lanes by hospital
    List<TriageTag> findByHospitalId(Long hospitalId);
}