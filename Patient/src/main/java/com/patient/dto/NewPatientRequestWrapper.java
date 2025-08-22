package com.patient.dto;


import lombok.Data;

/**
 * Data Transfer Object (DTO) for the new patient details entity
 * Used to transfer data between service and controller layers.
 */
@Data
public class NewPatientRequestWrapper {

    private ExternalPatientDTO externalPatient;
    private PersonAddressDTO personAddress;
    private PersonContact1DTO personContact1;
    private PersonContact2DTO personContact2;
}
