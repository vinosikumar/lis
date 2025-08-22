package com.patient.repository;

import com.patient.dto.BloodTestDTO;
import com.patient.dto.RLParamDTO;
import com.patient.model.RLParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RLParamRepository extends JpaRepository<RLParam, String> {

    @Query(value = " SELECT nvl(hmc_yn,'N') " +
        "    FROM RL_PARAM", nativeQuery = true)
    String findRlParamDetails();

    @Query("SELECT new com.patient.dto.RLParamDTO(COALESCE(r.specNoUniqueInEntprYn, 'N'), COALESCE(r.specimenLength, 10)) " +
        "FROM RLParam r")
    Optional<RLParamDTO> findSpecnoUniqueInEntprYnAndSpecimenLength();

    @Query(value = "SELECT SECTION_CODE " +
            "FROM RL_PARAM a, RL_TEST_CODE b " +
            "WHERE NVL(a.RH_PHENO_TYPE_TEST, a.BLOOD_GROUP_TEST) = b.TEST_CODE", nativeQuery = true)
    String findSectionCode();

    @Query(value = "SELECT RESULT_COMMENT " +
            "FROM RL_RESULT_COMMENT_CODE_LANG_VW " +
            "WHERE RESULT_COMMENT_CODE = :rhPhenoTypeCode " +
            "AND SECTION_CODE = :sectionCode " +
            "AND LANGUAGE_ID = :languageId", nativeQuery = true)
    String findPhenotypeDescription(@Param("rhPhenoTypeCode") String rhPhenoTypeCode,
                                    @Param("sectionCode") String sectionCode,
                                    @Param("languageId") String languageId);

    @Query("SELECT r.btSectionCode FROM RLParam r")
    String getBtSectionCode();

    @Query("SELECT new com.patient.dto.BloodTestDTO( " +
            "r.bloodGroupTest, r.rhesusTest, r.antibodyTest, r.btSectionCode, " +
            "r.g6pdTest, r.siccTest, r.rhPhenoTypeTest, r.antibodyScrnTest, " +
            "r.antibodyPosResult, COALESCE(r.hmcYn, 'N'), r.rbcPhenoTypeTest) " +
            "FROM RLParam r")
    BloodTestDTO findAllBloodTestParams();

  @Query(value = """
      SELECT NVL(BL_INTERFACE_YN, 'N')
      FROM RL_PARAM_FOR_FACILITY
      WHERE OPERATING_FACILITY_ID = COALESCE(:facilityId, :paramFacilityId)
      """, nativeQuery = true)
  String findBlInterfaced(@Param("facilityId") String facilityId,
      @Param("paramFacilityId") String paramFacilityId);

  @Query(value = "SELECT XMATCH_TEST_CODE, NVL(bt_section_code, '%'), blood_group_test, rhesus_test,nvl(hmc_yn,'N') " +
          "    FROM RL_PARAM" , nativeQuery = true)
    Object[] getXmTestCodeDetails();
}
