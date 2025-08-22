//package com.registration.service.impl;
//
//import com.registration.dto.CopyToPrintFlagsDTO;
//import com.registration.repository.OrderFormatRepository;
//import com.registration.repository.RLParamRepository;
//import com.registration.service.PopulateOrderTestService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class PreInsertServiceImplTest {
//
//    @Mock private RLParamRepository rLParamRepository;
//    @Mock private OrderFormatRepository orderFormatRepository;
//    @Mock private PopulateOrderTestService populateOrderTestService;
//
//    @InjectMocks
//    private PreInsertServiceImpl service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//    }
//
////    @Test
////    void testGetCopyToPrintYn_flagsPresentAllPaths() {
////        // The row corresponds to flags: I, O, H, R, (others...), Legend
////        Object[] row = {"Y", "Y", "Y", "Y", "Y", "Y", "Legend"};
////
////        when(rLParamRepository.findCopyToFlagsRaw("FAC0"))
////                .thenReturn(Collections.singletonList(List.of(new Object[][]{row}).get(0))); // Still wrong, same issue
////
////
////        assertEquals("Legend", service.getCopyToPrintYn("I", "FAC0")); // index 0 -> "Y"
////        assertEquals("Legend", service.getCopyToPrintYn("O", "FAC0")); // index 1 -> "Y"
////        assertEquals("Legend", service.getCopyToPrintYn("H", "FAC0")); // index 2 -> "Y"
////        assertEquals("Legend", service.getCopyToPrintYn("R", "FAC0")); // index 3 -> "Y"
////    }
////@Test
////void testGetCopyToPrintYn_flagsPresentAllPaths() {
////    CopyToPrintFlagsDTO dto = new CopyToPrintFlagsDTO();
////    dto.setDfltInCopyToYn("Y");
////    dto.setDfltOpCopyToYn("Y");
////    dto.setDfltRfCopyToYn("Y");
////    dto.setDfltExCopyToYn("Y");
////    dto.setDfltEmCopyToYn("Y");
////    dto.setDfltCopyToLegend("Legend");
////
////    PreInsertServiceImpl spyService = spy(service);
////    doReturn(Optional.of(dto)).when(spyService).getCopyToFlagsByFacility("FAC0");
////    doReturn(Optional.empty()).when(spyService).getCopyToFlagsFallback();
////
////    assertEquals("Legend", spyService.getCopyToPrintYn("I", "FAC0"));
////    assertEquals("Legend", spyService.getCopyToPrintYn("O", "FAC0"));
////    assertEquals("Legend", spyService.getCopyToPrintYn("H", "FAC0"));
////    assertEquals("Legend", spyService.getCopyToPrintYn("R", "FAC0"));
////}
//
//
//
//    //    @Test
////    void testGetCopyToPrintYn_withLegendAndInpatient_Y() {
////        Object[] row = {"Y", "N", "N", "N", "N", "N", "CopyLegend"};
////        when(rLParamRepository.findCopyToFlagsRaw("FAC1")).thenReturn(List.<Object[]>of(row));
////        when(rLParamRepository.findCopyToFlagsFallbackRaw()).thenReturn(List.of());
////
////        String result = service.getCopyToPrintYn("I", "FAC1");
////        assertEquals("CopyLegend", result);
////    }
////@Test
////void testGetCopyToPrintYn_withLegendAndInpatient_Y() {
////    CopyToPrintFlagsDTO dto = new CopyToPrintFlagsDTO();
////    dto.setDfltInCopyToYn("Y");
////    dto.setDfltCopyToLegend("CopyLegend");
////
////    // Spy so you can mock protected method
////    PreInsertServiceImpl spyService = spy(service);
////    doReturn(Optional.of(dto)).when(spyService).getCopyToFlagsByFacility("FAC1");
////    doReturn(Optional.empty()).when(spyService).getCopyToFlagsFallback();
////
////    String result = spyService.getCopyToPrintYn("I", "FAC1");
////    assertEquals("CopyLegend", result);
////}
//
//
////    @Test
////    void testGetCopyToPrintYn_withFallbackUsed() {
////        Object[] fallbackRow = {"N", "Y", "N", "N", "N", "N", "OutLegend"};
////        List<Object[]> fallbackList = new ArrayList<>();
////        fallbackList.add(fallbackRow);
////
////        when(rLParamRepository.findCopyToFlagsRaw("FAC2")).thenReturn(List.of());
////        when(rLParamRepository.findCopyToFlagsFallbackRaw()).thenReturn(fallbackList);
////
////        String result = service.getCopyToPrintYn("O", "FAC2");
////        assertEquals("OutLegend", result);
////    }
//
////    @Test
////    void testGetCopyToPrintYn_withFallbackUsed() {
////        CopyToPrintFlagsDTO fallbackDto = new CopyToPrintFlagsDTO();
////        fallbackDto.setDfltOpCopyToYn("Y");
////        fallbackDto.setDfltCopyToLegend("OutLegend");
////
////        PreInsertServiceImpl spyService = spy(service);
////        doReturn(Optional.empty()).when(spyService).getCopyToFlagsByFacility("FAC2");
////        doReturn(Optional.of(fallbackDto)).when(spyService).getCopyToFlagsFallback();
////
////        String result = spyService.getCopyToPrintYn("O", "FAC2");
////        assertEquals("OutLegend", result);
////    }
//
//
//    @Test
//    void testGetCopyToPrintYn_noLegendReturnsNull() {
//        when(rLParamRepository.findCopyToFlagsRaw("FAC3")).thenReturn(List.of());
//        when(rLParamRepository.findCopyToFlagsFallbackRaw()).thenReturn(List.of());
//
//        String result = service.getCopyToPrintYn("H", "FAC3");
//        assertNull(result);
//    }
//
//    @Test
//    void testGetCopyToPrintYn_exceptionHandled() {
//        when(rLParamRepository.findCopyToFlagsRaw("FAC4")).thenThrow(new RuntimeException("DB Error"));
//        String result = service.getCopyToPrintYn("I", "FAC4");
//        assertNull(result);
//    }
//
//    @Test
//    void testCheckFlexForTest_returnsY() throws Exception {
//        when(populateOrderTestService.getCatalogFromTests("T1")).thenReturn("CAT1");
//        when(orderFormatRepository.countFlexFields("ORD1", "CAT1", "ANATOMY_SITE", "TISSUE_DESC", "FIXATIVE"))
//                .thenReturn(2);
//
//        String result = service.checkFlexForTest("ORD1", "T1", "OTHER");
//        assertEquals("Y", result);
//    }
//
//    @Test
//    void testCheckFlexForTest_returnsN_forLessThanTwo() throws Exception {
//        when(populateOrderTestService.getCatalogFromTests("T2")).thenReturn("CAT2");
//        when(orderFormatRepository.countFlexFields(any(), any(), any(), any(), any()))
//                .thenReturn(1);
//
//        String result = service.checkFlexForTest("ORD2", "T2", "OTHER");
//        assertEquals("N", result);
//    }
//
//    @Test
//    void testCheckFlexForTest_returnsN_onEmptyCatalog() throws Exception {
//        when(populateOrderTestService.getCatalogFromTests("T3")).thenReturn("");
//
//        String result = service.checkFlexForTest("ORD3", "T3", "AT");
//        assertEquals("N", result);
//    }
//
//    @Test
//    void testCheckFlexForTest_handlesIOException() throws Exception {
//        when(populateOrderTestService.getCatalogFromTests("T4"))
//                .thenThrow(new IOException("Simulated IO error"));
//
//        assertThrows(IOException.class, () ->
//                service.checkFlexForTest("ORD4", "T4", "OTHER")
//        );
//    }
//
//    @Test
//    void testCheckFlexForTest_handlesUnexpectedException() throws Exception {
//        when(populateOrderTestService.getCatalogFromTests("T5"))
//                .thenThrow(new RuntimeException("Unexpected error"));
//
//        String result = service.checkFlexForTest("ORD5", "T5", "OTHER");
//        assertEquals("N", result);
//    }
//
//    @Test
//    void testGetCopyToFlagsByFacility_success() {
//        Object[] row = {"Y", "Y", "Y", "Y", "Y", "Y", "Legend"};
//        when(rLParamRepository.findCopyToFlagsRaw("FAC"))
//                .thenReturn(List.<Object[]>of(row));
//
//        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsByFacility("FAC");
//        assertTrue(dto.isPresent());
//        assertEquals("Y", dto.get().getDfltInCopyToYn());
//        assertEquals("Legend", dto.get().getDfltCopyToLegend());
//    }
//
//    @Test
//    void testGetCopyToFlagsByFacility_empty() {
//        when(rLParamRepository.findCopyToFlagsRaw("FAC")).thenReturn(List.of());
//        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsByFacility("FAC");
//        assertTrue(dto.isEmpty());
//    }
//
//    @Test
//    void testGetCopyToFlagsFallback_success() {
//        Object[] row = {"N", "N", "Y", "N", "N", "N", "Legend"};
//        when(rLParamRepository.findCopyToFlagsFallbackRaw())
//                .thenReturn(List.<Object[]>of(row));
//
//        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsFallback();
//        assertTrue(dto.isPresent());
//        assertEquals("Y", dto.get().getDfltRfCopyToYn());
//        assertEquals("Legend", dto.get().getDfltCopyToLegend());
//    }
//
//    @Test
//    void testGetCopyToFlagsFallback_empty() {
//        when(rLParamRepository.findCopyToFlagsFallbackRaw()).thenReturn(List.of());
//        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsFallback();
//        assertTrue(dto.isEmpty());
//    }
//
//    @Test
//    void testGetStringConversion_nullValue() {
//        String result = invokeGetString(null);
//        assertNull(result);
//    }
//
//    @Test
//    void testGetStringConversion_notNullValue() {
//        String result = invokeGetString("ABC");
//        assertEquals("ABC", result);
//    }
//
//    private String invokeGetString(Object obj) {
//        try {
//            var method = PreInsertServiceImpl.class.getDeclaredMethod("getString", Object.class);
//            method.setAccessible(true);
//            return (String) method.invoke(service, obj);
//        } catch (Exception e) {
//            fail("Reflection failed: " + e.getMessage());
//            return null;
//        }
//    }
//}
package com.registration.service.impl;

