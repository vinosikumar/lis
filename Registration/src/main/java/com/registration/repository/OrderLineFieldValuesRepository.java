package com.registration.repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.registration.dto.FindSampleAssignedDTO;
import com.registration.model.OrderLineFieldValues;

/**
 * The interface Order line field values repository.
 */
@Repository
public interface OrderLineFieldValuesRepository extends
    JpaRepository<OrderLineFieldValues, String> {

  @Query(value =
      "SELECT SPECIMEN_DESC as specDesc, STATUS as status, NVL(no_of_coll_labels, 0) AS no_of_coll_labels "
          + "FROM RL_SPECIMEN_TYPE_CODE_LANG_VW " + "WHERE SPECIMEN_TYPE_CODE = :specimenTypeCode "
          + "AND language_id = :languageId", nativeQuery = true)
  Map<String, Object> findSpecimenDetails(@Param("specimenTypeCode") String specimenTypeCode,
      @Param("languageId") String languageId);

  @Query("SELECT f FROM OrderLineFieldValues f, OrOrderLineHisVw h " +
          "WHERE f.orderId = :orderId AND f.orderLineNum = :orderLineNum " +
          "AND f.orderId = h.orderId AND f.orderLineNum = h.orderLineNum " +
          "AND h.orderLineStatus NOT IN :excludedStatuses " +
          "ORDER BY f.orderLineSeqNum")
  List<OrderLineFieldValues> findOrderLineFieldValuesByOrderIdAndLineNumAndStatus(
          @Param("orderId") String orderId,
          @Param("orderLineNum") Integer orderLineNum,
          @Param("excludedStatuses") List<String> excludedStatuses);

  @Query("SELECT TO_DATE(f.orderLineFieldValue, 'dd/MM/yyyy HH:mm') FROM OrderLineFieldValues f " +
          "WHERE f.orderId = :orderId AND f.orderLineNum = :orderLineNum " +
          "AND f.orderLineFieldMnemonic = 'BLOOD_TRANS_EXP_DATE'")
  Date findTransfusionExpiryDate(
          @Param("orderId") String orderId,
          @Param("orderLineNum") Integer orderLineNum);

  @Query("SELECT new com.registration.dto.FindSampleAssignedDTO(a.orderLineFieldMnemonic, a.orderLineNum, a.orderLineSeqNum, " +
          "SUBSTRING(a.orderLineFieldValue, 1, 50)) " +
          "FROM OrderLineFieldValues a " +
          "WHERE a.orderId = :orderId " +
          "AND a.orderLineFieldMnemonic IN ('ANATOMY_SITE', 'FIXATIVE', 'TISSUE_DESC', 'ANATOMY_SAMPLE_ID', 'NO_OF_BLOCKS') " +
          "ORDER BY a.orderLineSeqNum, a.orderLineFieldMnemonic")
  List<FindSampleAssignedDTO> findOrderLineFieldsByOrderId(@Param("orderId") String orderId);

  @Query("SELECT new com.registration.dto.FindSampleAssignedDTO(a.orderLineFieldMnemonic, a.orderLineNum, a.orderLineSeqNum, " +
          "SUBSTRING(a.orderLineFieldValue, 1, 50)) " +
          "FROM OrderLineFieldValues a " +
          "WHERE a.orderId = :orderId " +
          "AND a.orderLineNum = :orderLineNum " +
          "AND a.orderLineFieldMnemonic IN ('ANATOMY_SITE', 'FIXATIVE', 'TISSUE_DESC', 'ANATOMY_SAMPLE_ID', 'NO_OF_BLOCKS') " +
          "ORDER BY a.orderLineSeqNum, a.orderLineFieldMnemonic")
  List<FindSampleAssignedDTO> findAllOrderLineFieldsByOrderId(@Param("orderId") String orderId, @Param("orderLineNum") Integer orderLineNum);

  @Query("UPDATE OrderLineFieldValues SET orderLineFieldValue = :sampleId WHERE orderId = :orderId AND orderLineNum = :orderLineNum AND orderLineSeqNum = :orderLineSeqNum")
  void updateOrderLineFieldValue(String orderId, Integer orderLineNum, Integer orderLineSeqNum, String sampleId);
}
