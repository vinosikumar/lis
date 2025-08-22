package com.order.repository;

import com.order.dto.SpecimenGenerateDTO;
import com.order.model.RlSectionCtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public interface RlSectionCtlRepository extends JpaRepository<RlSectionCtl, String> {

  /**
   * Update section control.
   *
   * @param lSpecimenNo the l specimen no
   * @param facilityId  the facility id
   * @param sectionCode the section code
   */
//need to change modifiedById data
  @Query("UPDATE RlSectionCtl s SET s.nextSpecimenNo = :lSpecimenNo, " +
      "s.lastNumDateTime = CURRENT_TIMESTAMP, s.modifiedById = :sectionCode, " +
      "s.modifiedDate = CURRENT_TIMESTAMP, s.modifiedFacilityId = :facilityId " +
      "WHERE s.operatingFacilityId = :facilityId AND s.sectionCode = :sectionCode")
  void updateSectionControl(@Param("lSpecimenNo") String lSpecimenNo,
                            @Param("facilityId") String facilityId,
                            @Param("sectionCode") String sectionCode);

  @Query(value = """
        SELECT new com.order.dto.SpecimenGenerateDTO(
                   COALESCE(r.labelGenDirectRegnYn, 'N'),
                   COALESCE(r.categoryUsedYn, 'N'),
                   COALESCE(r.requestSlipYn, 'N'),
                   COALESCE(r.printPrevResultsYn, 'N'),
                   COALESCE(r.autoGenCategoryYn, 'N'),
                   COALESCE(r.printSpecLabelAlways, 'N'))
        FROM RlSectionCtl r
        WHERE r.operatingFacilityId = :facilityId
          AND r.sectionCode = :sectionCode
    """)
  Optional<SpecimenGenerateDTO> getSpecimenGenerateYn(@Param("facilityId") String facilityId,
                                                      @Param("sectionCode") String sectionCode);
  
	@Query("SELECT COALESCE(specimenLockYn, 'N') FROM RlSectionCtl r WHERE r.operatingFacilityId = :facilityId"
			+ " AND r.sectionCode = :sectionCode")
	String getSpecimenLockYn(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	RlSectionCtl findByOperatingFacilityIdAndSectionCode(String facilityId, String sectionCode);

	@Query("SELECT r.requestSlipYn FROM RlSectionCtl r WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
	String findRequestSlipYn(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	@Query(value = "SELECT customer_id FROM sm_site_param", nativeQuery = true)
	String findCustomerId();
}