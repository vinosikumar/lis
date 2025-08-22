package com.user.repository;

import com.user.model.SmReportService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReportServiceRepository extends JpaRepository<SmReportService, String> {

    @Query(value = "SELECT A.REPORT_SERVICE_ID, B.REPORT_SERVICE_NAME , APP_SERVER_IP  FROM SY_PRINTER_ID A, SM_REPORT_SERVICE B  WHERE  PRINTER_ID = :printerId   AND A.REPORT_SERVICE_ID = B.REPORT_SERVICE_ID ", nativeQuery = true)
    Object[] findReportServiceByPrinterId(@Param("printerId") String printerId);
}