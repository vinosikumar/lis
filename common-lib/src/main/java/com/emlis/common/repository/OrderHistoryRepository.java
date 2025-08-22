package com.emlis.common.repository;


import com.emlis.common.model.OrderHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


/**
 * The interface Order history repository.
 */
@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistoryEntity, String> {


    @Query(value="""
        SELECT o.ORDER_STATUS 
        FROM OR_ORDER_HIS_VW o 
        WHERE o.ORDER_ID = :orderId AND 
        o.ORDER_TYPE_CODE = :orderTypeCode""", nativeQuery = true)
    String findOrderStatus(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);


}