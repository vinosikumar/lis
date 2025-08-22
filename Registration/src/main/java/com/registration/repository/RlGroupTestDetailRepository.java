package com.registration.repository;

import com.registration.dto.GroupTestDetailsForUpdatePatientDTO;
import com.registration.model.RlGroupTestDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RlGroupTestDetailRepository extends JpaRepository<RlGroupTestDetail, String> {

  @Query("SELECT t.testCode FROM RlGroupTestDetail t WHERE t.groupTestCode = :groupTestCode")
  List<String> getTestsUnderAGroup(@Param("groupTestCode") String groupTestCode);

  @Query(value = "SELECT TEST_CODE FROM RL_GROUP_TEST_DETAIL WHERE GROUP_TEST_CODE = :groupTestCode", nativeQuery = true)
  List<String> findVGroupTestCode(@Param("groupTestCode") String groupTestCode);

    @Query("SELECT COUNT(g) FROM RlGroupTestDetail g WHERE g.groupTestCode = :testCode")
    int countByGroupTestCode(@Param("testCode") String testCode);

  @Query("SELECT COUNT(r) FROM RlGroupTestDetail r " +
          "WHERE r.groupTestCode = :testCode " +
          "AND r.testCode IN (" +
          "   SELECT t.id.testCode FROM ReferInTestCode t " +
          "   WHERE t.id.operatingFacilityId = :facilityId " +
          "   AND COALESCE(t.effStatus, '!') = 'D')")
  int countGroupTestDetails(@Param("testCode") String testCode,
                             @Param("facilityId") String facilityId);

  @Query("SELECT r.testCode FROM RlGroupTestDetail r WHERE r.groupTestCode = :grptestCode")
  List<String> findTestCodesByGroupTestCode(@Param("grptestCode") String grptestCode);

  @Query("SELECT new com.registration.dto.GroupTestDetailsForUpdatePatientDTO(a.testCode, c.chkForDuplBehindPeriod) " +
          "FROM RlGroupTestDetail a " +
          "JOIN TestCode b ON b.testCode = a.testCode " +
          "JOIN OrOrderCatalog c ON c.contrMsrPanelId = a.testCode " +
          "WHERE a.groupTestCode = :testCode " +
          "AND c.contrModId = 'RL' " +
          "AND c.orderCategory = 'LB'")
  List<GroupTestDetailsForUpdatePatientDTO> findTestDetails(@Param("testCode") String testCode);

  @Query(value = """
    SELECT COUNT(1)
    FROM RL_GROUP_TEST_DETAIL g
    WHERE g.GROUP_TEST_CODE = :groupTestCode
    AND g.TEST_CODE IN (
        SELECT r.TEST_CODE
        FROM RL_REFER_IN_TEST_CODE r
        WHERE r.TEST_CODE = g.TEST_CODE
        AND NVL(r.EFF_STATUS, '!') <> 'D'
    )
""", nativeQuery = true)
  int countValidGroupTestComponents(@Param("groupTestCode") String groupTestCode);

  @Query(value = "SELECT TEST_CODE FROM RL_GROUP_TEST_DETAIL WHERE GROUP_TEST_CODE= :testCode ", nativeQuery = true)
  List<String> getSubTests(@Param("testCode" )String testCode);

}
