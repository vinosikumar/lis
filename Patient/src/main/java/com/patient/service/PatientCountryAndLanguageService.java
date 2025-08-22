package com.patient.service;

import com.patient.dto.PatientCountryAndLanguageDTO;

import java.util.List;

/**
 * Service interface for managing CRUD operations on MP_COUNTRY_LANG_VW (Country Language View).
 * <p>
 * This interface defines the methods for performing CRUD operations on the MP_COUNTRY_LANG_VW view.
 * These operations include creating, updating, retrieving by country code, retrieving all records,
 * and deleting a country language record.
 * </p>
 */
public interface PatientCountryAndLanguageService {

    /**
     * Creates a new country language record.
     *
     * @param dto the data transfer object containing the country language details.
     * @return the created {@link PatientCountryAndLanguageDTO} object.
     */
    PatientCountryAndLanguageDTO createCountryLang(PatientCountryAndLanguageDTO dto);

    /**
     * Updates an existing country language record by country code.
     *
     * @param countryCode the country code of the record to update.
     * @param dto         the data transfer object containing the updated country language details.
     * @return the updated {@link PatientCountryAndLanguageDTO} object.
     */
    PatientCountryAndLanguageDTO updateCountryLang(String countryCode, PatientCountryAndLanguageDTO dto);

    /**
     * Retrieves a country language record by its country code.
     *
     * @param countryCode the country code of the record to retrieve.
     * @return the {@link PatientCountryAndLanguageDTO} object associated with the country code.
     */
    PatientCountryAndLanguageDTO getCountryLangById(String countryCode);

    /**
     * Retrieves all country language records.
     *
     * @return a list of {@link PatientCountryAndLanguageDTO} objects containing all country language records.
     */
    List<PatientCountryAndLanguageDTO> getAllCountryLangs();


    /**
     * Gets nationality.
     *
     * @param countryCode the country code
     * @param languageId  the language id
     * @return the nationality
     */
    String getNationality(String countryCode, String languageId);
}
