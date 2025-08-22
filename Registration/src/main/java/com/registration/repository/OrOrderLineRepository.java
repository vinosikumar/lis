package com.registration.repository;

import com.registration.model.OrOrderLine;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The interface Or order line repository.
 */
@Repository
public interface OrOrderLineRepository extends JpaRepository<OrOrderLine, String> {

   @Modifying
   @Transactional
   @Query(value = """
        UPDATE OR_ORDER_LINE
        SET 
            accession_num = TO_CHAR(:specimenNo)
        WHERE 
            ORDER_ID = :orderId
            AND ORDER_TYPE_CODE = :orderTypeCode
    """, nativeQuery = true)
   void UpdateOrderId(@Param("specimenNo") String specimenNo,
                      @Param("orderId") String orderId,
                      @Param("orderTypeCode") String orderTypeCode);


   /**
   * Check order status code list.
   *
   * @param vStatusType the v status type
   * @return the list
   */
   @Query(value = "SELECT o.order_status_code, 'Y' " +
           "FROM OR_ORDER_STATUS_CODE o " +
           "WHERE o.order_status_type = :vStatusType", nativeQuery = true)
   List<Object[]> checkOrderStatusCode(@Param("vStatusType") String vStatusType);

   @Query(value = "SELECT * FROM OR_ORDER_LINE " +
           "WHERE ORDER_ID = :orderId " +
           "AND ORDER_TYPE_CODE = :orderTypeCode " +
           "AND ORDER_CATALOG_CODE = :orderCatalogCode " +
           "AND ORDER_LINE_STATUS NOT IN ( " +
           "   SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
           "   WHERE ORDER_STATUS_TYPE IN ('93','96','99') " +
           ") " +
           "FOR UPDATE OF ORDER_LINE_STATUS",
           nativeQuery = true)
   OrOrderLine findByOrderIdAndOrderTypeCodeAndOrderCatalogCodeForUpdate(
           @Param("orderId") String orderId,
           @Param("orderTypeCode") String orderTypeCode,
           @Param("orderCatalogCode") String orderCatalogCode
   );

   @Modifying
   @Query(value = "UPDATE OR_ORDER_LINE " +
           "SET accession_num = TO_CHAR(:specimenNo), " +
           "    ORDER_LINE_STATUS = :mordStatus, " +
           "    result_line_status = :mordStatus, " +
           "    modified_by_id = :user, " +
           "    modified_date = SYSDATE " +
           "WHERE ORDER_ID = :orderId " +
           "AND ORDER_TYPE_CODE = :orderTypeCode " +
           "AND ORDER_CATALOG_CODE = :orderCatalog " +
           "AND ORDER_LINE_STATUS NOT IN ( " +
           "   SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
           "   WHERE ORDER_STATUS_TYPE IN ('93','96','99') " +
           ")",
           nativeQuery = true)
   void updateOrderLinesWithSpecimen(@Param("specimenNo") String specimenNo,
                                     @Param("mordStatus") String mordStatus,
                                     @Param("user") String user,
                                     @Param("orderId") String orderId,
                                     @Param("orderTypeCode") String orderTypeCode,
                                     @Param("orderCatalog") String orderCatalog);

   @Modifying
   @Query(value = "UPDATE OR_ORDER_LINE " +
           "SET   ORDER_LINE_STATUS = :mordStatus, " +
           "    result_line_status = :mordStatus, " +
           "    modified_by_id = :user, " +
           "    modified_date = SYSDATE " +
           "WHERE ORDER_ID = :orderId " +
           "AND ORDER_TYPE_CODE = :orderTypeCode " +
           "AND ORDER_CATALOG_CODE = :orderCatalog " +
           "AND ORDER_LINE_STATUS NOT IN ( " +
           "   SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
           "   WHERE ORDER_STATUS_TYPE IN ('93','96','99') " +
           ")",
           nativeQuery = true)
   void updateOrderLinesWithoutSpecimen(@Param("mordStatus") String mordStatus,
                                     @Param("user") String user,
                                     @Param("orderId") String orderId,
                                     @Param("orderTypeCode") String orderTypeCode,
                                     @Param("orderCatalog") String orderCatalog);

