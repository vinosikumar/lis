package com.user.controller;

import com.user.dto.MenuOptionDTO;
import com.user.exception.InvalidInputException;
import com.user.exception.ResourceNotFoundException;
import com.user.service.ResponsibilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResponsibilityControllerTest {

    @InjectMocks
    private ResponsibilityController responsibilityController;

    @Mock
    private ResponsibilityService responsibilityService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetMenuDetailsByResponsibilityId_ValidId() {
        String responsibilityId = "testRespId";
        MenuOptionDTO menuOptionDTO = new MenuOptionDTO();
        menuOptionDTO.setMenuId("menu1");

        when(responsibilityService.getMenuDetailsByResponsibilityId(responsibilityId)).thenReturn(menuOptionDTO);

        ResponseEntity<MenuOptionDTO> response = responsibilityController.getMenuDetailsByResponsibilityId(responsibilityId);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(menuOptionDTO, response.getBody());
        verify(responsibilityService, times(1)).getMenuDetailsByResponsibilityId(responsibilityId);
    }

    @Test
    void testGetMenuDetailsByResponsibilityId_InvalidId() {
        String responsibilityId = "";

        InvalidInputException exception = assertThrows(InvalidInputException.class, () -> {
            responsibilityController.getMenuDetailsByResponsibilityId(responsibilityId);
        });

        assertEquals("Responsibility ID cannot be null or empty.", exception.getMessage());
        verify(responsibilityService, never()).getMenuDetailsByResponsibilityId(anyString());
    }

    @Test
    void testGetMenuDetailsByResponsibilityId_NotFound() {
        String responsibilityId = "testRespId";

        when(responsibilityService.getMenuDetailsByResponsibilityId(responsibilityId)).thenReturn(null);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            responsibilityController.getMenuDetailsByResponsibilityId(responsibilityId);
        });

        assertEquals("No menu details found for responsibility ID: testRespId", exception.getMessage());
        verify(responsibilityService, times(1)).getMenuDetailsByResponsibilityId(responsibilityId);
    }
}
