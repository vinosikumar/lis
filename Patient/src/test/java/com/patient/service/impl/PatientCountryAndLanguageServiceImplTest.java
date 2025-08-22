package com.patient.service.impl;

import com.patient.dto.PatientCountryAndLanguageDTO;
import com.patient.model.PatientCountryAndLanguage;
import com.patient.repository.PatientCountryAndLanguageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientCountryAndLanguageServiceImplTest {

    @Mock
    private PatientCountryAndLanguageRepository repository;

    @InjectMocks
    private PatientCountryAndLanguageServiceImpl service;

    private PatientCountryAndLanguageDTO dto;
    private PatientCountryAndLanguage entity;

    @BeforeEach
    void setUp() {
        dto = new PatientCountryAndLanguageDTO();
        dto.setCountryCode("US");
        dto.setLanguageId("EN");

        entity = new PatientCountryAndLanguage();
        entity.setCountryCode("US");
        entity.setLanguageId("EN");
    }

    @Test
    void testCreateCountryLang() {
        when(repository.save(any(PatientCountryAndLanguage.class))).thenReturn(entity);

        PatientCountryAndLanguageDTO createdDto = service.createCountryLang(dto);

        assertNotNull(createdDto);
        assertEquals(dto.getCountryCode(), createdDto.getCountryCode());
        verify(repository, times(1)).save(any(PatientCountryAndLanguage.class));
    }

    @Test
    void testUpdateCountryLang() {
        when(repository.findById(anyString())).thenReturn(Optional.of(entity));
        when(repository.save(any(PatientCountryAndLanguage.class))).thenReturn(entity);

        PatientCountryAndLanguageDTO updatedDto = service.updateCountryLang("US", dto);

        assertNotNull(updatedDto);
        assertEquals(dto.getCountryCode(), updatedDto.getCountryCode());
        verify(repository, times(1)).findById(anyString());
        verify(repository, times(1)).save(any(PatientCountryAndLanguage.class));
    }

    @Test
    void testGetCountryLangById() {
        when(repository.findById(anyString())).thenReturn(Optional.of(entity));

        PatientCountryAndLanguageDTO foundDto = service.getCountryLangById("US");

        assertNotNull(foundDto);
        assertEquals(entity.getCountryCode(), foundDto.getCountryCode());
        verify(repository, times(1)).findById(anyString());
    }

    @Test
    void testGetAllCountryLangs() {
        when(repository.findAll()).thenReturn(Collections.singletonList(entity));

        List<PatientCountryAndLanguageDTO> dtos = service.getAllCountryLangs();

        assertNotNull(dtos);
        assertEquals(1, dtos.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void testGetNationality() {
        when(repository.findLongDescriptionByCountryCodeAndLanguageId(anyString(), anyString())).thenReturn("American");

        String nationality = service.getNationality("US", "EN");

        assertNotNull(nationality);
        assertEquals("American", nationality);
        verify(repository, times(1)).findLongDescriptionByCountryCodeAndLanguageId(anyString(), anyString());
    }

    @Test
    void testGetCountryLangByIdNotFound() {
        when(repository.findById(anyString())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getCountryLangById("US"));
    }

    @Test
    void testUpdateCountryLangNotFound() {
        when(repository.findById(anyString())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.updateCountryLang("US", dto));
    }

    @Test
    void testGetCountryLangById_withNullCountryCode_shouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.getCountryLangById(null);
        });

        assertEquals("Country code cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetCountryLangById_withEmptyCountryCode_shouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.getCountryLangById("");
        });

        assertEquals("Country code cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetNationality_withNullCountryCode_shouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.getNationality(null, "en"));

        assertEquals("Country code cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetNationality_withEmptyCountryCode_shouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.getNationality("", "en"));

        assertEquals("Country code cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetNationality_withNullLanguageId_shouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.getNationality("IN", null));

        assertEquals("Language ID cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetNationality_withEmptyLanguageId_shouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.getNationality("IN", ""));

        assertEquals("Language ID cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetNationality_whenNationalityNotFound_shouldReturnNull() {
        String countryCode = "IN";
        String languageId = "en";

        when(repository.findLongDescriptionByCountryCodeAndLanguageId(countryCode, languageId)).thenReturn(null);

        String result = service.getNationality(countryCode, languageId);

        assertNull(result);
        verify(repository).findLongDescriptionByCountryCodeAndLanguageId(countryCode, languageId);
    }

}
