package com.patient.service.impl;

import com.patient.dto.DuplicatePatientDTO;
import com.patient.exception.ResourceNotFoundException;
import com.patient.model.DuplicatePatient;
import com.patient.repository.DuplicatePatientRepository;
import com.patient.service.DuplicatePatientMasterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for managing duplicate patient records.
 * <p>
 * This service contains methods for performing CRUD operations (Create, Read, Update, Delete)
 * on the patient records, specifically for handling duplicate patient entries.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DuplicatePatientMasterServiceImpl implements DuplicatePatientMasterService {

    private final DuplicatePatientRepository patientRepository;

    /**
     * Creates a new duplicate patient record.
     * <p>
     * Copies properties from the provided {@link DuplicatePatientDTO} to the patient entity
     * and saves the entity in the database. Returns the created patient record as a {@link DuplicatePatientDTO}.
     * </p>
     *
     * @param patientDTO The Data Transfer Object (DTO) containing the patient details to create.
     * @return The created {@link DuplicatePatientDTO}.
     */
    @Override
    public DuplicatePatientDTO createPatient(DuplicatePatientDTO patientDTO) {
        DuplicatePatient patient = new DuplicatePatient();
        try {
            BeanUtils.copyProperties(patient, patientDTO);
        } catch (Exception e) {
            throw new RuntimeException("Error copying properties from DTO to entity", e);
        }

        DuplicatePatient savedPatient = patientRepository.save(patient);
        DuplicatePatientDTO savedPatientDTO = new DuplicatePatientDTO();
        try {
            BeanUtils.copyProperties(savedPatientDTO, savedPatient);
        } catch (Exception e) {
            throw new RuntimeException("Error copying properties from entity to DTO", e);
        }

        return savedPatientDTO;
    }

    /**
     * Updates an existing duplicate patient record.
     * <p>
     * Retrieves the patient entity by ID, copies properties from the provided {@link DuplicatePatientDTO}
     * to the existing patient entity, and saves the updated entity. Returns the updated patient details as a {@link DuplicatePatientDTO}.
     * </p>
     *
     * @param patientId  The ID of the patient to update.
     * @param patientDTO The Data Transfer Object (DTO) containing the updated patient details.
     * @return The updated {@link DuplicatePatientDTO}.
     * @throws ResourceNotFoundException If no patient is found with the provided ID.
     */
    @Override
    public DuplicatePatientDTO updatePatient(Long patientId, DuplicatePatientDTO patientDTO) {
        DuplicatePatient patient = patientRepository.findById(String.valueOf(patientId))
            .orElseThrow(() -> new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"Patient not found with ID: " + patientId));

        try {
            BeanUtils.copyProperties(patient, patientDTO);
        } catch (Exception e) {
            throw new RuntimeException("Error copying properties from DTO to entity", e);
        }

        DuplicatePatient updatedPatient = patientRepository.save(patient);
        DuplicatePatientDTO updatedPatientDTO = new DuplicatePatientDTO();
        try {
            BeanUtils.copyProperties(updatedPatientDTO, updatedPatient);
        } catch (Exception e) {
            throw new RuntimeException("Error copying properties from entity to DTO", e);
        }

        return updatedPatientDTO;
    }

    /**
     * Retrieves a duplicate patient record by its ID.
     * <p>
     * Fetches the patient entity by ID and converts it into a {@link DuplicatePatientDTO} for return.
     * </p>
     *
     * @param patientId The ID of the patient to retrieve.
     * @return The {@link DuplicatePatientDTO} containing the patient details.
     * @throws ResourceNotFoundException If no patient is found with the provided ID.
     */
    @Override
    public DuplicatePatientDTO getPatientById(String patientId) {
        DuplicatePatient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Patient not found with ID: " + patientId));

        DuplicatePatientDTO patientDTO = new DuplicatePatientDTO();
        try {
            BeanUtils.copyProperties(patientDTO, patient);
        } catch (Exception e) {
            throw new RuntimeException("Error copying properties from entity to DTO", e);
        }

        return patientDTO;
    }

    /**
     * Retrieves all duplicate patient records.
     * <p>
     * Fetches all patient records from the database and returns them as a list of {@link DuplicatePatientDTO}.
     * </p>
     *
     * @return A list of {@link DuplicatePatientDTO} objects containing all patient records.
     */
    @Override
    public List<DuplicatePatientDTO> getAllPatients() {
        return patientRepository.findAll().stream().map(patient -> {
            DuplicatePatientDTO patientDTO = new DuplicatePatientDTO();
            try {
                BeanUtils.copyProperties(patientDTO, patient);
            } catch (Exception e) {
                throw new RuntimeException("Error copying properties from entity to DTO", e);
            }
            return patientDTO;
        }).collect(Collectors.toList());
    }

    /**
     * Deletes a duplicate patient record by its ID.
     * <p>
     * Finds the patient by ID and deletes the corresponding record from the database.
     * </p>
     *
     * @param patientId The ID of the patient to delete.
     * @throws ResourceNotFoundException If no patient is found with the provided ID.
     */
    @Override
    public void deletePatient(Long patientId) {
        DuplicatePatient patient = patientRepository.findById(String.valueOf(patientId))
            .orElseThrow(() -> new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Patient not found with ID: " + patientId));

        patientRepository.delete(patient);
    }

    /**
     * Retrieves the correct patient ID for a given duplicate patient ID.
     *
     * <p>Referred procedure: FETCH_IN_OUT_PATIENT_DTL</p>
     *
     * @param patientId the ID of the duplicate patient
     * @return the correct patient ID if found, or null if no matching record is present
     */

    @Override
    public String getCorrectPatientId(String patientId) {
        String correctPatientId = null;

        // Validate input
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID must not be null or empty.");
        }

        // Fetch duplicate patient details from the repository
        Optional<DuplicatePatient> byDuplicatePatientId = patientRepository.findByDuplicatePatientId(patientId);

        // If the patient is found, copy properties and retrieve correct patient ID
        if (byDuplicatePatientId.isPresent()) {
            DuplicatePatientDTO drDupPatientMaster = new DuplicatePatientDTO();
            BeanUtils.copyProperties(drDupPatientMaster, byDuplicatePatientId.get());
            correctPatientId = byDuplicatePatientId.get().getCorrectPatientId();
        }

        return correctPatientId;
    }

}
