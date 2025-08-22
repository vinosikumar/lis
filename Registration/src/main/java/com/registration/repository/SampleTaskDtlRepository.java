package com.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.registration.model.SampleTaskDtl;
import java.util.Optional;

@Repository
public interface SampleTaskDtlRepository extends JpaRepository<SampleTaskDtl, Long> {
    
    @Query("SELECT MAX(s.slideSeqNo) FROM SampleTaskDtl s WHERE s.specimenNo = ?1 AND s.operatingFacilityId = ?2 AND s.sampleId = ?3 AND s.blockSeqNo = ?4")
    Optional<Integer> findMaxSlideSeqNoBySpecimenNoAndFacilityIdAndSampleIdAndBlockSeqNo(Long specimenNo, String facilityId, String sampleId, Integer blockSeqNo);
} 