package com.result.repository;

import com.result.model.SyReportGenerateRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;

public interface ReportGenerateRequestRepository extends JpaRepository<SyReportGenerateRequest, Long> {


    // Custom query to get the max request_date for a specific PGM_ID and SESSION_ID

    @Query("SELECT MAX(r.requestDate) FROM SyReportGenerateRequest r WHERE r.id.pgmId = :pgmId AND r.id.sessionId = :sessionId")
    Date findMaxRequestDateByPgmIdAndSessionId(
            @Param("pgmId") String pgmId,
            @Param("sessionId") String sessionId);


}

