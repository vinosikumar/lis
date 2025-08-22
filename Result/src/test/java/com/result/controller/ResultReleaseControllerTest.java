package com.result.controller;

import com.result.dto.OrderCatalogResponseDTO;
import com.result.dto.SaveTransactionDTO;
import com.result.dto.UpdateRecordForCompletion;
import com.result.exception.BusinessException;
import com.result.service.ResultReleaseService;
import com.result.service.impl.ReleaseButtonServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultReleaseControllerTest {

    @Mock
    private ResultReleaseService resultReleaseService;

    @Mock
    private ReleaseButtonServiceImpl releaseButtonServiceImpl;

    @InjectMocks
    private ResultReleaseController controller;

    @Test
    void testGetReferralLabDesc() {
        when(resultReleaseService.getReferralLabDesc("code123")).thenReturn("Test Lab");
        String result = controller.getReferralLabDesc("code123");
        assertEquals("Test Lab", result);
    }

    @Test
    void testInsertOrder() {
        when(resultReleaseService.rlInsertOrder(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(123);
        ResponseEntity<Integer> response = controller.insertOrder("hdr", "ord1", "type", "item", "req1", "line1",
                "tech", "127.0.0.1", "fac1", "Y");
        assertEquals(123, response.getBody());
    }

    @Test
    void testUpdateOrderLineStatusCan() {
        controller.updateOrderLineStatusCan("ord1", "type", "test", "cancel", "status", "user", "fac1");
        verify(resultReleaseService).updateOrderLineStatusCan("ord1", "type", "test", "cancel", "status", "user", "fac1");
    }

    @Test
    void testGetOrderCatalog() {
        OrderCatalogResponseDTO dto = new OrderCatalogResponseDTO();
        when(resultReleaseService.createDtoForGetOrderCatalogDetails("mod", "item", "ep")).thenReturn(dto);
        ResponseEntity<OrderCatalogResponseDTO> response = controller.getOrderCatalog("mod", "item", "ep");
        assertEquals(dto, response.getBody());
    }

    @Test
    void testBlUpdateCatalog() {
        UpdateRecordForCompletion dto = new UpdateRecordForCompletion();
        when(resultReleaseService.blUpdIntRecForChrgStage("fac", "mod", "ord", "line", "item")).thenReturn(dto);
        ResponseEntity<UpdateRecordForCompletion> response =
                controller.blUpdateCatalog("fac", "mod", "ord", "line", "item");
        assertEquals(dto, response.getBody());
    }

    @Test
    void testGetPractitioner() {
        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("doctor", "Dr. House");

        when(resultReleaseService.getPractitioner("fac1", "user1")).thenReturn(mockMap);
        ResponseEntity<Map<String, Object>> response = controller.getPractitioner("fac1", "user1");

        assertEquals(mockMap, response.getBody());
    }

    @Test
    void testGetPractitioner_MissingParam() {
        BusinessException thrown = assertThrows(BusinessException.class,
                () -> controller.getPractitioner("", "user1"));
        assertEquals("ERROR_MISSING_PARAM", thrown.getErrorCode());
    }

    @Test
    void testFlrSaveTransaction() throws IOException, ParseException, InterruptedException {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", "saved");

        when(releaseButtonServiceImpl.flrSaveTransaction(dto, "CALL_FUNC", "red", "N")).thenReturn(responseMap);

        Map<String, Object> result = controller.flrSaveTransaction(dto, "CALL_FUNC", "red", "N", "WG1");

        assertEquals(responseMap, result);
    }

    @Test
    void testGetReferralLabDesc_NullResult() {
        when(resultReleaseService.getReferralLabDesc("code123")).thenReturn(null);
        String result = controller.getReferralLabDesc("code123");
        assertNull(result);
    }

    @Test
    void testInsertOrder_VerifyParams() {
        controller.insertOrder("hdr", "ord1", "type", "item", "req1", "line1", "tech", "ip", "fac1", "Y");
        verify(resultReleaseService).rlInsertOrder("hdr", "ord1", "type", "item", "req1", "line1", "tech", "ip", "fac1", "Y");
    }

    @Test
    void testUpdateOrderLineStatusCan_EmptyStrings() {
        controller.updateOrderLineStatusCan("", "", "", "", "", "", "");
        verify(resultReleaseService).updateOrderLineStatusCan("", "", "", "", "", "", "");
    }

    @Test
    void testGetOrderCatalog_NullResponse() {
        when(resultReleaseService.createDtoForGetOrderCatalogDetails("mod", "item", "ep")).thenReturn(null);
        ResponseEntity<OrderCatalogResponseDTO> response = controller.getOrderCatalog("mod", "item", "ep");
        assertNull(response.getBody());
    }

    @Test
    void testBlUpdateCatalog_NullResponse() {
        when(resultReleaseService.blUpdIntRecForChrgStage("fac", "mod", "ord", "line", "item")).thenReturn(null);
        ResponseEntity<UpdateRecordForCompletion> response = controller.blUpdateCatalog("fac", "mod", "ord", "line", "item");
        assertNull(response.getBody());
    }

    @Test
    void testGetPractitioner_MissingUserId() {
        BusinessException thrown = assertThrows(BusinessException.class,
                () -> controller.getPractitioner("fac1", ""));
        assertEquals("ERROR_MISSING_PARAM", thrown.getErrorCode());
    }

    @Test
    void testFlrSaveTransaction_NullResponse() throws IOException, ParseException, InterruptedException {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        when(releaseButtonServiceImpl.flrSaveTransaction(dto, "FUNC", "color", "Y")).thenReturn(null);

        Map<String, Object> result = controller.flrSaveTransaction(dto, "FUNC", "color", "Y", "WGL");

        assertNull(result);
    }

    @Test
    void testFlrSaveTransaction_ServiceThrowsException() throws IOException, ParseException, InterruptedException {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        when(releaseButtonServiceImpl.flrSaveTransaction(any(), any(), any(), any())).thenThrow(new IOException("IO Error"));

        assertThrows(IOException.class, () -> controller.flrSaveTransaction(dto, "FUNC", "color", "N", "FAC"));
    }

    @Test
    void validateRequestParams_whenValueIsNull_shouldThrowBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                controller.validateRequestParams(null, "param1")
        );
        assertEquals("ERROR_MISSING_PARAM", ex.getErrorCode());
        assertEquals("param1 cannot be null or empty.", ex.getExceptionMessage());
    }

    @Test
    void validateRequestParams_whenValueIsBlank_shouldThrowBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                controller.validateRequestParams("   ", "param2")
        );
        assertEquals("ERROR_MISSING_PARAM", ex.getErrorCode());
        assertEquals("param2 cannot be null or empty.", ex.getExceptionMessage());
    }

    @Test
    void validateRequestParams_whenValueIsValid_shouldNotThrow() {
        assertDoesNotThrow(() -> controller.validateRequestParams("valid", "param3"));
    }

}
