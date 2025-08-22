package com.patient.service;

import com.patient.dto.DuplicatePatientDTO;

import java.util.List;

/**
 * Service interface for managing duplicate patient records.
 */
public interface DuplicatePatientMasterService {

    /**
     * Creates a new duplicate patient record.
     *
     * @param patientDTO The data transfer object with patient details.
     * @return The created patient details.
     */
    DuplicatePatientDTO createPatient(DuplicatePatientDTO patientDTO);

    /**
     * Updates an existing duplicate patient record.
     *
     * @param patientId  The ID of the patient to be updated.
     * @param patientDTO The data transfer object with updated patient details.
     * @return The updated patient details.
     */
    DuplicatePatientDTO updatePatient(Long patientId, DuplicatePatientDTO patientDTO);

    /**
     * Fetches a patient record by ID.
     *
     * @param patientId The ID of the patient to retrieve.
     * @return The patient details.
     */
    DuplicatePatientDTO getPatientById(String patientId);

    /**
     * Fetches all duplicate patient records.
     *
     * @return A list of all duplicate patient records.
     */
    List<DuplicatePatientDTO> getAllPatients();

    /**
     * Deletes a patient record.
     *
     * @param patientId The ID of the patient to be deleted.
     */
    void deletePatient(Long patientId);

    /**
     * Gets correct patient id.
     *
     * @param patientId the patient id
     * @return the correct patient id
     */
    String getCorrectPatientId(String patientId);
}
