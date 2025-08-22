package com.registration.repository;

import com.registration.model.SampleDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SampleDetailsRepository extends JpaRepository<SampleDetails, Long> {

    @Query("SELECT s.tissueDescCode FROM SampleDetails s WHERE s.specimenNo = :specimenNo " +
            "AND s.operatingFacilityId = :operatingFacilityId AND s.testCode = :testCode " +
            "AND s.sampleId = :sampleId")
    String findTissueDescCodeBySpecimenNoAndFacilityIdAndTestCodeAndSampleId(
            @Param("specimenNo") String specimenNo,
            @Param("operatingFacilityId") String operatingFacilityId,
            @Param("testCode") String testCode,
            @Param("sampleId") String sampleId);

    @Query("SELECT s.tissueDescCode FROM SampleDetails s WHERE s.specimenNo = :specimenNo " +
            "AND s.operatingFacilityId = :operatingFacilityId AND s.testCode = :testCode")
    List<String> findTissueDescCodesBySpecimenNoAndFacilityIdAndTestCode(
            @Param("specimenNo") String specimenNo,
            @Param("operatingFacilityId") String operatingFacilityId,
            @Param("testCode") String testCode);

    /**
     * Finds the maximum sequence number for a given specimen number and facility ID.
     * Equivalent to: 
     * SELECT NVL(MAX(SEQ_NO),0) 
     * FROM RL_SAMPLE_DETAILS 
     * WHERE OPERATING_FACILITY_ID = :facilityId 
     * AND SPECIMEN_NO = :specimenNo
     */
    @Query("SELECT COALESCE(MAX(s.seqNo), 0) FROM SampleDetails s " +
           "WHERE s.operatingFacilityId = :facilityId " + 
           "AND s.specimenNo = :specimenNo")
    Optional<Integer> findNextSeqNo(
        @Param("specimenNo") Long specimenNo,
        @Param("facilityId") String facilityId
    );

}
