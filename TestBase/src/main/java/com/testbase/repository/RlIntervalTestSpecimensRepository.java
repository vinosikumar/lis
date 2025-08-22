package com.testbase.repository;


import com.testbase.model.RlIntervalTestSpecimens;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlIntervalTestSpecimensRepository extends JpaRepository<RlIntervalTestSpecimens, Long> {

    @Query("SELECT COALESCE(r.seqNo, 1) " +
            "FROM RlIntervalTestSpecimens r " +
            "WHERE r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :operatingFacilityId " +
            "AND r.testCode = :testCode")
    Long findIntervalSeqNo(@Param("specimenNo") Long specimenNo,
                           @Param("operatingFacilityId") String operatingFacilityId,
                           @Param("testCode") String testCode);

    @Query("SELECT COALESCE(r.seqNo, 1) FROM RlIntervalTestSpecimens r " +
            "WHERE r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :facilityId " +
            "AND r.testCode = :testCode " +
            "AND COALESCE(r.cancelledYn, 'N') <> 'Y'")
    Integer findSeqNoBySpecimenNoAndFacilityIdAndTestCode(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode);
}

