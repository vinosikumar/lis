package com.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.registration.model.SyReportGenerateRequest;
import com.registration.model.compositekeys.SyReportGenerateRequestId;

public interface SyReportGenerateRequestRepository extends JpaRepository<SyReportGenerateRequest, SyReportGenerateRequestId> {
    
}
