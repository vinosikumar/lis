package com.registration.service.impl;

import org.springframework.stereotype.Service;

import com.registration.exception.BusinessException;
import com.registration.repository.RLParamRepository;
import com.registration.repository.SmMessageViewRepository;
import com.registration.service.ErrorCodeHandlingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ErrorCodeHandlingServiceImpl implements ErrorCodeHandlingService {

	private final RLParamRepository rlParamRepository;
	private final SmMessageViewRepository smMessageViewRepository;

	private void dispError(String errorCode, String langId) {
		String errorMsg = smMessageViewRepository.getErrorMessage(errorCode, langId);
		log.error("Error raised: {}", errorCode);
		throw new BusinessException(errorCode, errorCode +"- "+ errorMsg);
	}

	@Override
	public void handleErrorCodeRL3209(String patientId, String episodeType, String langId) {
		Integer configuredLength = rlParamRepository.getAllRLParam().getPatientIdLength();

		int patientIdLength = (patientId != null) ? patientId.length() : 0;

		if ((configuredLength != null)
				&& (patientIdLength > configuredLength && "R".equals(episodeType))) {
			dispError("RL3209", langId);
		}
	}

	@Override
	public void handleErrorCodeRL7087(String orderId, String performSiteCode, String episodeType, String langId) {
		if (orderId == null && performSiteCode != null) {
			if ("R".equals(episodeType)) {
				dispError("RL7087", langId);
			}
		}
	}

	@Override
	public void handleErrorCodeRL7690(String patientId, String langId) {
		String encounterId = rlParamRepository.findEncounterId(patientId);

		if (encounterId == null) {
			dispError("RL7690", langId);
		}
	}
}