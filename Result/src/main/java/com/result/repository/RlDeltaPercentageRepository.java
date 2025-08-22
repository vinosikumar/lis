package com.result.repository;

import com.result.dto.DeltaCommentsDTO;
import com.result.model.RlDeltaPercentage;
import com.result.model.compositekeys.RlDeltaPercentageId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface RlDeltaPercentageRepository extends JpaRepository<RlDeltaPercentage, RlDeltaPercentageId> {

    @Query("SELECT r.modifiedDate, COALESCE(r.prevDeltaResult, '0') " +
            "FROM RlDeltaPercentage r " +
            "WHERE r.id.patientId = :patientId " +
            "AND r.id.testCode = :testCode " +
            "AND r.modifiedDate = (SELECT MAX(r2.modifiedDate) FROM RlDeltaPercentage r2 " +
            "                      WHERE r2.id.patientId = :patientId " +
            "                      AND r2.id.testCode = :testCode)")
    List<Object[]> findLatestModifiedDateAndPrevDeltaResult(@Param("patientId") String patientId,
                                                            @Param("testCode") String testCode);

    @Modifying
    @Transactional
    @Query("UPDATE RlDeltaPercentage r " +
            "SET r.prevDeltaResult = :deltaResult, " +
            "r.specimenDate = :specDate, " +
            "r.modifiedById = :modifiedById, " +
            "r.modifiedDate = :modifiedDate, " +
            "r.modifiedAtWsNo = :wsNo, " +
            "r.modifiedFacilityId = :facilityId " +
            "WHERE r.id.patientId = :patientId AND r.id.testCode = :testCode")
    void updateDeltaDetailsForDeltaReview(@Param("patientId") String patientId,
                                          @Param("testCode") String testCode,
                                          @Param("deltaResult") String deltaResult,
                                          @Param("specDate") Date specDate,
                                          @Param("modifiedById") String modifiedById,
                                          @Param("modifiedDate") Date modifiedDate,
                                          @Param("wsNo") String wsNo,
                                          @Param("facilityId")String facilityId);


    @Query("SELECT NEW com.result.dto.DeltaCommentsDTO(r.modifiedDate, r.resultCommentCode1, " +
            "r.resultCommentCode2, r.resultCommentCode3, r.resultCommentCode4) " +
            "FROM RlDeltaPercentage r " +
            "WHERE r.id.patientId = :patientId " +
            "AND r.id.testCode = :testCode " +
            "AND r.modifiedDate = (SELECT MAX(r2.modifiedDate) FROM RlDeltaPercentage r2 " +
            "                      WHERE r2.id.patientId = :patientId AND r2.id.testCode = :testCode)")
    Optional<DeltaCommentsDTO> findLatestDeltaDetails(@Param("patientId") String patientId,
                                                      @Param("testCode") String testCode);

    @Modifying
    @Transactional
    @Query("UPDATE RlDeltaPercentage r " +
            "SET r.resultCommentCode1 = :code1, " +
            "r.resultCommentCode2 = :code2, " +
            "r.resultCommentCode3 = :code3, " +
            "r.resultCommentCode4 = :code4, " +
            "r.specimenDate = :specimenDate, " +
            "r.modifiedById = :user, " +
            "r.modifiedDate = :modifiedDate, " +
            "r.modifiedAtWsNo = :wsNo, " +
            "r.modifiedFacilityId = :facilityId " +
            "WHERE r.id.patientId = :patientId " +
            "AND r.id.testCode = :testCode")
    void updateDeltaPercentageForDeltaDetailComments(
            @Param("code1") String code1,
            @Param("code2") String code2,
            @Param("code3") String code3,
            @Param("code4") String code4,
            @Param("specimenDate") Date specimenDate,
            @Param("user") String user,
            @Param("modifiedDate") Date modifiedDate,
            @Param("wsNo") String wsNo,
            @Param("facilityId") String facilityId,
            @Param("patientId") String patientId,
            @Param("testCode") String testCode);

    @Query("SELECT modifiedDate " +
            "FROM RlDeltaPercentage r " +
            "WHERE r.id.patientId = :patientId " +
            "AND r.id.testCode = :testCode " +
            "AND r.modifiedDate = (SELECT MAX(r2.modifiedDate) FROM RlDeltaPercentage r2 " +
            "                      WHERE r2.id.patientId = :patientId AND r2.id.testCode = :testCode)")
    Date getModifiedDate(@Param("patientId") String patientId,
                         @Param("testCode") String testCode);


}
