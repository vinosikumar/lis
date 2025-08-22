package com.emlis.common.repository;

import com.emlis.common.dto.SectionDTO;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.emlis.common.model.SectionCode;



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

  @Query(value = """
    SELECT rl.SHORT_NAME
    FROM RL_SECTION_CODE rl
    WHERE rl.SECTION_CODE = :sectionCode
      AND NVL(rl.STATUS, '!') <> 'S'
    """, nativeQuery = true)
  String findShortNameBySectionCode(@Param("sectionCode") String sectionCode);

  @Query(value = """
    SELECT a.SHORT_NAME
    FROM RL_SECTION_CODE a
    JOIN RL_USER_DEPT b ON a.SECTION_CODE = b.SECTION_CODE
    WHERE b.OPERATING_FACILITY_ID = :facilityId
      AND b.USER_ID = :userId
      AND b.SECTION_CODE = :sectionCode
      AND a.SECTION_CODE = :sectionCode
    """, nativeQuery = true)
  String findShortNameFromSectionAndUserDept(
      @Param("facilityId") String facilityId,
      @Param("userId") String userId,
      @Param("sectionCode") String sectionCode
  );

	@Query(value = """
			SELECT SHORT_NAME AS shortName, NVL(STATUS, 'Y') AS status, SPECIMEN_PREFIX AS specimenPrefix, NVL(SECTION_IND, '!') AS sectionInd
			FROM RL_SECTION_CODE
			WHERE SECTION_CODE = :sectionCode
			""", nativeQuery = true)
	SectionDTO findSectionDetails(@Param("sectionCode") String sectionCode);

	@Query(value = "SELECT DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType "
			+ "FROM RL_REFER_IN_TEST_CODE A, RL_TEST_CODE_LANG_VW B " + "WHERE B.TEST_CODE = A.TEST_CODE "
			+ "AND A.OPERATING_FACILITY_ID = :facilityId " + "AND B.LANGUAGE_ID = :languageId "
			+ "AND B.TEST_CODE = :testCode " + "AND NVL(B.STATUS, '!') <> 'S' " + "AND NVL(A.EFF_STATUS, 'D') <> 'D' " +
			"UNION " +
			"SELECT DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType "
			+ "FROM RL_REFERRED_TEST_CODE A, RL_TEST_CODE_LANG_VW B " + "WHERE B.TEST_CODE = A.TEST_CODE "
			+ "AND A.OPERATING_FACILITY_ID = :facilityId " + "AND B.LANGUAGE_ID = :languageId "
			+ "AND B.TEST_CODE = :testCode " + "AND NVL(B.STATUS, '!') <> 'S' " +
			"UNION " +
			"SELECT DECODE(A.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType " + "FROM RL_TEST_CODE_LANG_VW A "
			+ "WHERE A.TEST_CODE = :testCode " + "AND A.LANGUAGE_ID = :languageId "
			+ "AND NVL(A.SYSTEM_DEFINED_YN, 'N') = 'Y' " + "AND NVL(A.STATUS, '!') <> 'S'", nativeQuery = true)
	List<String> findGroupType(@Param("testCode") String testCode, @Param("languageId") String languageId,
							   @Param("facilityId") String facilityId);


	@Query(value = "SELECT shortName, specimenPrefix, "+
					"status, sectionInd"+
					" FROM SectionCode WHERE sectionCode =:sectionCode",nativeQuery = true)
	SectionCode getBasicSectionDetailsForFirstLevel(@Param("sectionCode") String sectionCode);

}
