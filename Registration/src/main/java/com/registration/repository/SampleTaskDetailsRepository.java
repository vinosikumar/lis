package com.registration.repository;

import com.registration.dto.SampleDetailsDTO;
import com.registration.model.SampleTaskDetails;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SampleTaskDetailsRepository extends JpaRepository<SampleTaskDetails, Long> {

    @Query("SELECT COUNT(s) FROM SampleTaskDetails s " +
            "WHERE s.specimenNo = :specimenNo " +
            "AND s.operatingFacilityId = :facilityId")
    int countBySpecimenNoAndFacilityId(@Param("specimenNo") String specimenNo,
                                        @Param("facilityId") String facilityId);

}
