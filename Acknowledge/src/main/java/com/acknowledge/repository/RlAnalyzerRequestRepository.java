package com.acknowledge.repository;

import com.acknowledge.model.RlAnalyzerRequest;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * The interface Rl analyzer request repository.
 */
@Repository
public interface RlAnalyzerRequestRepository extends JpaRepository<RlAnalyzerRequest, Long> {

    /**
     * Count analyzer requests long.
     *
     * @param facilityId  the facility id
     * @param sectionCode the section code
     * @param specimenNo  the specimen no
     * @return the long
     */
    @Query(value = """
        SELECT COUNT(1)
        FROM RL_ONLINE_INSTRUMENT A
        JOIN RL_ONLINE_INSTRUMENT_TEST B ON A.instrument_code = B.instrument_code
        WHERE A.OPERATING_FACILITY_ID = :facilityId
        AND A.section_code = :sectionCode
        AND B.test_code IN (
            SELECT test_code
            FROM RL_TEST_RESULT
            WHERE specimen_no = :specimenNo
            AND OPERATING_FACILITY_ID = :facilityId
        )
        AND NVL(download_yn, 'N') = 'Y'
        AND NVL(process_type, 'F') IN ('B', 'H')
    """, nativeQuery = true)
    Long countAnalyzerRequests(
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("specimenNo") String specimenNo
    );

    /**
     * Find specimen no string.
     *
     * @param facilityId the facility id
     * @param specimenNo the specimen no
     * @return the string
     */
    @Query(value = """
        SELECT SPECIMEN_NO
        FROM RL_ANALYZER_REQUESTS
        WHERE OPERATING_FACILITY_ID = :facilityId
        AND SPECIMEN_NO = :specimenNo
        AND instrument_code IS NULL
    """, nativeQuery = true)
    List<String> findSpecimenNo(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo);

    /**
     * Insert analyzer request.
     *
     * @param facilityId  the facility id
     * @param specimenNo  the specimen no
     * @param sectionCode the section code
     * @param wsNo        the ws no
     */
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO RL_ANALYZER_REQUESTS
        (OPERATING_FACILITY_ID, SPECIMEN_NO, INSTRUMENT_CODE, FOREGROUND_FLAG,
         SECTION_CODE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID)
        VALUES
        (:facilityId, :specimenNo, NULL, 'N', :sectionCode,
         :wsNo, :facilityId, :wsNo, :facilityId)
    """, nativeQuery = true)
    void insertAnalyzerRequest(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo,
            @Param("sectionCode") String sectionCode,
            @Param("wsNo") String wsNo
    );
}