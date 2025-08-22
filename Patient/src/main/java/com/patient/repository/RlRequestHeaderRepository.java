package com.patient.repository;


import com.patient.model.ExternalPatient;
import com.patient.model.RequestHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;


/**
 * Repository for RL_REQUEST_HEADER.
 */
@Repository
public interface RlRequestHeaderRepository extends JpaRepository<RequestHeader, Long> {

    @Query(value = " SELECT COUNT(*) " +
            "      FROM RL_REQUEST_HEADER " +
            "     WHERE PATIENT_ID = :patientId" +
            "       AND SPECIMEN_NO != :specimenNumber" +
            "       AND SECTION_CODE IN ('P','C') " +
            "       AND OPERATING_FACILITY_ID = :facilityId" +
            "       AND :sectionCode IN ('P','C') ", nativeQuery = true)
    Integer previousSpecimen(@Param("patientId") String patientId,
                            @Param("specimenNumber") String specimenNumber,
                            @Param("facilityId") String facilityId,
                            @Param("sectionCode") String sectionCode);


    /**
     * Find by person id optional.
     *
     * @param specimenNo the specimen no
     * @return the optional
     */
    @Query(value = "SELECT * FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
    Optional<RequestHeader> findByPersonId(@Param("specimenNo") String specimenNo , @Param("facilityId") String facilityId);

    @Query(value = "SELECT LIST_ELMT_LABEL FROM SM_LIST_ITEM " +
            "WHERE LIST_ELMT_VALUE = :listElmtValue " +
            "AND ITEM = 'SOURCE_TYPE' " +
            "AND FUNCTION_ID = 'RL_RESULT_ENT_SPEC'",
            nativeQuery = true)
    String findLabelByValueAndItemAndFunctionId(@Param("listElmtValue") String listElmtValue);

}