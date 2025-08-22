package com.registration.repository;

import com.registration.model.RlSpecimenBarcode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlSpecimenBarcodeRepository extends JpaRepository<RlSpecimenBarcode, Long> {

    @Query("SELECT COUNT(r) FROM RlSpecimenBarcode r " +
            "WHERE r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :facilityId " +
            "AND r.instCode = :instrumentCode " +
            "AND r.testCode = :testCode")
    int countBySpecimenNoAndFacilityIdAndInstCodeAndTestCode(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("instrumentCode") String instrumentCode,
            @Param("testCode") String testCode);

    @Modifying
    @Query("DELETE FROM RlSpecimenBarcode r " +
            "WHERE r.specimenNo = :specimenNo " +
            "AND r.instCode = :instrumentCode " +
            "AND r.operatingFacilityId = :facilityId " +
            "AND r.testCode = :testCode")
    void deleteBySpecimenNoAndInstCodeAndFacilityIdAndTestCode(
            @Param("specimenNo") String specimenNo,
            @Param("instrumentCode") String instrumentCode,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode);


    @Query("SELECT COUNT(s) FROM RlSpecimenBarcode s " +
            "WHERE s.specimenNo = :specimenNo " +
            "AND s.operatingFacilityId = :facilityId " +
            "AND s.instCode = :instrumentCode " +
            "AND s.testCode = :testCode")
    int countBySpecimenAndInstrument(@Param("specimenNo") Integer specimenNo,
                                     @Param("facilityId") String facilityId,
                                     @Param("instrumentCode") String instrumentCode,
                                     @Param("testCode") String testCode);

    @Modifying
    @Query("DELETE FROM RlSpecimenBarcode s " +
            "WHERE s.specimenNo = :specimenNo " +
            "AND s.instCode = :instrumentCode " +
            "AND s.operatingFacilityId = :facilityId " +
            "AND s.testCode = :testCode")
    void deleteBySpecimenAndInstrument(@Param("specimenNo") Integer specimenNo,
                                       @Param("instrumentCode") String instrumentCode,
                                       @Param("facilityId") String facilityId,
                                       @Param("testCode") String testCode);

}
