package com.registration.repository;

import com.registration.dto.NeonateMotherSpecimenDTO;
import com.registration.model.NeonateMotherSpecimen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NeonateMotherSpecimenRepository extends JpaRepository<NeonateMotherSpecimen, Long> {

  @Query("SELECT new com.registration.dto.NeonateMotherSpecimenDTO(" +
      "n.operatingFacilityId, n.orderId, n.orderTypeCode, n.specimenNo, n.nnSpecimenNo, " +
      "n.patientId, n.specimenCollectDateTime, n.cancelledYn, n.nnSpecimenNoYn) " +
      "FROM NeonateMotherSpecimen n " +
      "WHERE n.orderId = :orderId " +
      "AND n.orderTypeCode = :orderTypeCode " +
      "AND n.operatingFacilityId = :facilityId " +
      "AND n.specimenNo <> n.nnSpecimenNo " +
      "AND n.specimenNo IS NULL " +
      "AND COALESCE(n.cancelledYn, 'N') <> 'Y'")
  List<NeonateMotherSpecimenDTO> findCustomSpecimens(
      @Param("orderId") String orderId,
      @Param("orderTypeCode") String orderTypeCode,
      @Param("facilityId") String facilityId
  );

  @Modifying
  @Query("UPDATE NeonateMotherSpecimen n " +
      "SET n.specimenNo = CASE WHEN n.specimenNo IS NULL THEN :headerSpecimenNo ELSE n.specimenNo END, " +
      "n.nnSpecimenNo = CASE WHEN n.nnSpecimenNo IS NULL THEN :headerSpecimenNo ELSE n.nnSpecimenNo END " +
      "WHERE n.orderId = :orderId " +
      "AND n.orderTypeCode = :orderTypeCode " +
      "AND n.operatingFacilityId = :facilityId " +
      "AND n.nnSpecimenNoYn = 'Y'")
  void updateSpecimenNoForNeonateY(
      @Param("headerSpecimenNo") Long headerSpecimenNo,
      @Param("orderId") String orderId,
      @Param("orderTypeCode") String orderTypeCode,
      @Param("facilityId") String facilityId
  );

  @Modifying
  @Query("UPDATE NeonateMotherSpecimen n " +
      "SET n.specimenNo = CASE WHEN n.specimenNo IS NULL THEN :specimenNo ELSE n.specimenNo END, " +
      "n.nnSpecimenNo = CASE WHEN n.nnSpecimenNo IS NULL THEN :headerSpecimenNo ELSE n.nnSpecimenNo END " +
      "WHERE n.orderId = :orderId " +
      "AND n.orderTypeCode = :orderTypeCode " +
      "AND n.operatingFacilityId = :facilityId " +
      "AND n.nnSpecimenNoYn = 'N'")
  void updateSpecimenNoForNeonateN(
      @Param("specimenNo") Long specimenNo,
      @Param("headerSpecimenNo") Long headerSpecimenNo,
      @Param("orderId") String orderId,
      @Param("orderTypeCode") String orderTypeCode,
      @Param("facilityId") String facilityId
  );

  @Query(value = " SELECT source_code,consultant_code,'Y' " +
          "  FROM   BT_PARAM ", nativeQuery = true)
  Object[] getBtParamValues();

  /**
   * Finds the mother patient ID from RL_NEONATE_MOTHER_SPECIMENS table.
   * 
   * @param orderId The order ID
   * @param orderTypeCode The order type code
   * @return The patient ID of the mother
   */
  @Query(value = """
      SELECT PATIENT_ID 
      FROM RL_NEONATE_MOTHER_SPECIMENS 
      WHERE ORDER_ID = :orderId 
      AND ORDER_TYPE_CODE = :orderTypeCode 
      AND NVL(NN_SPECIMEN_NO_YN, 'N') <> 'Y' 
      AND NVL(CANCELLED_YN, 'N') <> 'Y'
      """, nativeQuery = true)
  String findMotherPatientId(
      @Param("orderId") String orderId,
      @Param("orderTypeCode") String orderTypeCode
  );

  /**
   * Finds the mother's name from MP_PATIENT_MAST table.
   * 
   * @param motherPatientId The mother's patient ID
   * @return The mother's short name
   */
  @Query(value = "SELECT SHORT_NAME FROM MP_PATIENT_MAST WHERE PATIENT_ID = :motherPatientId", 
         nativeQuery = true)
  String findMotherNameFromMpPatientMast(@Param("motherPatientId") String motherPatientId);

  /**
   * Finds the mother's name from RL_PATIENT_MAST table.
   * 
   * @param motherPatientId The mother's patient ID
   * @return The mother's short name
   */
  @Query(value = "SELECT SHORT_NAME FROM RL_PATIENT_MAST WHERE PATIENT_ID = :motherPatientId", 
         nativeQuery = true)
  String findMotherNameFromRlPatientMast(@Param("motherPatientId") String motherPatientId);

  @Query(value = " SELECT 'Y' " +
          "      FROM   RL_NEONATE_MOTHER_SPECIMENS " +
          "      WHERE  ORDER_ID = :orderId " +
          "     AND    ORDER_TYPE_CODE = :orderTypeCode " +
          "      AND    NVL(NN_SPECIMEN_NO_YN, 'N') = 'N' " +
          "     AND    NVL(CANCELLED_YN, 'N') <> 'Y' ", nativeQuery = true )
  List<String> getNeonateMotherSpecimen(@Param("orderId") String orderId,
                                        @Param("orderTypeCode")String orderTypeCode);
}