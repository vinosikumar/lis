package com.emlis.common.repository;

import com.emlis.common.model.RlGroupTestDetail;
import com.emlis.common.model.compositekeys.RlGroupTestDetailId;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Rl test detail repository.
 */
public interface RlTestDetailRepository extends JpaRepository<RlGroupTestDetail, RlGroupTestDetailId> {
    /**
     * Find test details by group test code and language id list.
     *
     * @param groupTestCode the group test code
     * @return the list
     */
	@Query("Select rlg from RlGroupTestDetail rlg where id.groupTestCode= :groupTestCode")
	List<RlGroupTestDetail> findByGroupTestCode(String groupTestCode); 
	
	@Query(value = """
			SELECT COUNT(1)
			FROM RL_GROUP_TEST_DETAIL gtd
			WHERE gtd.GROUP_TEST_CODE = :testCode
			AND gtd.TEST_CODE IN (
			    SELECT ritc.TEST_CODE
			    FROM RL_REFER_IN_TEST_CODE ritc
			    WHERE ritc.OPERATING_FACILITY_ID = :facilityId
			    AND NVL(ritc.EFF_STATUS, '!') = 'D'
			)
			""", nativeQuery = true)
	int countGroupTestDetails(@Param("facilityId") String facilityId, @Param("testCode") String testCode);
	
	
	@Query(value = """
            SELECT A.test_code, B.order_catalog_code
            FROM RL_GROUP_TEST_DETAIL A
            JOIN OR_ORDER_CATALOG B ON A.test_code = B.contr_msr_panel_id
            WHERE B.contr_mod_id = 'RL'
            AND B.order_category = 'LB'
            AND A.group_test_code = :itemCode
            """, nativeQuery = true)
    List<Object[]> findTestCodeAndOrderCatalogByGroupTestCode(@Param("itemCode") String itemCode);

    @Query(value = "SELECT TEST_CODE FROM RL_GROUP_TEST_DETAIL WHERE GROUP_TEST_CODE = :testCode", nativeQuery = true)
    List<String> findTestCodesByGroupTestCode(@Param("testCode") String testCode);
    
    @Query(value = "SELECT INSTRUMENT_CODE FROM RL_ONLINE_INSTRUMENT WHERE OPERATING_FACILITY_ID = :facilityId AND PROCEDURE_NAME = 'RLR_BACTALERT_1'", nativeQuery = true)
    String findInstrumentCodeByFacilityId(@Param("facilityId") String facilityId);
    
    @Query(value = "SELECT 'Y' FROM RL_ONLINE_INSTRUMENT_TEST " +
            "WHERE OPERATING_FACILITY_ID = :facilityId " +
            "AND INSTRUMENT_CODE = :instrumentCode " +
            "AND TEST_CODE = :testCode", nativeQuery = true)
	String checkIfInstrumentTestExists(@Param("facilityId") String facilityId,
			@Param("instrumentCode") String instrumentCode, @Param("testCode") String testCode);
    
    @Query(value = "SELECT COUNT(1) FROM RL_SPECIMEN_BARCODE " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND INST_CODE = :instrumentCode " +
            "AND TEST_CODE = :testCode", nativeQuery = true)
	int countSpecimenBarcode(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId,
			@Param("instrumentCode") String instrumentCode, @Param("testCode") String testCode);
    
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO RL_SPECIMEN_BARCODE (" + "SPECIMEN_NO, INST_CODE, TEST_CODE, SECTION_CODE, "
			+ "ADDED_DATE, ADDED_BY_ID, MODIFIED_DATE, MODIFIED_BY_ID, "
			+ "OPERATING_FACILITY_ID, ADDED_AT_WS_NO, ADDED_FACILITY_ID, " + "MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) "
			+ "VALUES (:specimenNo, :instrumentCode, :testCode, :sectionCode, "
			+ "SYSDATE, :addedById, SYSDATE, :modifiedById, "
			+ ":facilityId, :wsNo, :facilityId, :wsNo, :facilityId)", nativeQuery = true)
	void insertSpecimenBarcode(@Param("specimenNo") String specimenNo, @Param("instrumentCode") String instrumentCode,
			@Param("testCode") String testCode, @Param("sectionCode") String sectionCode,
			@Param("addedById") String addedById, @Param("modifiedById") String modifiedById,
			@Param("facilityId") String facilityId, @Param("wsNo") String wsNo);
	
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM RL_SPECIMEN_BARCODE " + "WHERE SPECIMEN_NO = :specimenNo "
			+ "AND OPERATING_FACILITY_ID = :facilityId " + "AND INST_CODE = :instrumentCode "
			+ "AND TEST_CODE = :testCode", nativeQuery = true)
	void deleteBySpecimenAndFacility(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId,
			@Param("instrumentCode") String instrumentCode, @Param("testCode") String testCode);
    
	@Query(value = "SELECT INSTRUMENT_CODE FROM RL_ONLINE_INSTRUMENT " + "WHERE OPERATING_FACILITY_ID = :facilityId "
			+ "AND PROCEDURE_NAME IN ('RLR_BACTEC9000_1', 'RLR_BACTEC9240_1')", nativeQuery = true)
	String findInstrumentCode(@Param("facilityId") String facilityId);

	@Query("SELECT COUNT(g) FROM RlGroupTestDetail g " +
			"WHERE g.id.groupTestCode = :testCode " +
			"AND g.id.testCode IN (SELECT r.id.testCode FROM RlTestResult r " +
			"WHERE r.id.specimenNo = :specimenNo " +
			"AND r.id.operatingFacilityId = :facilityId)")
	int countByGroupTestCodeAndTestResult(@Param("testCode") String testCode,
										   @Param("specimenNo") String specimenNo,
										   @Param("facilityId") String facilityId);


}