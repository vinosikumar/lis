package com.acknowledge.repository;

import com.acknowledge.model.RlReticRefHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Rl retic ref hdr repository.
 */
@Repository
public interface RlReticRefHdrRepository extends JpaRepository<RlReticRefHdr, String> {

  /**
   * Find retic request string.
   *
   * @param testCode the test code
   * @return the string
   */
  @Query("SELECT 'T' FROM RlReticRefHdr r WHERE r.reticTestCode = :testCode")
  String findReticRequest(@Param("testCode") String testCode);

  /**
   * Find retic request from group test string.
   *
   * @param testCode the test code
   * @return the string
   */
  @Query("SELECT 'T' " +
      "FROM RlReticRefHdr r " +
      "WHERE r.reticTestCode IN (" +
      "    SELECT d.testCode " +
      "    FROM RlGroupTestDetail d " +
      "    WHERE d.groupTestCode = :testCode)")
  String findReticRequestFromGroupTest(@Param("testCode") String testCode);

}