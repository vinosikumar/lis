package com.order.repository;

import com.order.dto.CustomSectionDetailDTO;
import com.order.model.SectionDetail;
import com.order.model.UserDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for accessing {@link SectionDetail} entities.
 * Provides methods to query and retrieve section details, such as short name and section code,
 * based on specific facility, user, section codes, and specimen prefixes.
 */
@Repository
public interface SectionDetailRepository extends JpaRepository<SectionDetail, String> {

  /**
   * Retrieves the short name for a given facility ID, user ID, and section code.
   * The query matches the {@link SectionDetail} and {@link UserDepartment} entities
   * based on the provided facility ID, user ID, section code, and ensures that the section codes match.
   *
   * @param facilityId the facility ID to filter records by.
   * @param userId     the user ID to filter records by.
   * @param sectionCode the section code to filter records by.
   * @return the short name corresponding to the given facility ID, user ID, and section code.
   */
  @Query("SELECT a.shortName " +
      "FROM SectionDetail a, UserDepartment b " +
      "WHERE b.operatingFacilityId = :facilityId " +
      "AND b.userId = :userId " +
      "AND b.sectionCode = :sectionCode " +
      "AND a.sectionCode = b.sectionCode " +
      "AND a.sectionCode = :sectionCode")
  String getShortName(String facilityId, String userId, String sectionCode);

  /**
   * Retrieves the {@link SectionDetail} entity by its section code.
   *
   * @param sectionCode the section code to filter records by.
   * @return the {@link SectionDetail} entity corresponding to the given section code.
   */
  SectionDetail findBySectionCode(String sectionCode);

  /**
   * Retrieves the section code for a given specimen prefix.
   * The query searches for a matching section code based on the provided specimen prefix.
   *
   * @param specimenPrefix the specimen prefix to filter records by.
   * @return the section code corresponding to the given specimen prefix.
   */
  @Query("SELECT sectionCode FROM SectionDetail s WHERE s.specimenPrefix = :specimenPrefix")
  String getSectionCode(@Param("specimenPrefix") String specimenPrefix);

  /**
   * Gets specimen prefix and number.
   *
   * @param sectionCode    the section code
   * @param specimenLength the specimen length
   * @return the specimen prefix and number
   */
  @Query(value = "SELECT sc.specimen_prefix AS specimenPrefix, " +
      "CONCAT(sc.specimen_prefix, " +
      "       LPAD(SUBSTRING(TO_CHAR(CURRENT_DATE, 'YYYY'), 3, 2), " +
      "            :specimenLength - LENGTH(sc.specimen_prefix), '0')) AS specimenNumber " +
      "FROM section_detail sc " +
      "WHERE sc.section_code = :sectionCode",
      nativeQuery = true)
  CustomSectionDetailDTO getSpecimenPrefixAndNumber(@Param("sectionCode") String sectionCode,
                                                    @Param("specimenLength") String specimenLength);

  @Query("SELECT COALESCE(sd.sectionInd, 'X') FROM SectionDetail sd WHERE sd.sectionCode = :sectionCode")
  String getSectionIndBySectionCode(@Param("sectionCode") String sectionCode);


  @Query(value = "SELECT DISTINCT B.short_name, B.section_code " +
          "FROM rl_section_code B, bt_lab_screen_group_dtl A " +
          "WHERE A.unit_no = :ndSpecimenNo " +
          "AND A.product_code = :lkProductCode " +
          "AND A.performing_facility_id = :pFacilityId " +
          "AND A.specimen_no IS NULL " +
          "AND A.section_code = B.section_code",
          nativeQuery = true)
  List<Object[]> createRecordGroupForUnitSectRg(
          @Param("ndSpecimenNo") String ndSpecimenNo,
          @Param("lkProductCode") String lkProductCode,
          @Param("pFacilityId") String pFacilityId
  );

}
