package com.order.repository;


import com.order.dto.WardDetailsDTO;
import com.order.model.IpWard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Ip ward repository.
 */
@Repository
public interface IpWardRepository extends JpaRepository<IpWard, String> {

  /**
   * Find ward details dto.
   *
   * @param sourceCode the source code
   * @param facilityId the facility id
   * @return the ward details dto
   */
  @Query("SELECT new com.order.dto.WardDetailsDTO(w.longDesc, w.status, w.deptCode) " +
      "FROM IpWard w " +
      "WHERE w.facilityId = :facilityId " +
      "AND w.wardCode = :sourceCode")
  WardDetailsDTO findWardDetails(@Param("sourceCode") String sourceCode, @Param("facilityId") String facilityId);

}