package com.result.repository;

import com.result.model.RlSpecimenAnatomyDtls;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RlSpecimenAnatomyDtlsRepository extends JpaRepository<RlSpecimenAnatomyDtls,Long> {
    
    boolean existsBySpecimenNoAndOperatingFacilityId(Long specimenNo, String operatingFacilityId);

}
