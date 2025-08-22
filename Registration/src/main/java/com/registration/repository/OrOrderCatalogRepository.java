package com.registration.repository;

import com.registration.dto.DuplicateCheckDetailsDTO;
import com.registration.dto.GetOrAheadDetailsDTO;
import com.registration.dto.OrderCatalogForTestCodeDescriptionDTO;
import com.registration.dto.OrderCatalogForTestCodeDescriptionDTO;
import com.registration.model.OrOrderCatalog;
import java.util.List;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrOrderCatalogRepository extends JpaRepository<OrOrderCatalog, String> {

  Optional<OrOrderCatalog> findByContrModIdAndContrMsrPanelIdAndOrderCategory(
      String contrModId, String contrMsrPanelId, String orderCategory);

  OrOrderCatalog findByOrderCatalogCode(String orderCatalogCode);

  @Query("SELECT oc.contrMsrPanelId FROM OrOrderCatalog oc " +
      "WHERE oc.orderCatalogCode = :orderCatalogCode " +
      "AND oc.orderCategory = :orderCategory " +
      "AND oc.contrModId = :contrModId")
  String findTestCodeByCatalogCodeAndCategoryAndModId(
      @Param("orderCatalogCode") String orderCatalogCode,
      @Param("orderCategory") String orderCategory,
      @Param("contrModId") String contrModId);

  @Query("SELECT new com.registration.dto.OrderCatalogForTestCodeDescriptionDTO(" +
      "COALESCE(oc.chkForDuplBehindPeriod, 0), " +  // ✅ Handle Integer null values
      "COALESCE(oc.chkForDuplBehindUnit, ''), " +
      "COALESCE(oc.chkForDuplBehindAction, ''), " +
      "COALESCE(oc.deptOnly, 'N'), " +
      "COALESCE(oc.bill, 'N')) " +
      "FROM OrOrderCatalog oc " +
      "WHERE oc.orderCatalogCode = :orderCatalogCode")
  OrderCatalogForTestCodeDescriptionDTO findOrderCatalogByCode(
      @Param("orderCatalogCode") String orderCatalogCode);

  @Query("SELECT new com.registration.dto.OrderCatalogForTestCodeDescriptionDTO(" +
      "COALESCE(oc.chkForDuplBehindPeriod, 0), " +  // Handle Integer null values
      "COALESCE(oc.chkForDuplBehindUnit, ''), " +  // Handle String null values
      "COALESCE(oc.chkForDuplBehindAction, ''), " +
      "COALESCE(oc.deptOnly, 'N'), " +  // Ensure deptOnly is never null
      "'Y') " +  // Hardcoded 'Y' for bill
      "FROM OrOrderCatalog oc " +
      "WHERE oc.orderCatalogCode = :orderCatalogCode")
  OrderCatalogForTestCodeDescriptionDTO findOrderCatalogByCodeWithoutBillYn(
      @Param("orderCatalogCode") String orderCatalogCode);

  @Query("SELECT o.orderCatalogCode " +
      "FROM OrOrderCatalog o " +
      "WHERE o.contrMsrPanelId = :testCode " +
      "AND o.contrModId = 'RL' " +
      "AND o.orderCategory = 'LB'")
  String findOrderCatalog(@Param("testCode") String testCode);

  @Query(value = "SELECT CANCEL_CODE, LONG_DESC FROM RL_CANCELLATION_CODE " +
      "WHERE NVL(REASON_FOR_ORD_DISC_CAN_IND, '!') = 'S' " +
      "AND NVL(STATUS, '!') <> 'S'", nativeQuery = true)
  List<Object[]> findCancelCodeForSuspend();

    @Query("SELECT new com.registration.dto.GetOrAheadDetailsDTO( " +
            "oc.orderCatalogCode, " +
            "COALESCE(oc.chkForDupl, 'N'), " +
            "oc.chkForDuplStatus, " +
            "oc.chkForDuplBehindAction, " +
            "oc.chkForDuplBehindUnit, " +
            "oc.chkForDuplBehindPeriod, " +
            "oc.chkForDuplAheadAction, " +
            "oc.chkForDuplAheadUnit, " +
            "oc.chkForDuplAheadPeriod) " +
            "FROM OrOrderCatalog oc " +
            "WHERE oc.contrMsrPanelId = :itemCode " +
            "AND oc.contrModId = 'RL' " +
            "AND oc.orderCategory = 'LB'")
    Optional<GetOrAheadDetailsDTO> findOrderCatalogByItemCode(@Param("itemCode") String itemCode);

    @Query(value = """
                SELECT order_catalog_code
                FROM OR_ORDER_CATALOG
                WHERE contr_msr_panel_id = :vTestCode
                  AND order_category = 'LB'
                  AND contr_mod_id = 'RL'
            """, nativeQuery = true)
    String findOrderCatalogCode(@Param("vTestCode") String vTestCode);

    @Query("SELECT new com.registration.dto.DuplicateCheckDetailsDTO(" +
            "o.chkForDuplBehindPeriod, " +
            "o.chkForDuplBehindUnit, " +
            "o.chkForDuplBehindAction, " +
            "COALESCE(o.deptOnly, 'N')) " +
            "FROM OrOrderCatalog o " +
            "WHERE o.orderCatalogCode = :orderCatalogCode")
    DuplicateCheckDetailsDTO findDuplicateCheckDetails(@Param("orderCatalogCode") String orderCatalogCode);

    @Query(value = """
        SELECT COUNT(1)
        FROM BT_PRODUCT_MAST A
        JOIN OR_ORDER_CATALOG B ON A.PRODUCT_CODE = B.CONTR_MSR_PANEL_ID
        JOIN OR_ORDER_LINE C ON B.ORDER_CATALOG_CODE = C.ORDER_CATALOG_CODE
        WHERE C.ORDER_ID = :orderId
        AND B.ORDER_CATEGORY = 'LB'
        AND B.CONTR_MOD_ID = 'BT'
        AND COALESCE(B.BYPASS_BLD_CONF_YN, 'N') = 'N'
        AND C.ORDER_LINE_STATUS NOT IN (
            SELECT ORDER_STATUS_CODE
            FROM OR_ORDER_STATUS_CODE
            WHERE ORDER_STATUS_TYPE IN ('99', '93', '95', '96', '97')
        )
        """, nativeQuery = true)
    int findConfCnt(@Param("orderId") String orderId);

    @Query(value = "SELECT e.episode_type " +
            "FROM MP_EPISODE_TYPE_VW e " +
            "WHERE e.patient_class = ( " +
            "   SELECT DISTINCT a.patient_class " +
            "   FROM OR_ORDER_HIS_VW a, OR_ORDER_LINE_HIS_VW b " +
            "   WHERE a.order_id = b.order_id " +
            "   AND b.accession_num = :specimenNo " +
            "   AND COALESCE(a.performing_facility_id, a.ordering_facility_id) = :facilityId " +
            ")",
            nativeQuery = true)
    String findEpisodeTypeBySpecimenAndFacility(@Param("specimenNo") String specimenNo,
                                                @Param("facilityId") String facilityId);

    @Query(value = """
        SELECT order_line_num
        FROM OR_ORDER_LINE_HIS_VW
        WHERE order_id = :orderId
        AND order_catalog_code = :testCode
        AND ORDER_LINE_STATUS NOT IN (
            SELECT ORDER_STATUS_CODE 
            FROM OR_ORDER_STATUS_CODE 
            WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
        )
        """, nativeQuery = true)
    int findMaxOrderLineNum(@Param("orderId") String orderId, @Param("testCode") String testCode);

    @Query(value = """
        SELECT order_line_num
        FROM OR_ORDER_LINE_HIS_VW
        WHERE order_type_code = :orderTypeCode
        AND order_id = :orderId
        AND order_catalog_code = :testCode
        AND ORDER_LINE_STATUS NOT IN (
            SELECT ORDER_STATUS_CODE 
            FROM OR_ORDER_STATUS_CODE 
            WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
        )
        """, nativeQuery = true)
    int findMaxOrderLineNum(
            @Param("orderTypeCode") String orderTypeCode,
            @Param("orderId") String orderId,
            @Param("testCode") String testCode
    );

    @Query("SELECT oc.orderCatalogCode FROM OrOrderCatalog oc " +
            "WHERE oc.contrMsrPanelId = :productCode " +
            "AND oc.orderCategory = :orderCategory " +
            "AND oc.contrModId = :contrModId")
    Optional<String> findOrderCatalogCodeByProductCodeAndCategoryAndModule(
            @Param("productCode") String productCode,
            @Param("orderCategory") String orderCategory,
            @Param("contrModId") String contrModId);

  @Query(value = """
    SELECT COUNT(1)
    FROM or_order_format_hdr A, or_order_format_dtl B 
    WHERE A.format_level = 'L'
    AND A.order_category = 'LB'
    AND A.order_type_code = :orderTypeCode
    AND (A.order_catalog_code = '*ALL'
         OR EXISTS (SELECT 'x' 
                   FROM or_order_line_his_vw X
                   WHERE X.order_catalog_code = A.order_catalog_code
                   AND X.order_id = :orderId))
    AND B.field_or_template_mnemonic IN ('NO_OF_BLOCKS')
    AND A.format_id = B.format_id
""", nativeQuery = true)
  Integer countBlocksFlexForTest(
          @Param("orderTypeCode") String orderTypeCode,
          @Param("orderId") String orderId
  );

  @Query(value = """
              SELECT C.order_id,
                     C.accession_num,
                     C.order_line_num,
                     C.order_catalog_code,
                     B.test_code,
                     B.seq_no
              FROM or_order_catalog A,
                   rl_test_code B,
                   or_order_line_his_vw C
              WHERE C.ORDER_ID = :orderId
                AND C.order_line_status IN (
                    SELECT order_status_code
                    FROM or_order_status_code
                    WHERE order_status_type NOT IN (:pOrdStatus1, :pOrdStatus2, :pOrdStatus3)
                )
                AND C.order_catalog_code = A.order_catalog_code
                AND A.contr_msr_panel_id = B.test_code
                AND A.contr_mod_id = 'RL'
              ORDER BY 
                CASE WHEN :sortBySeqFirst = TRUE THEN B.seq_no ELSE C.order_line_num END, 
                CASE WHEN :sortBySeqFirst = TRUE THEN C.order_line_num ELSE B.seq_no END
          """, nativeQuery = true)
  List<Object[]> findOrderDetails(
          @Param("orderId") String orderId,
          @Param("pOrdStatus1") String pOrdStatus1,
          @Param("pOrdStatus2") String pOrdStatus2,
          @Param("pOrdStatus3") String pOrdStatus3,
          @Param("sortBySeqFirst") boolean sortBySeqFirst
  );
  
  @Query(value = "SELECT ENCOUNTER_ID FROM OR_ORDER_HIS_VW WHERE ORDER_ID = :orderId", nativeQuery = true)
  Long findEncounterIdByOrderId(@Param("orderId") String orderId);
}