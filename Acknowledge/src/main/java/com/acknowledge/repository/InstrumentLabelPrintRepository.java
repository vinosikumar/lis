package com.acknowledge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.acknowledge.model.InstrumentLabelPrint;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InstrumentLabelPrintRepository extends JpaRepository<InstrumentLabelPrint, String> {

	@Query("SELECT COALESCE(i.specLabelYn, '1') FROM InstrumentLabelPrint i "
			+ "WHERE i.operatingFacilityId = 'RL' AND i.instrumentCode = 'RLRSPCLB'")
	String findPrinterTypeWithDefault();

	@Query(value = "SELECT COUNT(1) FROM SM_FUNCTION_CONTROL WHERE FUNCTIONALITY_ID = :functionalityId", nativeQuery = true)
	int countByFunctionalityId(@Param("functionalityId") String functionalityId);

	@Query(value = "SELECT USERENV('SESSIONID') FROM DUAL", nativeQuery = true)
	String getSessionId();

	@Query(value = "SELECT NVL(PRINT_YN, 'N'), NVL(REPORT_EXEC_IND, 'PC') "
			+ "FROM RL_REPORTS WHERE REPORT_ID = :reportId AND LIS_MODULE_ID = :moduleId", nativeQuery = true)
	Object[] getReportSettings(@Param("reportId") String reportId, @Param("moduleId") String moduleId);

	@Query(value = """
                SELECT NVL(SECTION_IND, '!!!!')
                FROM RL_SECTION_CODE
                WHERE SECTION_CODE = :sectionCode
            """, nativeQuery = true)
	String getNdSectionIndBySectionCode(@Param("sectionCode") String sectionCode);

	@Modifying
	@Query(value = """
                INSERT INTO SY_REPORT_GENERATE_REQUEST (
                    operating_facility_id,
                    user_id,
                    machine_name,
                    ws_no,
                    pgm_id,
                    session_id,
                    request_date,
                    pgm_type,
                    cmd_line_arg,
                    urgent_indicator
                ) VALUES (
                    :facilityId,
                    USER,
                    UPPER(:machineName),
                    :wsNo,
                    'RLRSPCLB',
                    SYS_CONTEXT('USERENV', 'SESSIONID'),
                    SYSDATE,
                    'C',
                    :hostCommand,
                    'U'
                )
            """, nativeQuery = true)
	void insertReportRequest(@Param("facilityId") String facilityId, @Param("machineName") String machineName,
							 @Param("wsNo") String wsNo, @Param("hostCommand") String hostCommand);

	@Query(value = """
        SELECT NVL(VALUE_1, 'N')
        FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM
        WHERE SM_FUNCTION_CONTROL.SITE_ID = SM_SITE_PARAM.CUSTOMER_ID
          AND MODULE_ID = 'RL'
          AND FUNCTIONALITY_ID = 'CATEGORY_NUM_GEN'
        """, nativeQuery = true)
	String getCategoryNo();

    @Query(value = "SELECT SYSDATE FROM DUAL", nativeQuery = true)
	LocalDateTime getCurrentDateFromDB();
}