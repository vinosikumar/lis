package com.registration.repository;

import com.registration.model.RlDiffResultHdr;
import com.registration.model.compositekeys.RlDiffResultHdrId;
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
public interface RlDiffResultHdrRepository extends JpaRepository<RlDiffResultHdr, RlDiffResultHdrId> {

  @Query("SELECT 'Y' FROM RlDiffResultHdr r WHERE r.id.patientId = :patientId " +
      "AND r.id.specimenNo = :specimenNo " +
      "AND r.id.operatingFacilityId = :facilityId")
  String checkDiffRequestFound(@Param("patientId") String patientId,
                               @Param("specimenNo") String specimenNo,
                               @Param("facilityId") String facilityId);

}