package com.acknowledge.repository;


import com.acknowledge.dto.DetailTestDTO;
import com.acknowledge.dto.RlRequestDetailDto;
import com.acknowledge.model.RlRequestDetail;
import com.acknowledge.model.compositekeys.RlRequestDetailId;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


/**
 * The interface Rl request detail repository.
 */
public interface RlRequestDetailRepository extends JpaRepository<RlRequestDetail, RlRequestDetailId> {

    /**
     * Find request details by criteria rl request detail dto.
     *
     * @param specimenNo the specimen no
     * @param facilityId the facility id
     * @param testCode   the test code
     * @return the rl request detail dto
     */
    @Query("""
            SELECT r
            FROM RlRequestDetail r
            WHERE r.id.specimenNo = :specimenNo
            AND r.id.operatingFacilityId = :facilityId
            AND r.id.testCode = :testCode
            """)
    RlRequestDetailDto findRequestDetailsByCriteria(@Param("specimenNo") Integer specimenNo, @Param("facilityId") String facilityId, @Param("testCode") String testCode);

    /**
     * Update proc code for request detail int.
     *
     * @param procCodeScheme   the proc code scheme
     * @param procCodeResulted the proc code resulted
     * @param patientId        the patient id
     * @param specimenNo       the specimen no
     * @param testCode         the test code
     * @param facilityId       the facility id
     * @return the int
     */
    @Query("UPDATE RlRequestDetail r SET r.procedureCodeScheme = :procCodeScheme, r.procedureCodeResulted = :procCodeResulted WHERE r.id.patientId = :patientId AND r.id.specimenNo = :specimenNo AND r.id.testCode = :testCode AND r.id.operatingFacilityId = :facilityId AND r.procedureCodeScheme IS NULL AND r.procedureCodeResulted IS NULL")
    int updateProcCodeForRequestDetail(String procCodeScheme, String procCodeResulted, String patientId, Integer specimenNo, String testCode, String facilityId);

