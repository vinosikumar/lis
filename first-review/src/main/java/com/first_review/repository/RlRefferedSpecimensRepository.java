package com.first_review.repository;

import com.emlis.common.model.RlReferredSpecimens;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlRefferedSpecimensRepository extends JpaRepository<RlReferredSpecimens,String> {

    @Query("SELECT COUNT(r) FROM RlReferredSpecimens r " +
            "WHERE r.operatingFacilityId = :operatingFacilityId " +
            "AND r.specimenNo = :specimenNo " +
            "AND r.patientId = :patientId " +
            "AND r.testCode = :testCode " +
            "AND r.sentDate IS NOT NULL")
    int countReferredSpecimensWhenDateIsNotNull(@Param("operatingFacilityId") String operatingFacilityId,
                                                @Param("specimenNo") String specimenNo,
                                                @Param("patientId") String patientId,
                                                @Param("testCode") String testCode);

}
