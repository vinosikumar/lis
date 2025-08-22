package com.user.service;

import com.user.repository.SmMessageViewRepository;
import com.user.service.impl.GlobalServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class GlobalServiceImplTest {


    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @InjectMocks
    private GlobalServiceImpl globalService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getErrorCodeDefinitionSuccess(){
        String lang = "lang";
        String screen = "screen";
        List<String> data = List.of("1234");
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("errorMessage");
        ResponseEntity<List<Map<String, String>>> errorCodeDefinition = globalService.getErrorCodeDefinition(lang, screen, data);
        List<Map<String, String>> errorCodeDefinitionBody = errorCodeDefinition.getBody();
        assertNotNull(errorCodeDefinitionBody);
        assertEquals(1, errorCodeDefinitionBody.size());
    }

    @Test
    void getErrorCodeDefinitionEmptyData(){
        String lang = "lang";
        String screen = "screen";
        List<String> data = List.of("1234");
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn(null);
        ResponseEntity<List<Map<String, String>>> errorCodeDefinition = globalService.getErrorCodeDefinition(lang, screen, data);
        List<Map<String, String>> errorCodeDefinitionBody = errorCodeDefinition.getBody();
        assertNotNull(errorCodeDefinitionBody);
        assertEquals(1, errorCodeDefinitionBody.size());
    }

    @Test
    void getErrorCodeDefinitionFailure(){
        String lang = "lang";
        String screen = "screen";
        List<String> data = List.of("1234");
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenThrow(new RuntimeException("Simulated repository error"));
        ResponseEntity<List<Map<String, String>>> errorCodeDefinition = globalService.getErrorCodeDefinition(lang, screen, data);
        List<Map<String, String>> errorCodeDefinitionBody = errorCodeDefinition.getBody();
        assertNotNull(errorCodeDefinitionBody);
        assertEquals(1, errorCodeDefinitionBody.size());
    }
}
