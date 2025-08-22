package com.first_review.repository;

import com.emlis.common.dto.BloodTestDTO;
import com.first_review.model.RlParam;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Rl param repository.
 */
public interface RlParamRepository extends JpaRepository<RlParam, String> {

            @Query(value="""
			SELECT new com.patient.dto.BloodTestDTO( " +
			"r.bloodGroupTest, r.rhesusTest, r.antibodyTest, r.btSectionCode, " +
			"r.g6pdTest, r.siccTest, r.rhPhenoTypeTest, r.antibodyScrnTest, " +
			"r.antibodyPosResult, COALESCE(r.hmcYn, 'N'), r.rbcPhenoTypeTest) " +
			"FROM RL_PARAM r""", nativeQuery = true)
    BloodTestDTO findAllBloodTestParams();

    /**
     * Gets nd hmc yn value.
     *
     * @return the nd hmc yn value
     */
    @Query(value = " SELECT NVL(HMC_YN,'N') FROM RL_PARAM", nativeQuery = true)
    String getNdHmcYNValue();

    @Query(value = """
			SELECT
			    low_value_ind AS lowValueInd,
			    high_value_ind AS highValueInd,
			    xmatch_test_code AS xmatchTestCode,
			    NVL(specimen_length, 13) AS specimenLength
			FROM RL_PARAM
			""", nativeQuery = true)
    Map<String, Object> getRlParamData();

    @Query(value = "SELECT nvl(a.print_disch_pat_result_yn,b.print_disch_pat_result_yn),  " +
            "                                   nvl(a.print_inpatient_yn,b.print_inpatient_yn), " +
            "                                    nvl(a.print_outpatient_yn,b.print_outpatient_yn), " +
            "                                    nvl(a.print_referral_yn,b.print_referral_yn), " +
            "                                    nvl(a.print_external_yn,b.print_external_yn) " +
            "                  FROM  RL_PARAM_FOR_FACILITY A , RL_PARAM B " +
            "                  WHERE OPERATING_FACILITY_ID = :facilityId ", nativeQuery = true)
    Object[] getPrintDetails(@Param("facilityId")String facilityId);

    @Query(value = "   SELECT NVL(print_disch_pat_result_yn, 'N'), NVL(print_inpatient_yn, 'N'), " +
            "                             NVL(print_outpatient_yn, 'N'), NVL(print_referral_yn, 'N'), " +
            "                             NVL(print_external_yn, 'N') " +
            "                    FROM RL_PARAM ", nativeQuery = true)
    Object[] getPrintDetailsWhileNoDataFound(@Param("facilityId")String facilityId);
    @Query("SELECT NVL(r.lowValueInd, 'N'), NVL(r.highValueInd, 'N'), " +
            "NVL(r.xmatchTestCode, 'N'), NVL(r.specimenLength, 13) " +
            "FROM RlParam r")
    List<Object[]> getRlParamValues();

    @Query(value = "SELECT xmatch_test_code, " + "NVL(specimen_length, 13) "
            + "FROM RL_PARAM", nativeQuery = true)
    String findXmatchCode();

    @Query("SELECT bloodGroupTest,rhesusTest,rhPhenoTypeTest,hmcYn from RlParam")
    Optional<RlParam> findBloodGroupTestAndRhesusTestAndRhPhenoTypeTestAndHmcYn();

    @Query(value = "SELECT RBC_PHENO_TYPE_TEST FROM RL_PARAM", nativeQuery = true)
    String findRbcPhenoTypeTest();

    @Query(value = """
    SELECT BT_SECTION_CODE FROM RL_PARAM
    """, nativeQuery = true)
    String findBtSectionCode();

    @Query(value = "SELECT NVL(USE_LB_PAT_MASTER_YN, 'N') FROM RL_PARAM", nativeQuery = true)
    String getUseLbPatMasterYn();

    @Query(value = "SELECT BT_SECTION_CODE FROM RL_PARAM", nativeQuery = true)
    String getBtSectionCode();

    @Query(value="""
			SELECT new com.patient.dto.BloodTestDTO( " +
			"r.bloodGroupTest, r.rhesusTest, r.antibodyTest, r.btSectionCode, " +
			"r.g6pdTest, r.siccTest, r.rhPhenoTypeTest, r.antibodyScrnTest, " +
			"r.antibodyPosResult, COALESCE(r.hmcYn, 'N'), r.rbcPhenoTypeTest) " +
			"FROM RL_PARAM r""", nativeQuery = true)
    BloodTestDTO findAllBloodTestParams();
}