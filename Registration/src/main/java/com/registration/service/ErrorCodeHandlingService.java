package com.registration.service;

public interface ErrorCodeHandlingService {
	void handleErrorCodeRL3209(String patientId, String episodeType, String langId);

	void handleErrorCodeRL7087(String orderId, String performSiteCode, String episodeType, String langId);

	void handleErrorCodeRL7690(String patientId, String langId);
}