   @Query(value = "SELECT COUNT(1) FROM OR_ORDER_LINE WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode AND ORDER_LINE_STATUS NOT IN (SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_TYPE IN ('99', '93', '95', '96', '97'))", nativeQuery = true)
   Integer countActiveOrderLines(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

   @Query(value = "SELECT COUNT(1) FROM OR_ORDER_LINE WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode AND ORDER_LINE_STATUS IN (SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_TYPE = '60')", nativeQuery = true)
   Integer countResultedOrderLines(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

   @Query(value = "SELECT COUNT(1) FROM OR_ORDER_LINE WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode AND ORDER_LINE_STATUS IN (SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_TYPE IN ('60', '52'))", nativeQuery = true)
   Integer countProcessedOrderLines(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

   @Query(value = "SELECT ORDER_STATUS_TYPE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_CODE = :statusCode", nativeQuery = true)
   String findOrderStatusTypeByStatusCode(@Param("statusCode") String statusCode);

   @Query("SELECT COALESCE(MAX(o.orderLineNum), 0) FROM OrOrderLine o " +
           "WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode")
   Integer findMaxLineNo(@Param("orderId") String orderId,
                         @Param("orderTypeCode") String orderTypeCode);
   @Query(value = """
        SELECT ol.ORDER_LINE_STATUS, ol.ACCESSION_NUM, ol.CONT_ORDER_IND, ol.PARENT_ORDER_ID 
        FROM OR_ORDER_LINE ol 
        WHERE ol.ORDER_ID = :orderId 
        AND ol.ORDER_TYPE_CODE = :orderTypeCode 
        AND ol.ORDER_CATALOG_CODE = :orderCatalog 
        AND ol.ORDER_LINE_STATUS NOT IN (
            SELECT osc.ORDER_STATUS_CODE 
            FROM OR_ORDER_STATUS_CODE osc 
            WHERE osc.ORDER_STATUS_TYPE IN ('93', '96', '99')
        ) 
        FOR UPDATE OF ol.ORDER_LINE_STATUS
        """, nativeQuery = true)
   Optional<Object[]> findOrderLine(String orderId, String orderTypeCode, String orderCatalog);

   @Modifying
   @Query(value = """
        UPDATE OR_ORDER_LINE 
        SET ACCESSION_NUM = :specimenNo, 
            ORDER_LINE_STATUS = :mordStatus, 
            RESULT_LINE_STATUS = :mordStatus, 
            MODIFIED_BY_ID = :userId, 
            MODIFIED_DATE = SYSDATE 
        WHERE ORDER_ID = :orderId 
        AND ORDER_TYPE_CODE = :orderTypeCode 
        AND ORDER_CATALOG_CODE = :orderCatalog 
        AND ORDER_LINE_STATUS NOT IN (
            SELECT ORDER_STATUS_CODE 
            FROM OR_ORDER_STATUS_CODE 
            WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
        )
        """, nativeQuery = true)
   void updateOrderLineWithSpecimen(String specimenNo, String mordStatus, String orderId,
                                    String orderTypeCode, String orderCatalog, String userId);

   @Modifying
   @Query(value = """
        UPDATE OR_ORDER_LINE 
        SET ORDER_LINE_STATUS = :mordStatus, 
            RESULT_LINE_STATUS = :mordStatus, 
            MODIFIED_BY_ID = :userId, 
            MODIFIED_DATE = SYSDATE ,
            MODIFIED_AT_WS_NO = :modifiedAtWsNo
        WHERE ORDER_ID = :orderId 
        AND ORDER_TYPE_CODE = :orderTypeCode 
        AND ORDER_CATALOG_CODE = :orderCatalog 
        AND ORDER_LINE_STATUS NOT IN (
            SELECT ORDER_STATUS_CODE 
            FROM OR_ORDER_STATUS_CODE 
            WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
        )
        """, nativeQuery = true)
   void updateOrderLine(String mordStatus, String orderId, String orderTypeCode, String orderCatalog, String userId, String modifiedAtWsNo);

   /**
    * Updates the billed status of an order line.
    * Equivalent to the UPDATE_ORDER_LINE_BILLED_YN PL/SQL procedure.
    *
    * @param orderId The order ID
    * @param orderTypeCode The order type code
    * @param catalogCode The catalog code (test code)
    * @param billedYn The billed status (Y/N)
    * @return The number of rows updated
    */
   @Modifying
   @Transactional
   @Query(value = "UPDATE OR_ORDER_LINE SET BILLED_YN = :billedYn " +
           "WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode " +
           "AND ORDER_CATALOG_CODE = :catalogCode", nativeQuery = true)
   int updateBilledStatus(
           @Param("orderId") String orderId,
           @Param("orderTypeCode") String orderTypeCode,
           @Param("catalogCode") String catalogCode,
           @Param("billedYn") String billedYn
   );

   @Query(value = "SELECT BILLED_YN FROM OR_ORDER_LINE WHERE ORDER_ID = :orderId and ORDER_CATALOG_CODE = :orderCatalogCode ", nativeQuery = true)
   String getBilledStatusByOrderId(@Param("orderId") String orderId, @Param("orderCatalogCode") String orderCatalogCode);
   
   Optional<OrOrderLine> findByOrderId(String orderId);

   @Query(value = "SELECT * FROM OR_ORDER_LINE " +
           "WHERE ORDER_ID = :orderId " +
           "AND ORDER_TYPE_CODE = :orderTypeCode " ,
           nativeQuery = true)
   OrOrderLine findByOrderIdAndOrderTypeCodeAndOrderCatalogCodeNotInstatusCode(
           @Param("orderId") String orderId,
           @Param("orderTypeCode") String orderTypeCode
   );


 }