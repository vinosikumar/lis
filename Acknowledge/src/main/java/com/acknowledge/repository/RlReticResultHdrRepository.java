package com.acknowledge.repository;

import com.acknowledge.model.RlReticResultHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * The interface Rl retic result hdr repository.
 */
@Repository
public interface RlReticResultHdrRepository extends JpaRepository<RlReticResultHdr, String> {

  /**
   * Find reti request found string.
   *
   * @param patientId  the patient id
   * @param specimenNo the specimen no
   * @return the string
   */
  @Query("SELECT 'Y' " +
      "FROM RlReticResultHdr r " +
      "WHERE r.patientId = :patientId " +
      "AND r.specimenNo = :specimenNo")
  String findRetiRequestFound(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo);

  /**
   * Insert record.
   *
   * @param facilityId       the facility id
   * @param patientId        the patient id
   * @param specimenNo       the specimen no
   * @param specRegdDateTime the spec regd date time
   */
  @Modifying
  @Transactional
  @Query("INSERT INTO RlReticResultHdr (operatingFacilityId, patientId, specimenNo, specRegdDateTime, cancelledYn) " +
      "VALUES (:facilityId, :patientId, :specimenNo, :specRegdDateTime, 'N')")
  void insertRecord(@Param("facilityId") String facilityId,
                    @Param("patientId") String patientId,
                    @Param("specimenNo") Long specimenNo,
                    @Param("specRegdDateTime") LocalDateTime specRegdDateTime);

}