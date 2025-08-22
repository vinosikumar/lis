package com.acknowledge.repository;

import com.acknowledge.model.RlPatientMarkers;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

/**
 * The interface Rl patient markers repository.
 */
public interface RlPatientMarkersRepository extends JpaRepository<RlPatientMarkers, Long> {

    /**
     * Insert mp patient markers integer.
     *
     * @param patientId the patient id
     * @param testCode  the test code
     * @return the integer
     */
    @Query("SELECT COUNT(r) FROM RlPatientMarkers r " +
            "WHERE r.patientId = :patientId " +
            "AND r.testCode = :testCode " +
            "AND COALESCE(r.resultTypeInd, 'NM') = 'NM'")
    Integer insertMpPatientMarkers(@Param("patientId") String patientId,
                                                     @Param("testCode") String testCode);

    /**
     * Insert patient marker.
     *
     * @param patientId          the patient id
     * @param testCode           the test code
     * @param addedById          the added by id
     * @param modifiedById       the modified by id
     * @param addedDate          the added date
     * @param modifiedDate       the modified date
     * @param addedAtWsNo        the added at ws no
     * @param addedFacilityId    the added facility id
     * @param modifiedAtWsNo     the modified at ws no
     * @param modifiedFacilityId the modified facility id
     */
    @Transactional
    @Modifying
    @Query("INSERT INTO RlPatientMarkers(patientId, testCode, addedById, modifiedById, addedDate, modifiedDate, " +
            "addedAtWsNo, addedFacilityId, modifiedAtWsNo, modifiedFacilityId) " +
            "VALUES (:patientId, :testCode, :addedById, :modifiedById, :addedDate, :modifiedDate, " +
            ":addedAtWsNo, :addedFacilityId, :modifiedAtWsNo, :modifiedFacilityId)")
    void insertPatientMarker(@Param("patientId") String patientId,
                             @Param("testCode") String testCode,
                             @Param("addedById") String addedById,
                             @Param("modifiedById") String modifiedById,
                             @Param("addedDate") LocalDateTime addedDate,
                             @Param("modifiedDate") LocalDateTime modifiedDate,
                            @Param("addedAtWsNo") String addedAtWsNo,
                             @Param("addedFacilityId") String addedFacilityId,
                             @Param("modifiedAtWsNo") String modifiedAtWsNo,
                             @Param("modifiedFacilityId") String modifiedFacilityId);

    /**
     * Count by patient id and test code and result type ind rc long.
     *
     * @param patientId the patient id
     * @param testCode  the test code
     * @return the long
     */
    @Query("SELECT COUNT(r) FROM RlPatientMarkers r " +
            "WHERE r.patientId = :patientId " +
            "AND r.testCode = :testCode " +
            "AND COALESCE(r.resultTypeInd, 'NM') = 'RC' ")
    long countByPatientIdAndTestCodeAndResultTypeIndRC(String patientId, String testCode);

    /**
     * Insert patient marker with result type ind.
     *
     * @param patientId          the patient id
     * @param testCode           the test code
     * @param resultTypeInd      the result type ind
     * @param addedById          the added by id
     * @param modifiedById       the modified by id
     * @param addedDate          the added date
     * @param modifiedDate       the modified date
     * @param addedAtWsNo        the added at ws no
     * @param addedFacilityId    the added facility id
     * @param modifiedAtWsNo     the modified at ws no
     * @param modifiedFacilityId the modified facility id
     */
    @Transactional
    @Modifying
    @Query("INSERT INTO RlPatientMarkers(patientId, testCode, resultTypeInd, addedById, modifiedById, addedDate, modifiedDate, " +
            "addedAtWsNo, addedFacilityId, modifiedAtWsNo, modifiedFacilityId) " +
            "VALUES (:patientId, :testCode, :resultTypeInd, :addedById, :modifiedById, :addedDate, :modifiedDate, " +
            ":addedAtWsNo, :addedFacilityId, :modifiedAtWsNo, :modifiedFacilityId)")
    void insertPatientMarkerWithResultTypeInd(@Param("patientId") String patientId,
                                              @Param("testCode") String testCode,
                                              @Param("resultTypeInd") String resultTypeInd,
                                              @Param("addedById") String addedById,
                                              @Param("modifiedById") String modifiedById,
                                              @Param("addedDate") LocalDateTime addedDate,
                                              @Param("modifiedDate") LocalDateTime modifiedDate,
                                              @Param("addedAtWsNo") String addedAtWsNo,
                                              @Param("addedFacilityId") String addedFacilityId,
                                             @Param("modifiedAtWsNo") String modifiedAtWsNo,
                                              @Param("modifiedFacilityId") String modifiedFacilityId);
}