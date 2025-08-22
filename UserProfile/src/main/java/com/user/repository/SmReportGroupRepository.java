package com.user.repository;

import com.user.model.SmReportGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SmReportGroupRepository extends JpaRepository<SmReportGroup, String> {

    @Query("SELECT s.defaultPrinterId FROM SmReportGroup s WHERE s.reportGroupId = :reportGroupId")
    String findDefaultPrinterByReportGroupId(String reportGroupId);
}
