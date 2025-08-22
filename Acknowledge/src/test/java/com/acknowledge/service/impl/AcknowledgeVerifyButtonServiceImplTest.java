package com.acknowledge.service.impl;

import com.acknowledge.model.SyProcMsg;
import com.acknowledge.repository.InstrumentLabelPrintRepository;
import com.acknowledge.repository.SyProcMsgRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AcknowledgeVerifyButtonServiceImplTest {

    @Mock
    private SyProcMsgRepository syProcMsgRepository;

    @Mock
    private InstrumentLabelPrintRepository instrumentLabelPrintRepository;

    @InjectMocks
    private AcknowledgeVerifyButtonServiceImpl service;

    @Captor
    private ArgumentCaptor<SyProcMsg> syProcMsgCaptor;

    @Test
    void testLogErrorWithValidInputs() {
        service.logError("FA", "PGM123", "SUB123", "1001", "App Message", "Error Message", "AppKey");

        verify(syProcMsgRepository).save(syProcMsgCaptor.capture());
        SyProcMsg saved = syProcMsgCaptor.getValue();

        assertEquals("FA", saved.getOperatingFacilityId());
        assertEquals("PGM123", saved.getProcId());
        assertEquals("SUB123", saved.getFailedProcId());
        assertEquals("1001", saved.getMsgNum());
        assertEquals("App Message", saved.getAppMsg());
        assertEquals("Error Message", saved.getErrMsg());
        assertEquals("AppKey", saved.getAppKey());
        assertNotNull(saved.getMsgDateTime());
    }

   /* @Test
    void testGetMachineNameThrowsException() throws Exception {
        // Mock InetAddress to throw UnknownHostException
        InetAddress original = InetAddress.getLocalHost(); // just to avoid unused warning
        try (var mockedStatic = org.mockito.Mockito.mockStatic(InetAddress.class)) {
            mockedStatic.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("Host not found"));

            String host = service.getMachineName();
            assertEquals("", host); // should return empty string on exception
        }
    }*/

    @Test
    void testSubStrOrDefaultTruncatesLongInput() throws Exception {
        String input = "abcdefghijklmnopqrstuvwxyz";
        String result = invokeSubStr(input, "DEFAULT", 10);
        assertEquals("abcdefghij", result); // only 10 chars
    }

    @Test
    void testSubStrOrDefaultReturnsDefaultIfBlank() throws Exception {
        String result = invokeSubStr("   ", "DEFAULT", 20);
        assertEquals("DEFAULT", result); // fallback to default
    }

    private String invokeSubStr(String value, String def, int max) throws Exception {
        var method = AcknowledgeVerifyButtonServiceImpl.class.getDeclaredMethod("subStrOrDefault", String.class, String.class, int.class);
        method.setAccessible(true);
        return (String) method.invoke(service, value, def, max);
    }

    @Test
    void testLogErrorWithNullsDefaultsApplied() {
        service.logError(null, null, null, null, null, null, null);

        verify(syProcMsgRepository).save(syProcMsgCaptor.capture());
        SyProcMsg saved = syProcMsgCaptor.getValue();

        assertEquals("RL", saved.getOperatingFacilityId());
        assertEquals("PGMID", saved.getProcId());
        assertEquals(" ", saved.getFailedProcId());
        assertEquals(" ", saved.getMsgNum());
        assertEquals(" ", saved.getAppMsg());
        assertEquals(" ", saved.getErrMsg());
        assertEquals(" ", saved.getAppKey());
    }

    @Test
    void testRunCValidInputs() {
        when(instrumentLabelPrintRepository.findPrinterTypeWithDefault()).thenReturn("3");
        when(instrumentLabelPrintRepository.countByFunctionalityId("HISTOLABEL_PRT")).thenReturn(5);

        service.runC("Histology", "PRINT", 2);

        verify(instrumentLabelPrintRepository).findPrinterTypeWithDefault();
        verify(instrumentLabelPrintRepository).countByFunctionalityId("HISTOLABEL_PRT");
    }

    @Test
    void testRunCThrowsExceptionForEmptyProgName() {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> service.runC("   ", "PRINT", 1));
        assertEquals("Required field progName cannot be null or empty", ex.getMessage());
    }

    @Test
    void testRunCThrowsExceptionForNegativeLabels() {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> service.runC("Program", "PRINT", -1));
        assertEquals("Number of reprint labels cannot be negative", ex.getMessage());
    }

   /* @Test
    void testGetMachineNameReturnsHost() {
        String host = service.getMachineName();
        assertNotNull(host);
        assertFalse(host.isBlank());
    }*/

    @Test
    void testValidateRequiredFieldThrowsForEmptyValue() throws Exception {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> service.runC("   ", "PRINT", 1)); // Already similar test present
        assertEquals("Required field progName cannot be null or empty", ex.getMessage());
    }

    @Test
    void testValidateRequiredFieldThrowsForNullType() throws Exception {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> service.runC("ValidProgram", null, 1));
        assertEquals("Required field type cannot be null or empty", ex.getMessage());
    }


}
