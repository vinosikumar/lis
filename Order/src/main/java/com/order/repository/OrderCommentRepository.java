package com.order.repository;

import com.order.model.OrderComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Order comment repository.
 */
@Repository
public interface OrderCommentRepository extends JpaRepository<OrderComment, String> {

    /**
     * Gets order comments.
     *
     * @param orderId the order id
     * @return the order comments
     */
    @Query(value = "SELECT DBMS_LOB.SUBSTR(order_comment, 4000) FROM OR_ORDER_COMMENT WHERE order_id = :orderId", nativeQuery = true)
    String getOrderComments(@Param("orderId") String orderId);

}