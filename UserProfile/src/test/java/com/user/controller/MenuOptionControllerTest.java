package com.user.controller;

import com.user.exception.InvalidInputException;
import com.user.service.MenuOptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MenuOptionControllerTest {

    @InjectMocks
    private MenuOptionController menuOptionController;

    @Mock
    private MenuOptionService menuOptionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetFunctionIdsForReviewTransaction_ValidMenuId() {
        String menuId = "testMenuId";
        List<String> functionIds = List.of("func1", "func2");

        when(menuOptionService.getFunctionIdForReviewTransaction(menuId)).thenReturn(functionIds);

        ResponseEntity<List<String>> response = menuOptionController.getFunctionIdsForReviewTransaction(menuId);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(functionIds, response.getBody());
        verify(menuOptionService, times(1)).getFunctionIdForReviewTransaction(menuId);
    }

    @Test
    void testGetFunctionIdsForReviewTransaction_InvalidMenuId() {
        String menuId = "";

        InvalidInputException exception = assertThrows(InvalidInputException.class, () -> {
            menuOptionController.getFunctionIdsForReviewTransaction(menuId);
        });

        assertEquals("Menu ID cannot be null or empty.", exception.getMessage());
        verify(menuOptionService, never()).getFunctionIdForReviewTransaction(anyString());
    }

    @Test
    void testGetFunctionIdsForReviewTransaction_NoFunctionIdsFound() {
        String menuId = "testMenuId";

        when(menuOptionService.getFunctionIdForReviewTransaction(menuId)).thenReturn(Collections.emptyList());

        ResponseEntity<List<String>> response = menuOptionController.getFunctionIdsForReviewTransaction(menuId);

        assertNotNull(response);
        assertEquals(204, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(menuOptionService, times(1)).getFunctionIdForReviewTransaction(menuId);
    }
}
