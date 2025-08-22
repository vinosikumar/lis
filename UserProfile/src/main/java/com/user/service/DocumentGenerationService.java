package com.user.service;

import java.io.IOException;
import java.util.Map;

public interface DocumentGenerationService {

     String generateDocument(String wsNo, String pFacilityId, String pModuleId, String pDocumentId, String userName,
               String sectionCode, String specimenNumber, String languageId, String destinationType,
               Object[] locationArray, String sessionId, int lNoOfCopies, Map<String, Object> additionalParams)
               throws IOException, InterruptedException;

}
