package com.user.repository;

import com.user.model.SmReportForFcy;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SmReportForFcyRepository extends JpaRepository<SmReportForFcy, String> {

    @Query(value = "SELECT report_group_id FROM sm_report_for_fcy WHERE module_id = :moduleId AND report_id = :reportId AND facility_id = :facilityId", nativeQuery = true)
    String findReportGroupId(@Param("moduleId") String moduleId,
                             @Param("reportId") String reportId,
                             @Param("facilityId") String facilityId);
}

