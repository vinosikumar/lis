package com.user.service;

import com.user.exception.ResourceNotFoundException;
import com.user.repository.MenuOptionRepository;
import com.user.service.impl.MenuOptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class MenuOptionServiceImplTest {

    @Mock
    private MenuOptionRepository menuOptionRepository;

    @InjectMocks
    private MenuOptionServiceImpl menuOptionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getFunctionIdForReviewTransactionSuccessForRlReviewTrn(){
        String menuId = "menuId";
        Object[] row = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_TRANSACTION", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResults = Collections.singletonList(row);
        Object[] rowForRL = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_REVIEW_TRN", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResultsForRL = Collections.singletonList(rowForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(menuId)).thenReturn(expectedResults);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(row[4].toString())).thenReturn(expectedResultsForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(rowForRL[4].toString())).thenReturn(expectedResultsForRL);
        List<String> functionIdForReviewTransaction = menuOptionService.getFunctionIdForReviewTransaction(menuId);
        assertNotNull(functionIdForReviewTransaction);
    }

    @Test
    void getFunctionIdForReviewTransactionSuccessForRlSpecTrn(){
        String menuId = "menuId";
        Object[] row = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_TRANSACTION", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResults = Collections.singletonList(row);
        Object[] rowForRL = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_SPEC_TRN", "MD", "FUNC001",
                "param1=value1&param2=value2", "Registration",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResultsForRL = Collections.singletonList(rowForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(menuId)).thenReturn(expectedResults);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(row[4].toString())).thenReturn(expectedResultsForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(rowForRL[4].toString())).thenReturn(expectedResultsForRL);
        List<String> functionIdForReviewTransaction = menuOptionService.getFunctionIdForReviewTransaction(menuId);
        assertNotNull(functionIdForReviewTransaction);
    }

    @Test
    void getFunctionIdForReviewTransactionSuccessForRlResultTrn(){
        String menuId = "menuId";
        Object[] row = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_TRANSACTION", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResults = Collections.singletonList(row);
        Object[] rowForRL = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_RESULT_TRN", "MD", "FUNC001",
                "param1=value1&param2=value2", "By Specimen",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResultsForRL = Collections.singletonList(rowForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(menuId)).thenReturn(expectedResults);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(row[4].toString())).thenReturn(expectedResultsForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(rowForRL[4].toString())).thenReturn(expectedResultsForRL);
        List<String> functionIdForReviewTransaction = menuOptionService.getFunctionIdForReviewTransaction(menuId);
        assertNotNull(functionIdForReviewTransaction);
    }

    @Test
    void getFunctionIdForReviewTransactionFailureWhenSubMenuIsEmpty(){
        String menuId = "menuId";
        List<Object[]> expectedResults = Collections.emptyList();
        when(menuOptionRepository.findSubMenuDetailsByMenuId(menuId)).thenReturn(expectedResults);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> menuOptionService.getFunctionIdForReviewTransaction(menuId));
        assertEquals("No submenus found for menu ID: " + menuId, resourceNotFoundException.getMessage());
    }

    @Test
    void getFunctionIdForReviewTransactionFailureWhenRlTransactionIsNotFound(){
        String menuId = "menuId";
        Object[] row = new Object[]{
                "MENU001", 1L, 1001L, "S", "RT_TRANSACTION", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResults = Collections.singletonList(row);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(menuId)).thenReturn(expectedResults);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> menuOptionService.getFunctionIdForReviewTransaction(menuId));
        assertEquals("RL_TRANSACTION not found under menu ID: " + menuId, resourceNotFoundException.getMessage());
    }

    @Test
    void getFunctionIdForReviewTransactionFailureWhenRlTransactionSubMenuIsEmpty(){
        String menuId = "menuId";
        Object[] row = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_TRANSACTION", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResults = Collections.singletonList(row);
        List<Object[]> expectedResultsForRL = Collections.emptyList();
        when(menuOptionRepository.findSubMenuDetailsByMenuId(menuId)).thenReturn(expectedResults);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(row[4].toString())).thenReturn(expectedResultsForRL);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> menuOptionService.getFunctionIdForReviewTransaction(menuId));
        assertEquals("No submenus found under RL_TRANSACTION.", resourceNotFoundException.getMessage());
    }

    @Test
    void getFunctionIdForReviewTransactionFailureWhenRlTransactionFunctionIdIsEmpty(){
        String menuId = "menuId";
        Object[] row = new Object[]{
                "MENU001", 1L, 1001L, "S", "RL_TRANSACTION", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResults = Collections.singletonList(row);
        Object[] rowForRL = new Object[]{
                "MENU001", 1L, 1001L, "S", "RT_REVIEW_TRN", "MD", "FUNC001",
                "param1=value1&param2=value2", "User Management",
                "Y", "Y", "N", "Y", "N",
                "ADM", new Date(), "WS001",
                "MOD001", new Date(), "WS002"
        };
        List<Object[]> expectedResultsForRL = Collections.singletonList(rowForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(menuId)).thenReturn(expectedResults);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(row[4].toString())).thenReturn(expectedResultsForRL);
        when(menuOptionRepository.findSubMenuDetailsByMenuId(rowForRL[4].toString())).thenReturn(expectedResultsForRL);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> menuOptionService.getFunctionIdForReviewTransaction(menuId));
        assertEquals("No relevant FUNCTION_IDs found for RL_REVIEW_TRN, RL_SPEC_TRN, or RL_RESULT_TRN.", resourceNotFoundException.getMessage());
    }
}
