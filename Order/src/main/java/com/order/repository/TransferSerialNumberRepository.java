package com.order.repository;

import com.order.model.Visitno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferSerialNumberRepository extends JpaRepository<Visitno, Long> {

  @Query(
      value =
          "SELECT COALESCE(MAX(t.TRN_SRL_NUM),1) "
              + // Changed default from 0 to 1 to handle cases where no transfer serial number
                // exists
              "FROM IP_ADT_TRN_HIS_VW t "
              + "WHERE t.FACILITY_ID = COALESCE(:facilityId, :parameterFacilityId) "
              + "AND t.EPISODE_ID = :episodeId "
              + "AND t.PATIENT_ID = :patientId "
              + "AND COALESCE(t.TRN_CODE, 'X') != 'D' "
              + "AND COALESCE(t.ADT_TRN_STATUS, '0') != '9'",
      nativeQuery = true)
  String findMaxTrnSrlNum(
      @Param("facilityId") String facilityId,
      @Param("parameterFacilityId") String parameterFacilityId,
      @Param("episodeId") Long episodeNo,
      @Param("patientId") String patientId);
}
