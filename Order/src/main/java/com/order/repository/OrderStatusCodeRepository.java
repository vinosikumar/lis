package com.order.repository;

import com.order.dto.StatusTypeProjectionDTO;
import com.order.model.OrderStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for OrOrderStatusCode.
 */
@Repository
public interface OrderStatusCodeRepository extends JpaRepository<OrderStatusCode, String> {

  /**
   * Gets status type.
   *
   * @param statusCode the status code
   * @return the status type
   */
  @Query("SELECT new com.order.dto.StatusTypeProjectionDTO(o.orderStatusType, 'Y') " +
      "FROM OrderStatusCode o " +
      "WHERE o.orderStatusCode = :statusCode")
  Optional<StatusTypeProjectionDTO> getStatusType(@Param("statusCode") String statusCode);


    @Query(value = "SELECT ORDER_STATUS_TYPE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_CODE = :statusCode", nativeQuery = true)
    String findOrderStatusTypeByStatusCode(@Param("statusCode") String statusCode);

  @Query(value = "SELECT SYSDATE FROM DUAL", nativeQuery = true)
  LocalDateTime getServerDate();
}





