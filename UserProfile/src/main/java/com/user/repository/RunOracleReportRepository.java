package com.user.repository;

import com.user.model.SmReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RunOracleReportRepository extends JpaRepository<SmReport,String> {
    @Query(value = "SELECT COALESCE(print_language_id, :languageId), COALESCE(init_language_param_yn, 'N') " +
        "FROM SM_REPORT " +
        "WHERE module_id = :moduleId " +
        "AND report_id = :documentId " +
        "AND SYSDATE BETWEEN COALESCE(eff_from_date, SYSDATE) AND COALESCE(eff_to_date, SYSDATE)",
        nativeQuery = true)
    Object[] findLanguageInfo(@Param("moduleId") String moduleId,
                              @Param("documentId") String documentId,
                              @Param("languageId") String languageId);
}
