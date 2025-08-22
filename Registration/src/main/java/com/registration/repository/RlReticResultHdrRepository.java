package com.registration.repository;

import com.registration.model.RlReticResultHdr;
import com.registration.model.compositekeys.RlReticResultHdrId;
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
public interface RlReticResultHdrRepository extends JpaRepository<RlReticResultHdr, RlReticResultHdrId> {

  @Query("SELECT 'Y' " +
      "FROM RlReticResultHdr r " +
      "WHERE r.id.patientId = :patientId " +
      "AND r.id.specimenNo = :specimenNo")
  String findRetiRequestFound(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo);

  @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM RlReticResultHdr r WHERE r.id.patientId = :patientId AND r.id.specimenNo = :specimenNo")
  boolean existsByPatientIdAndSpecimenNo(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo);


}