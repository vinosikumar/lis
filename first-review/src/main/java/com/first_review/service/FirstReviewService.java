package com.first_review.service;

import com.emlis.common.dto.RlTestResultDTO;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import com.first_review.exception.ResourceNotFoundException;
public interface FirstReviewService {

    List<Map<String, Object>> getAllUsersMarker(String facility, String languageId)
            throws IOException, InterruptedException;

    /**
     * Gets previous specimen history.
     *
     * @param patientId   the patient id
     * @param specimenNo  the specimen no
     * @param facilityId  the facility id
     * @param languageId  the language id
     * @param sectionCode the section code
     * @return the previous specimen history
     */
    Map<String, Object> getPreviousSpecimenHistory(String patientId, String specimenNo, String facilityId,
                                                   String languageId, String sectionCode);

    /**
     * Gets current specimen history.
     *
     * @param patientId   the patient id
     * @param specimenNo  the specimen no
     * @param languageId  the language id
     * @param sectionCode the section code
     * @return the current specimen history
     */
    List<Map<String, Object>> getCurrentSpecimenHistory(String patientId, String specimenNo, String languageId,
                                                        String sectionCode);

    /**
     * Gets clinical text code and description.
     *
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the clinical text code and description
     */
    Map<String, List<String>> getClinicalTextCodeAndDescription(String sectionCode, String languageId);

    /**
     * Formats a numeric result based on the specified number of decimal places and significant digits.
     *
     * @param numericResult The numeric value to be formatted.
     * @param noOfDecimals The number of decimal places to keep (if significant digits are not applied).
     * @param significantDigits The number of significant digits to keep (if > 0, this takes precedence over decimals).
     * @return A Map containing:
     *         - "significantDigitsApplied": A boolean indicating whether significant digits logic was applied.
     *         - "finalResult": The formatted number as a string.
     */
    Map<String, Object> checkSignificantDecimalDigits(double numericResult, int noOfDecimals, int significantDigits);
    public String storeAgeRangeInResult(RlTestResultDTO dto, boolean ageSexRangeEnabled, String sex, int incrRefRangeComment) throws IOException, InterruptedException ;
    public void getMdroYn(RlTestResultDTO dto);

    /**
     * Procedure : vCALC_NUMERIC_RESULT
     * Calculates the numeric result based on the given parameters
     *
     * @param numericResultYn Whether numeric result is enabled
     * @param numericPrefix The numeric prefix (+, -, >, <)
     * @param numericResult The numeric result value
     * @param noOfDecimals Number of decimal places
     * @param significantDigit Number of significant digits
     * @return The calculated numeric result
     */
    double calcNumericResult(String numericResultYn, String numericPrefix, Double numericResult, int noOfDecimals, int significantDigit);

    /**
     * Procedure: GET_REQUEST_DETAIL_STATUS
     * Retrieves the request detail status based on the provided parameters.
     *
     * @param specimenNo The specimen number for the request
     * @param patientId The patient ID associated with the request
     * @param testCode The test code associated with the request
     * @param facilityId The facility ID associated with the request
     * @return The final status
     * @throws ResourceNotFoundException If no values are found for the provided parameters
     */
    String getRequestDetailStatus(String specimenNo, String patientId, String testCode, String facilityId);



}