package com.registration.repository;

import com.registration.model.OrOrder;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OROrderRepository extends JpaRepository<OrOrder, String> {

    @Query(value = "SELECT * FROM OR_ORDER WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode FOR UPDATE", nativeQuery = true)
    Optional<OrOrder> findByOrderIdAndOrderTypeCode(String orderId, String orderTypeCode);

    @Modifying
    @Transactional
    @Query(value = "UPDATE OR_ORDER SET ORDER_STATUS = :mordStatus, RESULT_STATUS = :mordStatus, " +
            "MODIFIED_BY_ID = :user, MODIFIED_DATE = SYSDATE, MODIFIED_AT_WS_NO = :wsNo WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode", nativeQuery = true)
    void updateOrderStatus(String orderId, String orderTypeCode, String mordStatus, String user, String wsNo);

    @Query("SELECT o FROM OrOrder o WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OrOrder> findByOrderIdAndOrderTypeCodeForUpdate(
            @Param("orderId") String orderId,
            @Param("orderTypeCode") String orderTypeCode
    );
    
    @Modifying
    @Query(value = "UPDATE or_order SET " +
            "CATEGORY_NUMBER = :categoryNumber, " +
            "MODIFIED_BY_ID = :user, " +
            "MODIFIED_DATE = SYSDATE, " +
            "MODIFIED_AT_WS_NO = :wsNo " +
            "WHERE ORDER_ID = :orderId", nativeQuery = true)
    void updateOrderTable(@Param("orderId") String orderId,
                          @Param("categoryNumber") String categoryNumber,
                          @Param("user") String user,
                          @Param("wsNo") String wsNo);
}
