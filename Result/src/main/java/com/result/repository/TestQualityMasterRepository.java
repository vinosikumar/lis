package com.result.repository;

import com.result.dto.QualityReviewDTO;
import com.result.model.TestQualityMaster;
import com.result.model.compositekeys.TestQualityMasterId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestQualityMasterRepository extends JpaRepository<TestQualityMaster, TestQualityMasterId> {

    @Query("SELECT new com.result.dto.QualityReviewDTO(t.qltyLowValue, t.qltyHighValue, " +
            "t.lastResult, t.lastResultDateTime, t.qualityStatus) " +
            "FROM TestQualityMaster t " +
            "WHERE t.id.operatingFacilityId = :facilityId " +
            "AND t.id.sectionCode = :sectionCode " +
            "AND t.id.testCode = :testCode")
    List<QualityReviewDTO> findTestQualityDetails(
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("testCode") String testCode);


}
