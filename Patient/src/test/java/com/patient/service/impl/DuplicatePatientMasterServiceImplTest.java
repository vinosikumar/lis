package com.patient.service.impl;

import com.patient.dto.DuplicatePatientDTO;
import com.patient.exception.ResourceNotFoundException;
import com.patient.model.DuplicatePatient;
import com.patient.repository.DuplicatePatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DuplicatePatientMasterServiceImplTest {

    @Mock
    private DuplicatePatientRepository patientRepository;

    @InjectMocks
    private DuplicatePatientMasterServiceImpl patientService;

    @Test
    void testCreatePatientSuccess() throws InvocationTargetException, IllegalAccessException {

        DuplicatePatientDTO dto = mockDuplicatePatientDTO();

        DuplicatePatient savedEntity = new DuplicatePatient();
        BeanUtils.copyProperties(savedEntity, dto);

        when(patientRepository.save(any(DuplicatePatient.class))).thenReturn(savedEntity);

        DuplicatePatientDTO result = patientService.createPatient(dto);

        assertNotNull(result);
        assertEquals(dto.getDuplicatePatientId(), result.getDuplicatePatientId());
        assertEquals(dto.getCorrectPatientId(), result.getCorrectPatientId());
        verify(patientRepository, times(1)).save(any(DuplicatePatient.class));
    }

    @Test
    void testCreatePatientDTOToEntityCopyFailure() {
        DuplicatePatientDTO dto = mockDuplicatePatientDTO();

        try (MockedStatic<BeanUtils> beanUtilsMockedStatic = mockStatic(BeanUtils.class)) {

            beanUtilsMockedStatic.when(() -> BeanUtils.copyProperties(any(DuplicatePatient.class), eq(dto)))
                    .thenThrow(new RuntimeException("Simulated DTO-to-Entity copy failure"));

            RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
                patientService.createPatient(dto);
            });

            assertTrue(thrown.getMessage().contains("Error copying properties from DTO to entity"));
        }
    }

    @Test
    void testCreatePatientEntityToDTOCopyFailure() throws Exception {
        DuplicatePatientDTO dto = mockDuplicatePatientDTO();

        DuplicatePatient savedEntity = new DuplicatePatient();
        BeanUtils.copyProperties(savedEntity, dto);

        when(patientRepository.save(any(DuplicatePatient.class))).thenReturn(savedEntity);

        try (MockedStatic<BeanUtils> mockedStatic = mockStatic(BeanUtils.class)) {
            mockedStatic.when(() -> BeanUtils.copyProperties(any(DuplicatePatient.class), eq(dto)))
                    .thenAnswer(invocation -> null);

            mockedStatic.when(() -> BeanUtils.copyProperties(any(DuplicatePatientDTO.class), eq(savedEntity)))
                    .thenThrow(new RuntimeException("Simulated Entity-to-DTO copy failure"));

            RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
                patientService.createPatient(dto);
            });

            assertTrue(thrown.getMessage().contains("Error copying properties from entity to DTO"));
        }
    }

    @Test
    void testUpdatePatientSuccess() throws Exception {
        Long patientId = 123L;
        DuplicatePatientDTO dto = mockDuplicatePatientDTO();
        DuplicatePatient existingPatient = new DuplicatePatient();
        BeanUtils.copyProperties(existingPatient, dto);

        when(patientRepository.findById(String.valueOf(patientId))).thenReturn(Optional.of(existingPatient));
        when(patientRepository.save(any(DuplicatePatient.class))).thenReturn(existingPatient);

        DuplicatePatientDTO result = patientService.updatePatient(patientId, dto);

        assertNotNull(result);
        assertEquals(dto.getDuplicatePatientId(), result.getDuplicatePatientId());
        assertEquals(dto.getCorrectPatientId(), result.getCorrectPatientId());
        verify(patientRepository).findById(String.valueOf(patientId));
        verify(patientRepository).save(any(DuplicatePatient.class));
    }

    @Test
    void testUpdatePatientPatientNotFound() {
        Long patientId = 999L;
        DuplicatePatientDTO dto = mockDuplicatePatientDTO();

        when(patientRepository.findById(String.valueOf(patientId))).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
            patientService.updatePatient(patientId, dto);
        });

        assertTrue(ex.getMessage().contains("Patient not found with ID: " + patientId));
        verify(patientRepository).findById(String.valueOf(patientId));
    }

    @Test
    void testUpdatePatientDTOToEntityCopyFailure() {
        Long patientId = 1L;
        DuplicatePatientDTO dto = mockDuplicatePatientDTO();
        DuplicatePatient existingPatient = new DuplicatePatient();

        when(patientRepository.findById(String.valueOf(patientId))).thenReturn(Optional.of(existingPatient));

        try (MockedStatic<BeanUtils> mockedStatic = mockStatic(BeanUtils.class)) {
            mockedStatic.when(() -> BeanUtils.copyProperties(existingPatient, dto))
                    .thenThrow(new RuntimeException("Simulated DTO ➝ Entity copy failure"));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> {
                patientService.updatePatient(patientId, dto);
            });

            assertTrue(ex.getMessage().contains("Error copying properties from DTO to entity"));
        }
    }

    @Test
    void testUpdatePatientEntityToDTOCopyFailure() throws Exception {
        Long patientId = 1L;
        DuplicatePatientDTO dto = mockDuplicatePatientDTO();
        DuplicatePatient existingPatient = new DuplicatePatient();
        BeanUtils.copyProperties(existingPatient, dto);

        when(patientRepository.findById(String.valueOf(patientId))).thenReturn(Optional.of(existingPatient));
        when(patientRepository.save(any(DuplicatePatient.class))).thenReturn(existingPatient);

        try (MockedStatic<BeanUtils> mockedStatic = mockStatic(BeanUtils.class)) {
            mockedStatic.when(() -> BeanUtils.copyProperties(existingPatient, dto))
                    .thenAnswer(invocation -> null);

            mockedStatic.when(() -> BeanUtils.copyProperties(any(DuplicatePatientDTO.class), eq(existingPatient)))
                    .thenThrow(new RuntimeException("Simulated Entity ➝ DTO copy failure"));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> {
                patientService.updatePatient(patientId, dto);
            });

            assertTrue(ex.getMessage().contains("Error copying properties from entity to DTO"));
        }
    }

    @Test
    void testGetPatientByIdSuccess() throws Exception {
        String patientId = "DUP12345";
        DuplicatePatient patient = new DuplicatePatient();
        DuplicatePatientDTO expectedDTO = mockDuplicatePatientDTO();

        BeanUtils.copyProperties(patient, expectedDTO);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        DuplicatePatientDTO result = patientService.getPatientById(patientId);

        assertNotNull(result);
        assertEquals(expectedDTO.getDuplicatePatientId(), result.getDuplicatePatientId());
        assertEquals(expectedDTO.getCorrectPatientId(), result.getCorrectPatientId());
        verify(patientRepository).findById(patientId);
    }

    @Test
    void testGetPatientByIdPatientNotFound() {
        String patientId = "UNKNOWN123";

        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
            patientService.getPatientById(patientId);
        });

        assertTrue(ex.getMessage().contains("Patient not found with ID: " + patientId));
        verify(patientRepository).findById(patientId);
    }

    @Test
    void testGetPatientByIdCopyPropertiesFailure() {
        String patientId = "DUP001";

        DuplicatePatient patient = new DuplicatePatient();
        patient.setDuplicatePatientId(patientId);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        try (MockedStatic<BeanUtils> mockedStatic = mockStatic(BeanUtils.class)) {
            mockedStatic.when(() -> BeanUtils.copyProperties(any(DuplicatePatientDTO.class), eq(patient)))
                    .thenThrow(new RuntimeException("Simulated copy failure"));

            RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
                patientService.getPatientById(patientId);
            });

            assertTrue(thrown.getMessage().contains("Error copying properties from entity to DTO"));
        }
    }

    @Test
    void testGetAllPatientsSuccess() throws Exception {
        DuplicatePatientDTO dto = mockDuplicatePatientDTO();
        DuplicatePatient patient = new DuplicatePatient();
        BeanUtils.copyProperties(patient, dto);

        List<DuplicatePatient> patientList = List.of(patient);

        when(patientRepository.findAll()).thenReturn(patientList);

        List<DuplicatePatientDTO> result = patientService.getAllPatients();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto.getDuplicatePatientId(), result.get(0).getDuplicatePatientId());
        verify(patientRepository).findAll();
    }

    @Test
    void testGetAllPatientsCopyFailure() {
        DuplicatePatient patient = new DuplicatePatient();
        List<DuplicatePatient> patientList = List.of(patient);

        when(patientRepository.findAll()).thenReturn(patientList);

        try (MockedStatic<BeanUtils> mockedStatic = mockStatic(BeanUtils.class)) {
            mockedStatic.when(() -> BeanUtils.copyProperties(any(DuplicatePatientDTO.class), eq(patient)))
                    .thenThrow(new RuntimeException("Simulated copy error"));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> {
                patientService.getAllPatients();
            });

            assertTrue(ex.getMessage().contains("Error copying properties from entity to DTO"));
        }

        verify(patientRepository).findAll();
    }

    @Test
    void testDeletePatientSuccess() {
        Long patientId = 123L;
        DuplicatePatient patient = new DuplicatePatient();
        patient.setDuplicatePatientId("DUP123");

        when(patientRepository.findById(String.valueOf(patientId))).thenReturn(Optional.of(patient));

        patientService.deletePatient(patientId);

        verify(patientRepository).findById(String.valueOf(patientId));
        verify(patientRepository).delete(patient);
    }

    @Test
    void testDeletePatientPatientNotFound() {
        Long patientId = 123L;

        when(patientRepository.findById(String.valueOf(patientId))).thenReturn(Optional.empty());

        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
            patientService.deletePatient(patientId);
        });

        assertTrue(thrown.getMessage().contains("Patient not found with ID: " + patientId));
        verify(patientRepository, never()).delete(any());
    }

    @Test
    void testGetCorrectPatientIdSuccess() {
        String duplicatePatientId = "DUP123";
        String expectedCorrectPatientId = "CORRECT456";

        DuplicatePatient mockPatient = new DuplicatePatient();
        mockPatient.setDuplicatePatientId(duplicatePatientId);
        mockPatient.setCorrectPatientId(expectedCorrectPatientId);

        when(patientRepository.findByDuplicatePatientId(duplicatePatientId))
                .thenReturn(Optional.of(mockPatient));

        String result = patientService.getCorrectPatientId(duplicatePatientId);

        assertEquals(mockPatient.getCorrectPatientId(), result);
        verify(patientRepository, times(1)).findByDuplicatePatientId(duplicatePatientId);
    }

    @Test
    void testGetCorrectPatientIdEmptyInput() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            patientService.getCorrectPatientId("   ");
        });

        assertEquals("Patient ID must not be null or empty.", exception.getMessage());
    }

    private DuplicatePatientDTO mockDuplicatePatientDTO() {
        DuplicatePatientDTO dto = new DuplicatePatientDTO();
        dto.setDuplicatePatientId("DUP12345");
        dto.setCorrectPatientId("COR12345");
        dto.setReplacementDate(new Date());
        dto.setPatientSerGrpCode("GRP001");
        dto.setPatientCatCode("CAT001");
        dto.setOldPatientId("OLD001");
        dto.setTitleCode("MR");
        dto.setFirstName("John");
        dto.setSecondName("Michael");
        dto.setThirdName("Anthony");
        dto.setLastName("Doe");
        dto.setShortName("JMA Doe");
        dto.setArabSndxFirstName("JHN");
        dto.setArabSndxSecondName("MCHL");
        dto.setArabSndxThirdName("ANTH");
        dto.setArabSndxLastName("DO");
        dto.setAlternateIdType("PASSPORT");
        dto.setAlternateIdNum("P12345678");
        dto.setAlternateIdExpDate(new Date());
        dto.setAlternateId2Type("DRIVER_LICENSE");
        dto.setAlternateId2Num("DL987654");
        dto.setAlternateId2ExpDate(new Date());
        dto.setDateOfBirth(new Date());
        dto.setSex("M");
        dto.setNationalityCode("IN");
        dto.setReligionCode("REL001");
        dto.setResTelNum("1234567890");
        dto.setOtherContactNum("0987654321");
        dto.setPlaceOfBirth("Chennai");
        dto.setRegnDate(new Date());
        dto.setAddedById("admin");
        dto.setAddedDate(new Date());
        dto.setStatus("ACTIVE");
        return dto;
    }

}
