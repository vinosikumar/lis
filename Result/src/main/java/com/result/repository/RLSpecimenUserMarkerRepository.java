package com.result.repository;

import com.result.model.RLSpecimenUserMarker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RLSpecimenUserMarkerRepository extends JpaRepository<RLSpecimenUserMarker, Long> {

    @Query("SELECT COUNT(rl) FROM RLSpecimenUserMarker rl " +
            "WHERE rl.specimenNo = :specimenNo " +
            "AND rl.operatingFacilityId = :facilityId " +
            "AND rl.testCode = :testCode " +
            "AND rl.userMarkerCode = :userMarkerCode")
    int countBySpecimenNoAndFacilityIdAndTestCodeAndUserMarkerCode(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode,
            @Param("userMarkerCode") String userMarkerCode);


}
