package com.registration.repository;

import com.registration.model.RlOnlineInstrumentTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlOnlineInstrumentTestRepository extends JpaRepository<RlOnlineInstrumentTest, String> {

    @Query("SELECT 'Y' FROM RlOnlineInstrumentTest t " +
           "WHERE t.id.operatingFacilityId = :facilityId " +
           "AND t.id.instrumentCode = :instrumentCode " +
           "AND t.id.testCode = :testCode")
    String findTestExists(@Param("facilityId") String facilityId,
                         @Param("instrumentCode") String instrumentCode,
                         @Param("testCode") String testCode);

    @Query("SELECT COALESCE(p.neonateTestCode, p.bloodTypingTestCode) FROM RLParam p")
    String findNeonateOrBloodTypingTestCode();
} 