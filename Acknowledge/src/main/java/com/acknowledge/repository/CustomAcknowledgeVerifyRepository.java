package com.acknowledge.repository;

import java.io.IOException;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomAcknowledgeVerifyRepository {
	Page<Object[]> fetchRequestHeadersCustom(String sectionCode, String facilityId, String locAccessType, String performSiteCode, Pageable pageable)throws IOException,InterruptedException;
	Page<Object[]> fetchSpecimenListForSAAndSS(String facilityId, String sectionCode, String locAccessType, String performSiteCode, Pageable pageable)throws IOException,InterruptedException;
	Page<Object[]> fetchSpecimenListForAS(String facilityId, String sectionCode, String locAccessType,String performSiteCode, String userId, Pageable pageable)throws IOException,InterruptedException;
}
