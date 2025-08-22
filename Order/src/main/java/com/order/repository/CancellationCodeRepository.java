package com.order.repository;

import com.order.model.CancellationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for the CancellationCode entity.
 */
@Repository
public interface CancellationCodeRepository extends JpaRepository<CancellationCode, String> {

  /**
   * Find cancellation codes list.
   *
   * @return the list
   */
  @Query("SELECT c.cancelCode, c.longDesc " +
      "FROM CancellationCode c " +
      "WHERE (CASE WHEN c.reasonForOrdDiscCanInd IS NULL THEN '!' ELSE c.reasonForOrdDiscCanInd END) = 'S' " +
      "AND (CASE WHEN c.status IS NULL THEN '!' ELSE c.status END) <> 'S'")
  List<Object[]> findCancellationCodes();

}