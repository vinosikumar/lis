package com.acknowledge.repository;

import com.acknowledge.model.OrOrderLine;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

/**
 * The interface Or order line repository.
 */
public interface OrOrderLineRepository extends JpaRepository<OrOrderLine, String> {

    /**
     * Gets order line values.
     *
     * @param orderTypeCode    the order type code
     * @param orderCatalogCode the order catalog code
     * @param orderId          the order id
     * @return the order line values
     */
    @Query(value = "SELECT * FROM OR_ORDER_LINE " +
            "   WHERE ORDER_ID = :orderId " +
            "   AND ORDER_TYPE_CODE = :orderTypeCode " +
            "   AND ORDER_CATALOG_CODE = :orderCatalogCode" +
            "   AND ORDER_LINE_STATUS NOT IN (SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
            "   WHERE ORDER_STATUS_TYPE IN ('93','96','99'))", nativeQuery = true)
    OrOrderLine getOrderLineValues(@Param("orderTypeCode")String orderTypeCode,
                                   @Param("orderCatalogCode")String orderCatalogCode,
                                   @Param("orderId") String orderId);

    /**
     * Update order line.
     *
     * @param vSpecimenNo    the v specimen no
     * @param mordStatus     the mord status
     * @param vOrderId       the v order id
     * @param vOrderTypeCode the v order type code
     * @param vOrderCatalog  the v order catalog
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE OR_ORDER_LINE
            SET 
                accession_num = TO_CHAR(:vSpecimenNo),
                ORDER_LINE_STATUS = :mordStatus,
                result_line_status = :mordStatus,
                modified_by_id = :userId,
                modified_date = :modifiedDate
            WHERE 
                ORDER_ID = :vOrderId
                AND ORDER_TYPE_CODE = :vOrderTypeCode
                AND ORDER_CATALOG_CODE = :vOrderCatalog
                AND ORDER_LINE_STATUS NOT IN (
                    SELECT ORDER_STATUS_CODE 
                    FROM OR_ORDER_STATUS_CODE
                    WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
                )
            """, nativeQuery = true)
    void updateOrderLine(
            @Param("vSpecimenNo") String vSpecimenNo,
            @Param("mordStatus") String mordStatus,
            @Param("vOrderId") String vOrderId,
            @Param("vOrderTypeCode") String vOrderTypeCode,
            @Param("vOrderCatalog") String vOrderCatalog,
            @Param("userId") String userId,
            @Param("modifiedDate") LocalDateTime modifiedDate
    );

    /**
     * Update order line status.
     *
     * @param mordStatus     the mord status
     * @param vOrderId       the v order id
     * @param vOrderTypeCode the v order type code
     * @param vOrderCatalog  the v order catalog
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE OR_ORDER_LINE
            SET 
                ORDER_LINE_STATUS = :mordStatus,
                result_line_status = :mordStatus,
                modified_by_id = :userId,
                modified_date = :modifiedDate
            WHERE 
                ORDER_ID = :vOrderId
                AND ORDER_TYPE_CODE = :vOrderTypeCode
                AND ORDER_CATALOG_CODE = :vOrderCatalog
                AND ORDER_LINE_STATUS NOT IN (
                    SELECT ORDER_STATUS_CODE 
                    FROM OR_ORDER_STATUS_CODE
                    WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
                )
            """, nativeQuery = true)
    void updateOrderLineStatus(
            @Param("mordStatus") String mordStatus,
            @Param("vOrderId") String vOrderId,
            @Param("vOrderTypeCode") String vOrderTypeCode,
            @Param("vOrderCatalog") String vOrderCatalog,
            @Param("userId") String userId,
            @Param("modifiedDate") LocalDateTime modifiedDate
    );
}