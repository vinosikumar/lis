package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RLReports;

@Repository
public interface RLReportsRepository extends JpaRepository<RLReports, String> {
	@Query(value = "SELECT NVL(PRINT_YN,'N') as printYn, NVL(REPORT_EXEC_IND,'PC') as reportExeInd "
			+ "FROM RL_REPORTS " + "WHERE REPORT_ID = :reportId " + "AND LIS_MODULE_ID = 'RL'", nativeQuery = true)
	Object[] findReportPropertiesByReportId(@Param("reportId") String reportId);
	
	
}