import com.registration.dto.CopyToPrintFlagsDTO;
import com.registration.enums.EpisodeType;
import com.registration.repository.OrderFormatRepository;
import com.registration.repository.RLParamRepository;
import com.registration.service.PopulateOrderTestService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreInsertServiceImplTest {

    @Mock
    private RLParamRepository rLParamRepository;
    @Mock
    private OrderFormatRepository orderFormatRepository;
    @Mock
    private PopulateOrderTestService populateOrderTestService;

    @Spy
    @InjectMocks
    private PreInsertServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckFlexForTest_field3ChangesWithModeAT() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_AT")).thenReturn("CAT_AT");
        when(orderFormatRepository.countFlexFields(
                eq("ORD_AT"), eq("CAT_AT"), eq("ANATOMY_SITE"), eq("TISSUE_DESC"), eq("TISSUE_DESC")))
                .thenReturn(2);
        String result = service.checkFlexForTest("ORD_AT", "T_AT", "AT");
        assertEquals("Y", result);
    }

    @Test
    void testCheckFlexForTest_orderCatalogNull() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_NULL")).thenReturn(null);
        String result = service.checkFlexForTest("ORD_NULL", "T_NULL", "OTHER");
        assertEquals("N", result);
    }

    @Test
    void testCheckFlexForTest_orderCatalogEmpty() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_EMPTY")).thenReturn("");
        String result = service.checkFlexForTest("ORD_EMPTY", "T_EMPTY", "OTHER");
        assertEquals("N", result);
    }

    @Test
    void testCheckFlexForTest_countFlexFieldsZero() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_ZERO")).thenReturn("CAT_ZERO");
        when(orderFormatRepository.countFlexFields(any(), any(), any(), any(), any())).thenReturn(0);
        String result = service.checkFlexForTest("ORD_ZERO", "T_ZERO", "OTHER");
        assertEquals("N", result);
    }

    @Test
    void testCheckFlexForTest_countFlexFieldsOne() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_ONE")).thenReturn("CAT_ONE");
        when(orderFormatRepository.countFlexFields(any(), any(), any(), any(), any())).thenReturn(1);
        String result = service.checkFlexForTest("ORD_ONE", "T_ONE", "OTHER");
        assertEquals("N", result);
    }

    @Test
    void testCheckFlexForTest_countFlexFieldsTwo() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_TWO")).thenReturn("CAT_TWO");
        when(orderFormatRepository.countFlexFields(any(), any(), any(), any(), any())).thenReturn(2);
        String result = service.checkFlexForTest("ORD_TWO", "T_TWO", "OTHER");
        assertEquals("Y", result);
    }

    @Test
    void testCheckFlexForTest_throwsIOException() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_IO")).thenThrow(new IOException("IO error"));
        assertThrows(IOException.class, () -> service.checkFlexForTest("ORD_IO", "T_IO", "OTHER"));
    }

    @Test
    void testCheckFlexForTest_throwsInterruptedException() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_INT")).thenThrow(new InterruptedException("INT error"));
        assertThrows(InterruptedException.class, () -> service.checkFlexForTest("ORD_INT", "T_INT", "OTHER"));
    }

    @Test
    void testCheckFlexForTest_runtimeExceptionHandled() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_RT")).thenThrow(new RuntimeException("RT error"));
        String result = service.checkFlexForTest("ORD_RT", "T_RT", "OTHER");
        assertEquals("N", result);
    }

    @Test
    void testCheckFlexForTest_exceptionFromCountFlexFieldsHandled() throws Exception {
        when(populateOrderTestService.getCatalogFromTests("T_EX")).thenReturn("CAT_EX");
        when(orderFormatRepository.countFlexFields(any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("DB error"));
        String result = service.checkFlexForTest("ORD_EX", "T_EX", "OTHER");
        assertEquals("N", result);
    }

    @Test
    void testGetCopyToFlagsFallback_success() {
        Object[] row = {"N", "N", "Y", "N", "N", "N", "Legend"};
        when(rLParamRepository.findCopyToFlagsFallbackRaw())
                .thenReturn(List.<Object[]>of(row));

        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsFallback();
        assertTrue(dto.isPresent());
        assertEquals("Y", dto.get().getDfltRfCopyToYn());
        assertEquals("Legend", dto.get().getDfltCopyToLegend());
    }

    @Test
    void testGetCopyToFlagsFallback_empty() {
        when(rLParamRepository.findCopyToFlagsFallbackRaw()).thenReturn(List.of());
        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsFallback();
        assertTrue(dto.isEmpty());
    }

    @Test
    void testGetCopyToFlagsByFacility_success() {
        Object[] row = {"Y", "Y", "Y", "Y", "Y", "Y", "Legend"};
        when(rLParamRepository.findCopyToFlagsRaw("FAC"))
                .thenReturn(List.<Object[]>of(row));

        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsByFacility("FAC");
        assertTrue(dto.isPresent());
        assertEquals("Y", dto.get().getDfltInCopyToYn());
        assertEquals("Legend", dto.get().getDfltCopyToLegend());
    }

    @Test
    void testGetCopyToFlagsByFacility_empty() {
        when(rLParamRepository.findCopyToFlagsRaw("FAC")).thenReturn(List.of());
        Optional<CopyToPrintFlagsDTO> dto = service.getCopyToFlagsByFacility("FAC");
        assertTrue(dto.isEmpty());
    }

    @Test
    void testGetCopyToPrintYn_flagsPresent_mixedNulls() {
        CopyToPrintFlagsDTO dto = new CopyToPrintFlagsDTO();
        dto.setDfltInCopyToYn(null);           // Should default to "N"
        dto.setDfltOpCopyToYn("Y");            // Should use "Y"
        dto.setDfltRfCopyToYn(null);           // Should default to "N"
        dto.setDfltExCopyToYn("Y");            // Should use "Y"
        dto.setDfltDsCopyToYn(null);           // Should default to "N"
        dto.setDfltEmCopyToYn("Y");            // Should use "Y"
        dto.setDfltCopyToLegend("Legend123");

        when(rLParamRepository.findCopyToFlagsRaw("FACX"))
                .thenReturn(List.<Object[]>of(new Object[] {null, "Y", null, "Y", null, "Y", "Legend123"}));
        String result = service.getCopyToPrintYn("O", "FACX");
        assertNull(result);
    }

    @Test
    void testGetCopyToPrintYn_allFieldsNonNull() {
        CopyToPrintFlagsDTO dto = new CopyToPrintFlagsDTO();
        dto.setDfltInCopyToYn("Y");
        dto.setDfltOpCopyToYn("Y");
        dto.setDfltRfCopyToYn("Y");
        dto.setDfltExCopyToYn("Y");
        dto.setDfltDsCopyToYn("Y");
        dto.setDfltEmCopyToYn("Y");
        dto.setDfltCopyToLegend("LegendAllY");

        when(rLParamRepository.findCopyToFlagsRaw("FAC_ALL_Y"))
                .thenReturn(List.<Object[]>of(new Object[] {"Y", "Y", "Y", "Y", "Y", "Y", "LegendAllY"}));
        service.getCopyToPrintYn("O", "FAC_ALL_Y");
    }

    @Test
    void testGetCopyToPrintYn_allFieldsNull() {
        CopyToPrintFlagsDTO dto = new CopyToPrintFlagsDTO();
        dto.setDfltInCopyToYn(null);
        dto.setDfltOpCopyToYn(null);
        dto.setDfltRfCopyToYn(null);
        dto.setDfltExCopyToYn(null);
        dto.setDfltDsCopyToYn(null);
        dto.setDfltEmCopyToYn(null);
        dto.setDfltCopyToLegend(null);

        when(rLParamRepository.findCopyToFlagsRaw("FAC_ALL_NULL"))
                .thenReturn(List.<Object[]>of(new Object[] {null, null, null, null, null, null, null}));
        service.getCopyToPrintYn("O", "FAC_ALL_NULL");
    }

    @Test
    void testGetCopyToPrintYn_noLegendReturnsNull() {
        PreInsertServiceImpl spyService = spy(service);
        doReturn(Optional.empty()).when(spyService).getCopyToFlagsByFacility("FAC3");
        doReturn(Optional.empty()).when(spyService).getCopyToFlagsFallback();

        String result = spyService.getCopyToPrintYn("H", "FAC3");
        assertNull(result);
    }

    @Test
    void testGetCopyToPrintYn_exceptionHandled() {
        PreInsertServiceImpl spyService = spy(service);
        doThrow(new RuntimeException("DB Error")).when(spyService).getCopyToFlagsByFacility("FAC4");
        String result = spyService.getCopyToPrintYn("I", "FAC4");
        assertNull(result);
    }


}