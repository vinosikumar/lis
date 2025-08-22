package com.result.repository;

import com.result.dto.FacilityParamsProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.dto.PrintPreferencesDto;
import com.result.model.RlParamForFacility;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for accessing and performing CRUD operations on the RlParamForFacility entity.
 * Extends {@link JpaRepository} to provide basic persistence operations.
 * <p>
 * This repository provides a method to retrieve a {@link RlParamForFacility} entity by its operating facility ID.
 */
@Repository
public interface RlParamForFacilityRepository extends JpaRepository<RlParamForFacility, String> {
	
	@Query(value = "SELECT NVL(a.print_disch_pat_result_yn, b.print_disch_pat_result_yn), " +
            "NVL(a.print_inpatient_yn, b.print_inpatient_yn), " +
            "NVL(a.print_outpatient_yn, b.print_outpatient_yn), " +
            "NVL(a.print_referral_yn, b.print_referral_yn), " +
            "NVL(a.print_external_yn, b.print_external_yn), " +
            "NVL(a.email_external_yn, b.email_external_yn) " +
            "FROM RL_PARAM_FOR_FACILITY a " +
            "JOIN RL_PARAM b ON 1=1 " +
            "WHERE a.OPERATING_FACILITY_ID = :facilityId",
    nativeQuery = true)
	List<Object[]> findPrintPreferences(@Param("facilityId") String facilityId);


    @Query("SELECT COALESCE(r.blInterfaceYn, 'N') FROM RlParamForFacility r WHERE r.operatingFacilityId = :facilityId")
    String getBlYn(String facilityId);
    
	@Query(value = """
			SELECT NVL(BL_INTERFACE_YN, 'N') AS blYn,
			       NVL(reflex_susp_test_yn, 'Y') AS suspTestYn,
			       NVL(reflex_non_perfm_test_yn, 'Y') AS nonPerfmTestYn,
			       NVL(perf_phys_in_folio_yn, 'N') AS physFolipYn
			FROM RL_PARAM_FOR_FACILITY
			WHERE OPERATING_FACILITY_ID = :facilityId
			""", nativeQuery = true)
	FacilityParamsProjection findFacilityParams(@Param("facilityId") String facilityId);
	
	@Query(value = "SELECT COALESCE(print_disch_pat_result_yn, 'N') AS printDischPatResultYn, "
			+ "COALESCE(print_inpatient_yn, 'N') AS printInpatientYn, "
			+ "COALESCE(print_outpatient_yn, 'N') AS printOutpatientYn, "
			+ "COALESCE(print_referral_yn, 'N') AS printReferralYn, "
			+ "COALESCE(print_external_yn, 'N') AS printExternalYn, "
			+ "COALESCE(email_external_yn, 'N') AS emailExternalYn " + "FROM RL_PARAM", nativeQuery = true)
	List<Object[]> findDefaultPrintPreferences();

	@Query("SELECT COALESCE(r.blInterfaceYn, 'N'), COALESCE(r.reflexSuspTestYn, 'Y'), " +
			"COALESCE(r.reflexNonPerfmTestYn, 'Y'), COALESCE(r.perfPhysInFolioYn, 'N') " +
			"FROM RlParamForFacility r WHERE r.operatingFacilityId = :facilityId")
	Object[] fetchFacilityParams(@Param("facilityId") String facilityId);

	@Query(value = """
        SELECT
            NVL(BL_INTERFACE_YN, 'N') AS blInterfaceYn,
            NVL(reflex_susp_test_yn, 'Y') AS reflexSuspTestYn,
            NVL(reflex_non_perfm_test_yn, 'Y') AS reflexNonPerfmTestYn,
            NVL(perf_phys_in_folio_yn, 'N') AS perfPhysInFolioYn
        FROM RL_PARAM_FOR_FACILITY
        WHERE OPERATING_FACILITY_ID = :facilityId
        """, nativeQuery = true)
	RlParamForFacility getParamsByFacilityId(@Param("facilityId") String facilityId);


}