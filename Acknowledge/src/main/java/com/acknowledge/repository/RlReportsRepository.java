package com.acknowledge.repository;

import com.acknowledge.model.RlReports;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public interface RlReportsRepository extends JpaRepository<RlReports, String> {

    @Query(value = """
        SELECT 
            NVL(PRINT_YN, 'N') AS printYn, 
            NVL(REPORT_EXEC_IND, 'PC') AS reportExecInd
        FROM IBAEHIS.RL_REPORTS
        WHERE REPORT_ID = 'RLRALILB' AND LIS_MODULE_ID = 'RL'
        """, nativeQuery = true)
    Map<String, Object> getReportPrintFlags();

    @Query(value = "SELECT NVL(PRINT_YN, 'N') as printYn, NVL(REPORT_EXEC_IND, 'PC') as reportExecInd " +
            "FROM RL_REPORTS " +
            "WHERE REPORT_ID = :reportId " +
            "AND LIS_MODULE_ID = :lisModuleId", nativeQuery = true)
    Optional<Object[]> findPrintSettingsByReportIdAndModuleId(
            @Param("reportId") String reportId,
            @Param("lisModuleId") String lisModuleId);

}
