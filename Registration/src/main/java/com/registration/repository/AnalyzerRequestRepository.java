package com.registration.repository;

import com.registration.model.AnalyzerRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface AnalyzerRequestRepository extends JpaRepository<AnalyzerRequest, String> {

  @Modifying
  @Transactional
  @Query(value = """
        INSERT INTO RL_ANALYZER_REQUESTS
            (operating_facility_id, instrument_code, specimen_no, section_code, foreground_flag,
             added_at_ws_no, added_facility_id, modified_at_ws_no, modified_facility_id)
        VALUES
            (:facilityId, :instrumentCode, :specimenNo, :sectionCode, 'P',
             :wsNo, :facilityId, :wsNo, :facilityId)
        """, nativeQuery = true)
  void insertAnalyzerRequest(
      @Param("facilityId") String facilityId,
      @Param("instrumentCode") String instrumentCode,
      @Param("specimenNo") Long specimenNo,
      @Param("sectionCode") String sectionCode,
      @Param("wsNo") String wsNo
  );

}