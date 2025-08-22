package com.order.repository;

import com.order.model.SectionCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing {@link SectionCode} entities.
 * Provides a method to retrieve the section code based on a given specimen prefix.
 */
@Repository
public interface SectionCodeRepository extends JpaRepository<SectionCode, String> {

  /**
   * Retrieves the section code for a given specimen prefix.
   * The query searches for a matching section code based on the provided specimen prefix.
   *
   * @param specimenPrefix the specimen prefix to filter records by.
   * @return the section code corresponding to the given specimen prefix.
   */
  @Query("SELECT sectionCode FROM SectionCode s WHERE s.specimenPrefix = :specimenPrefix")
  String getSectionCode(@Param("specimenPrefix") String specimenPrefix);

  /**
   * Update section control.
   *
   * @param lSpecimenNo the l specimen no
   * @param facilityId  the facility id
   * @param sectionCode the section code
   */

  //need to modify modifiedById data
  @Query("UPDATE SectionCode s SET s.nextSpecimenNo = :lSpecimenNo, " +
          "s.lastNumDateTime = CURRENT_TIMESTAMP, s.modifiedById = :sectionCode, " +
          "s.modifiedDate = CURRENT_TIMESTAMP, s.modifiedFacilityId = :facilityId " +
          "WHERE s.operatingFacilityId = :facilityId AND s.sectionCode = :sectionCode")
  void updateSectionControl(@Param("lSpecimenNo") String lSpecimenNo,
                            @Param("facilityId") String facilityId,
                            @Param("sectionCode") String sectionCode);


  @Query(value = """
        SELECT COALESCE(r.labelGenDirectRegnYn, 'N')
        FROM SectionCode r
        WHERE r.operatingFacilityId = :facilityId
          AND r.sectionCode = :sectionCode
    """)
  String findSpecimenGenerateYn(@Param("facilityId") String facilityId,
                                @Param("sectionCode") String sectionCode);




}