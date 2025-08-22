package com.acknowledge.repository;

import com.acknowledge.model.RlDiffResultHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * The interface Rl diff result hdr repository.
 */
@Repository
public interface RlDiffResultHdrRepository extends JpaRepository<RlDiffResultHdr, String> {

  /**
   * Check diff request found string.
   *
   * @param patientId  the patient id
   * @param specimenNo the specimen no
   * @param facilityId the facility id
   * @return the string
   */
  @Query("SELECT 'Y' FROM RlDiffResultHdr r WHERE r.patientId = :patientId " +
      "AND r.specimenNo = :specimenNo " +
      "AND r.operatingFacilityId = :facilityId")
  String checkDiffRequestFound(@Param("patientId") String patientId,
                               @Param("specimenNo") String specimenNo,
                               @Param("facilityId") String facilityId);

  /**
   * Insert diff result hdr.
   *
   * @param facilityId       the facility id
   * @param patientId        the patient id
   * @param specimenNo       the specimen no
   * @param specRegdDateTime the spec regd date time
   * @param wsNo             the ws no
   * @param user             the user
   * @param sysDate          the sys date
   */
  @Modifying
  @Transactional
  @Query("INSERT INTO RlDiffResultHdr (operatingFacilityId, patientId, specimenNo, specRegdDateTime, addedById, addedDate, modifiedById, modifiedDate, cancelledYn, addedAtWsNo, addedFacilityId, modifiedAtWsNo, modifiedFacilityId) " +
      "VALUES (:facilityId, :patientId, :specimenNo, :specRegdDateTime, :user, :sysDate, :user, :sysDate, 'N', :wsNo, :facilityId, :wsNo, :facilityId)")
  void insertDiffResultHdr(@Param("facilityId") String facilityId,
                           @Param("patientId") String patientId,
                           @Param("specimenNo") String specimenNo,
                           @Param("specRegdDateTime") LocalDateTime specRegdDateTime,
                           @Param("wsNo") String wsNo,
                           @Param("user") String user,
                           @Param("sysDate") LocalDateTime sysDate);

}