    /**
     * Gets test codes.
     *
     * @param specimenNumber the specimen number
     * @param patientId      the patient id
     * @param facilityId     the facility id
     * @return the test codes
     */
    @Query(value = " SELECT TEST_CODE FROM RL_REQUEST_DETAIL  WHERE  " +
            "NVL(CANCELLED_YN,'N') = 'N' AND SPECIMEN_NO = :specimenNumber " +
            "AND PATIENT_ID = :patientId AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
    List<String> getTestCodes(@Param("specimenNumber") String specimenNumber,
                              @Param("patientId") String patientId,
                              @Param("facilityId") String facilityId);

    @Query(value = "SELECT DISTINCT PROCESS_DATE " +
        "FROM RL_REQUEST_DETAIL " +
        "WHERE NVL(CANCELLED_YN, 'N') = 'N' " +
        "  AND SPECIMEN_NO = :specimenNumber " +
        "  AND PATIENT_ID = :patientId " +
        "  AND OPERATING_FACILITY_ID = :facilityId " +
        "  AND TEST_CODE = :testCode", nativeQuery = true)
    String getProcessDate(@Param("specimenNumber") String specimenNumber,
                                @Param("patientId") String patientId,
                                @Param("facilityId") String facilityId,
                                @Param("testCode") String testCode);

    /**
     * Gets detail tests.
     *
     * @param facilityId     the facility id
     * @param patientId      the patient id
     * @param specimenNumber the specimen number
     * @return the detail tests
     */
    @Query("SELECT new com.acknowledge.dto.DetailTestDTO( " +
            "  a.id.patientId, a.id.specimenNo, a.id.testCode, " +
            "  a.groupTestYn, a.resultStatus, " +
            "  a.numericResult, a.numericPrefix, " +
            "  a.addedById, a.addedDate, " +
            "  a.modifiedById, a.modifiedDate, " +
            "  b.patientMarkerYn, a.cancelledYn, b.referredTestYn, " +
            "  a.includeSuspendTestYn, b.systemDefinedYn, " +
            "  b.systemDefinedInd, COALESCE(b.snomedYn, 'N'), a.donorSpecimenYn) " +
            "FROM RlRequestDetail a JOIN TestCode b " +
            "ON a.id.testCode = b.testCode " +
            "WHERE a.id.patientId = :patientId " +
            "AND a.id.specimenNo = :specimenNumber " +
            "AND a.id.operatingFacilityId = :facilityId")
    List<DetailTestDTO> getDetailTests(@Param("facilityId") String facilityId,
                                       @Param("patientId") String patientId,
                                       @Param("specimenNumber") Long specimenNumber);

    /**
     * Find cancelled yn optional.
     *
     * @param patientId  the patient id
     * @param specimenNo the specimen no
     * @param facilityId the facility id
     * @param testCode   the test code
     * @return the optional
     */
    @Query("SELECT COALESCE(r.cancelledYn, 'N') " +
            "FROM RlRequestDetail r " +
            "WHERE r.id.patientId = :patientId " +
            "AND r.id.specimenNo = :specimenNo " +
            "AND r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    Optional<String> findCancelledYn(
            @Param("patientId") String patientId,
            @Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode);

    /**
     * Update procedure code.
     *
     * @param pTermSetId   the p term set id
     * @param pTermCode    the p term code
     * @param bvPatientId  the bv patient id
     * @param bnSpecimenNo the bn specimen no
     * @param bvTestCode   the bv test code
     * @param bvFacilityId the bv facility id
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE rl_request_detail r " +
            "SET r.proc_code_scheme = :pTermSetId, " +
            "    r.proc_code_resulted = :pTermCode " +
            "WHERE r.id.patient_id = :bvPatientId " +
            "AND r.id.specimen_no = :bnSpecimenNo " +
            "AND r.id.test_code = :bvTestCode " +
            "AND r.id.operating_facility_id = :bvFacilityId " +
            "AND r.proc_code_scheme IS NULL " +
            "AND r.proc_code_resulted IS NULL", nativeQuery = true)
    void updateProcedureCode(@Param("pTermSetId") String pTermSetId,
                        @Param("pTermCode") String pTermCode,
                        @Param("bvPatientId") String bvPatientId,
                        @Param("bnSpecimenNo") String bnSpecimenNo,
                        @Param("bvTestCode") String bvTestCode,
                        @Param("bvFacilityId") String bvFacilityId);

    @Query(value = """
        SELECT COUNT(*) FROM rl_request_detail A, rl_test_code B
        WHERE A.specimen_no = :specimenNo
        AND A.test_code = CASE WHEN :testCode = 'A*' THEN A.test_code ELSE :testCode END
        AND A.operating_facility_id = :facilityId
        AND A.test_code = B.test_code
        AND NVL(B.aliquot_label_yn, 'N') = 'Y'
        AND NVL(A.cancelled_yn, 'N') <> 'Y'
        """, nativeQuery = true)
    int getAliquotLabelCount(@Param("testCode") String testCode,
                             @Param("specimenNo") String specimenNo,
                             @Param("facilityId") String facilityId);

    @Query("SELECT COUNT(a) " +
            "FROM RlRequestDetail a " +
            "JOIN TestCode b ON a.id.testCode = b.testCode " +
            "WHERE a.id.specimenNo = :specimenNo " +
            "  AND (:testCodeParam = 'A*' OR a.id.testCode = :testCodeParam) " +
            "  AND a.id.operatingFacilityId = :facilityId " +
            "  AND COALESCE(b.slideLabelYn, 'N') = 'Y' " +
            "  AND COALESCE(a.cancelledYn, 'N') <> 'Y'")
    long countByCriteria(@Param("specimenNo") String specimenNo,
                         @Param("facilityId") String facilityId,
                         @Param("testCodeParam") String testCodeParam);

    @Query(value = " SELECT TEST_CODE, TEST_CODE GROUP_TEST_CODE,GROUP_TEST_YN, " +
            "                             REFLEX_TYPE,PARENT_REFLEX_TEST,ALTERED_GROUP_YN " +
            "             FROM RL_REQUEST_DETAIL " +
            "             WHERE  PATIENT_ID = :patientId " +
            "             AND    SPECIMEN_NO = :specimenNumber " +
            "             AND         OPERATING_FACILITY_ID = :operatingFacilityId " +
            "             ORDER BY LINE_NO ", nativeQuery = true)
    List<Object[]> getValuesCheckRG2(@Param("patientId") String patientId,
                                     @Param("specimenNumber") String specimenNumber,
                                     @Param("operatingFacilityId") String operatingFacilityId);
}
