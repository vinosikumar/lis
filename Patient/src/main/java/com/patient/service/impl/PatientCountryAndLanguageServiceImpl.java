package com.patient.service.impl;

import com.patient.dto.PatientCountryAndLanguageDTO;
import com.patient.model.PatientCountryAndLanguage;
import com.patient.repository.PatientCountryAndLanguageRepository;
import com.patient.service.PatientCountryAndLanguageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the MpCountryLangVwService interface for performing CRUD operations.
 * <p>
 * This service class implements the methods for creating, updating, retrieving, and deleting
 * country language records. It uses the {@link PatientCountryAndLanguageRepository} for database operations
 * and converts between entity and DTO using {@link BeanUtils}.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PatientCountryAndLanguageServiceImpl implements PatientCountryAndLanguageService {
    private final PatientCountryAndLanguageRepository repository;

    /**
     * Creates a new country language record.
     * <p>
     * This method converts the given DTO into an entity, saves it to the database, and then
     * returns the same DTO with the updated values.
     * </p>
     *
     * @param dto the data transfer object containing country language details
     * @return the created {@link PatientCountryAndLanguageDTO} object
     */
    @Override
    public PatientCountryAndLanguageDTO createCountryLang(PatientCountryAndLanguageDTO dto) {
        PatientCountryAndLanguage entity = new PatientCountryAndLanguage();
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Updates an existing country language record.
     * <p>
     * This method finds the country language record by country code, updates its values
     * with the provided DTO, and saves the changes to the database.
     * </p>
     *
     * @param countryCode the country code of the record to update
     * @param dto         the data transfer object containing updated country language details
     * @return the updated {@link PatientCountryAndLanguageDTO} object
     * @throws RuntimeException if the country language record is not found
     */
    @Override
    public PatientCountryAndLanguageDTO updateCountryLang(String countryCode, PatientCountryAndLanguageDTO dto) {
        PatientCountryAndLanguage entity = repository.findById(countryCode)
            .orElseThrow(() -> new RuntimeException("Country not found"));
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Retrieves a country language record by its country code.
     * <p>
     * This method fetches the country language record from the database and converts it into a DTO.
     * </p>
     *
     * @param countryCode the country code of the record to retrieve
     * @return the {@link PatientCountryAndLanguageDTO} object containing the country language details
     * @throws RuntimeException if the country language record is not found
     */
    @Override
    public PatientCountryAndLanguageDTO getCountryLangById(String countryCode) {

        // Validate input
        if (countryCode == null || countryCode.isEmpty()) {
            log.warn("Country code is null or empty");
            throw new IllegalArgumentException("Country code cannot be null or empty");
        }

        log.debug("Fetching country details for country code: {}", countryCode);

        // Fetch entity from the repository
        PatientCountryAndLanguage entity = repository.findById(countryCode)
            .orElseThrow(() -> {
                log.warn("Country with Country Code: {} not found", countryCode);
                return new RuntimeException("Country with code " + countryCode + " not found");
            });

        // Map entity to DTO
        PatientCountryAndLanguageDTO patientCountryAndLanguageDTO = new PatientCountryAndLanguageDTO();
        BeanUtils.copyProperties(entity, patientCountryAndLanguageDTO);

        log.debug("Successfully fetched country details for country code: {}", countryCode);
        return patientCountryAndLanguageDTO;
    }

    /**
     * Retrieves all country language records.
     * <p>
     * This method fetches all country language records from the database and converts them
     * into a list of DTOs.
     * </p>
     *
     * @return a list of {@link PatientCountryAndLanguageDTO} objects containing all country language records
     */
    @Override
    public List<PatientCountryAndLanguageDTO> getAllCountryLangs() {
        return repository.findAll().stream()
            .map(entity -> {
                PatientCountryAndLanguageDTO dto = new PatientCountryAndLanguageDTO();
                BeanUtils.copyProperties(entity, dto);
                return dto;
            })
            .collect(Collectors.toList());
    }

    /**
     * Retrieves the nationality description based on the given country code and language ID.
     *
     * <p>Referred procedure: GET_NATIONALITY_DESC</p>
     *
     * @param countryCode the code representing the country
     * @param languageId  the ID representing the language
     * @return the nationality description as a string, or null if no matching record is found
     */


    @Override
    public String getNationality(String countryCode, String languageId) {
        // Validate inputs
        if (countryCode == null || countryCode.isEmpty()) {
            log.warn("Country code is null or empty");
            throw new IllegalArgumentException("Country code cannot be null or empty");
        }

        if (languageId == null || languageId.isEmpty()) {
            log.warn("Language ID is null or empty");
            throw new IllegalArgumentException("Language ID cannot be null or empty");
        }

        log.info("Fetching nationality for countryCode: {} and languageId: {}", countryCode, languageId);

        // Fetch the nationality description
        String nationality = repository.findLongDescriptionByCountryCodeAndLanguageId(countryCode, languageId);

        if (nationality == null) {
            log.warn("No nationality found for countryCode: {} and languageId: {}", countryCode, languageId);
            nationality = null;
        }

        log.debug("Successfully fetched nationality: {} for countryCode: {} and languageId: {}", nationality, countryCode, languageId);
        return nationality;
    }

}
