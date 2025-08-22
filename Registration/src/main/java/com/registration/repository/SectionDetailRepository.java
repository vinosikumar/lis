package com.registration.repository;

import com.registration.model.SectionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing {@link SectionDetail} entities.
 * Provides methods to query and retrieve section details, such as short name and section code,
 * based on specific facility, user, section codes, and specimen prefixes.
 */
@Repository
public interface SectionDetailRepository extends JpaRepository<SectionDetail, String> {

  @Query("SELECT s.sectionCode " +
      "FROM SectionDetail s " +
      "WHERE s.orderTypeCode = :orderTypeCode")
  String findSectionCodeByOrderTypeCode(@Param("orderTypeCode") String orderTypeCode);


  @Query(value = "SELECT SPECIMEN_PREFIX || RPAD(SUBSTR(TO_CHAR(SYSDATE, 'YYYY'), 3, 2), :specimenNoLen - LENGTH(specimen_prefix), 0) " +
      "FROM RL_SECTION_CODE " +
      "WHERE SECTION_CODE = :sectionCode",
      nativeQuery = true)
  Long findSpecimenNo(@Param("specimenNoLen") Long specimenNoLen, @Param("sectionCode") String sectionCode);

  /**
   * Gets request count.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @return the request count
   */
  @Query(value = "SELECT COUNT(*) " +
          "FROM RL_SPECIMENS_FOR_VERIFY " +
          "WHERE OPERATING_FACILITY_ID = :facilityId " +
          "AND SECTION_CODE = :sectionCode", nativeQuery = true)
  Long getRequestCount(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

}
