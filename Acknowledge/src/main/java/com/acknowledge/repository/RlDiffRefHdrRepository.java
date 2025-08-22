package com.acknowledge.repository;

import com.acknowledge.model.RlDiffRefHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Rl diff ref hdr repository.
 */
@Repository
public interface RlDiffRefHdrRepository extends JpaRepository<RlDiffRefHdr, String> {

  /**
   * Find diff ref request string.
   *
   * @param testCode the test code
   * @return the string
   */
  @Query("SELECT 'T' FROM RlDiffRefHdr r WHERE r.diffTestCode = :testCode")
  String findDiffRefRequest(@Param("testCode") String testCode);

}