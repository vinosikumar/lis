package com.result.service.impl;

import com.result.constant.Variables;
import com.result.dto.ResultTextResponseDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.RlResultNotifyCodeLangVw;
import com.result.model.SmApplUserLangVw;
import com.result.repository.*;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultEntryErrorServiceImplTest {

    @Mock
    private SmMessageViewRepository smMessageViewRepository;
    @Mock
    private SyUserLangVwRepository syUserLangVwRepository;
    @Mock
    private SmApplUserLangVwRepository smApplUserLangVwRepository;
    @Mock
    private RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;
    @Mock
    private RLResultTextForTestRepository rlResultTextForTestRepository;

    @InjectMocks
    private ResultEntryErrorServiceImpl service;

    private final String FACILITY = "F001";
    private final String USER = "U001";
    private final String LANG = "EN";

    @Test
    void GIVEN_nullNotifyBy_WHEN_handleNotifyByError_THEN_throwRL7738() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7738, LANG)).thenReturn("Missing");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyByError(null, "TO", FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7738));
    }

    @Test
    void GIVEN_notifyByFailsCheck_WHEN_handleNotifyByError_THEN_throwRL7736() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7736, LANG)).thenReturn("Invalid");
        when(syUserLangVwRepository.countValidNotifyUsers(USER, FACILITY, LANG)).thenReturn(0);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyByError(USER, "TO", FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7736));
    }

    @Test
    void GIVEN_notifyByEqualsTo_WHEN_handleNotifyByError_THEN_throwRL7732() {
        when(syUserLangVwRepository.countValidNotifyUsers(USER, FACILITY, LANG)).thenReturn(1);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7732, LANG)).thenReturn("Self");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyByError(USER, USER, FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7732));
    }

    @Test
    void GIVEN_validData_WHEN_handleNotifyByError_THEN_success() {
        when(syUserLangVwRepository.countValidNotifyUsers(USER, FACILITY, LANG)).thenReturn(1);
        String res = service.handleNotifyByError(USER, "TO", FACILITY, LANG);
        assertEquals(Variables.SUCCESS, res);
    }

    @Test
    void GIVEN_nullNotifyTo_WHEN_handleNotifyToError_THEN_throwRL7739() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7739, LANG)).thenReturn("Missing");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyToError("BY", null, FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7739));
    }

    @Test
    void GIVEN_notifyToNotFound_WHEN_handleNotifyToError_THEN_throwRL7737() {
        when(smApplUserLangVwRepository.findByApplUserIdAndLanguageId("TO", LANG)).thenReturn(Optional.empty());
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7737, LANG)).thenReturn("Invalid");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyToError("BY", "TO", FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7737));
    }

    @Test
    void GIVEN_notifyToDeactivated_WHEN_handleNotifyToError_THEN_throwRL1022() {
        SmApplUserLangVw user = new SmApplUserLangVw();
        user.setEffStatus(Variables.D);
        when(smApplUserLangVwRepository.findByApplUserIdAndLanguageId("TO", LANG)).thenReturn(Optional.of(user));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1022, LANG)).thenReturn("Deactivated");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyToError("BY", "TO", FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1022));
    }

    @Test
    void GIVEN_notifyToEqualsNotifyBy_WHEN_handleNotifyToError_THEN_throwRL7732() {
        SmApplUserLangVw user = new SmApplUserLangVw();
        user.setEffStatus(Variables.E);
        when(smApplUserLangVwRepository.findByApplUserIdAndLanguageId(USER, LANG)).thenReturn(Optional.of(user));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7732, LANG)).thenReturn("Self");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyToError(USER, USER, FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7732));
    }

    @Test
    void GIVEN_validNotifyTo_WHEN_handleNotifyToError_THEN_success() {
        SmApplUserLangVw user = new SmApplUserLangVw();
        user.setEffStatus(Variables.E);
        when(smApplUserLangVwRepository.findByApplUserIdAndLanguageId("TO", LANG)).thenReturn(Optional.of(user));
        String res = service.handleNotifyToError("BY", "TO", FACILITY, LANG);
        assertEquals(Variables.SUCCESS, res);
    }

    @Test
    void GIVEN_statusN_WHEN_handleNotifyCodeError_THEN_throwRL7733() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7733, LANG)).thenReturn("Invalid");
        when(rlResultNotifyCodeLangVwRepository.findBySectionCodeAndResultNotifyCodeAndLanguageId(any(), any(), any()))
                .thenReturn(Optional.of(new RlResultNotifyCodeLangVw(){{ setStatus("N"); }}));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyCodeError("CODE", "SEC", LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7733));
    }

    @Test
    void GIVEN_statusS_WHEN_handleNotifyCodeError_THEN_throwRL7734() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7734, LANG)).thenReturn("Suppressed");
        when(rlResultNotifyCodeLangVwRepository.findBySectionCodeAndResultNotifyCodeAndLanguageId(any(), any(), any()))
                .thenReturn(Optional.of(new RlResultNotifyCodeLangVw(){{ setStatus("S"); }}));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleNotifyCodeError("CODE", "SEC", LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7734));
    }

    @Test
    void GIVEN_statusN_WHEN_handleResultTextError_THEN_throwRL1087() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1087, LANG)).thenReturn("Invalid Text");
        when(rlResultTextForTestRepository.countResultTextByTestCode("TEST")).thenReturn(1L);
        when(rlResultTextForTestRepository.findResultTextWithValidation("TEST", "TXT", LANG))
                .thenReturn(List.of());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleResultTextError("TXT", "TEST", LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1087));
    }


    @Test
    void GIVEN_statusS_WHEN_handleResultTextError_THEN_throwRL1088() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1088, LANG)).thenReturn("Suppressed");
        when(rlResultTextForTestRepository.countResultTextByTestCode("TEST")).thenReturn(1L);

        Object[] row = new Object[]{null, null, null, "S"};
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(row);

        when(rlResultTextForTestRepository.findResultTextWithValidation("TEST", "TXT", LANG))
                .thenReturn(resultList);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.handleResultTextError("TXT", "TEST", LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1088));
    }


    @Test
    void GIVEN_statusValid_WHEN_handleResultTextError_THEN_success() {
        when(rlResultTextForTestRepository.countResultTextByTestCode("TEST")).thenReturn(1L);
        Object[] row = new Object[]{null, null, null, "Y"};
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(row);

        when(rlResultTextForTestRepository.findResultTextWithValidation("TEST", "TXT", LANG))
                .thenReturn(resultList);
        String res = service.handleResultTextError("TXT", "TEST", LANG);
        assertEquals(Variables.SUCCESS, res);
    }

    @Test
    void GIVEN_duplicatesExist_WHEN_checkDuplicateResultTextCodes_THEN_throwRL5123() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL5123, LANG)).thenReturn("Duplicate");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.checkDuplicateResultTextCodes(List.of("A", "B", "A"), LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL5123));
    }

    @Test
    void GIVEN_noDuplicates_WHEN_checkDuplicateResultTextCodes_THEN_success() {
        String res = service.checkDuplicateResultTextCodes(List.of("A", "B", "C"), LANG);
        assertEquals(Variables.SUCCESS, res);
    }

    @Test
    void GIVEN_emptyMarkerDesc_WHEN_getLongDescByUserMarker_THEN_throwRL7573() {
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(any(), any(), any()))
                .thenReturn(null);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7573, LANG)).thenReturn("Not found");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.getLongDescByUserMarker("MARK", FACILITY, LANG));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7573));
    }

    @Test
    void GIVEN_validMarkerDesc_WHEN_getLongDescByUserMarker_THEN_returnDescription() {
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(any(), any(), any()))
                .thenReturn("desc");
        assertEquals("desc", service.getLongDescByUserMarker("MARK", FACILITY, LANG));
    }

    @Test
    void GIVEN_validInputs_WHEN_getResultTextReflection_THEN_returnsPopulatedDTO() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class
                .getDeclaredMethod("getResultText", String.class, String.class, String.class);
        method.setAccessible(true);

        when(rlResultTextForTestRepository.countResultTextByTestCode("TEST")).thenReturn(1L);
        Object[] row = new Object[]{"RT", "Short", "C", "Y", "D"};
        when(rlResultTextForTestRepository.findResultTextWithValidation("TEST", "TXT", LANG))
                .thenReturn(Collections.singletonList(row));

        ResultTextResponseDTO result = (ResultTextResponseDTO) method.invoke(service, "TXT", "TEST", LANG);

        assertEquals("RT", result.getResultText());
        assertEquals("Short", result.getShortDesc());
        assertEquals("C", result.getCancerRegisterYn());
        assertEquals("Y", result.getStatus());
        assertEquals("D", result.getDiagnosisYn());
    }


    @Test
    void GIVEN_countPositive_butNoRow_WHEN_getResultTextWithValidation_THEN_returnsEmptyStatus() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getResultText", String.class, String.class, String.class);
        method.setAccessible(true);

        when(rlResultTextForTestRepository.countResultTextByTestCode("T2")).thenReturn(2L);
        when(rlResultTextForTestRepository.findResultTextWithValidation("T2", "RT2", LANG))
                .thenReturn(Collections.emptyList());

        ResultTextResponseDTO resp = (ResultTextResponseDTO) method.invoke(service, "RT2", "T2", LANG);
        assertEquals(Variables.N, resp.getStatus());
    }

    @Test
    void GIVEN_shortRow_WHEN_getResultText_then_handlesMissingColumns() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getResultText", String.class, String.class, String.class);
        method.setAccessible(true);

        when(rlResultTextForTestRepository.countResultTextByTestCode("T3")).thenReturn(1L);

        Object[] row = new Object[]{"R", null};
        List<Object[]> rows = new ArrayList<>();
        rows.add(row);

        when(rlResultTextForTestRepository.findResultTextWithValidation("T3", "RT3", LANG)).thenReturn(rows);

        ResultTextResponseDTO resp = (ResultTextResponseDTO) method.invoke(service, "rt3", "T3", LANG);

        assertEquals("R", resp.getResultText());
        assertEquals("", resp.getShortDesc());
        assertEquals("", resp.getCancerRegisterYn());
        assertEquals("", resp.getStatus());
        assertEquals("", resp.getDiagnosisYn());

    }

    @Test
    void GIVEN_fullRow_WHEN_getResultText_then_parsesAllFields() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getResultText", String.class, String.class, String.class);
        method.setAccessible(true);

        when(rlResultTextForTestRepository.countResultTextByTestCode("T4")).thenReturn(1L);
        List<Object[]> rows = Collections.singletonList(new Object[]{ "R4", "Short", "C", "Y", "D" });
        when(rlResultTextForTestRepository.findResultTextWithValidation("T4", "RT4", LANG)).thenReturn(rows);

        ResultTextResponseDTO resp = (ResultTextResponseDTO) method.invoke(service, "rt4", "T4", LANG);

        assertEquals("R4", resp.getResultText());
        assertEquals("Short", resp.getShortDesc());
        assertEquals("C", resp.getCancerRegisterYn());
        assertEquals("Y", resp.getStatus());
        assertEquals("D", resp.getDiagnosisYn());
    }


    @Test
    void GIVEN_repoThrows_WHEN_getResultText_then_statusN() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getResultText", String.class, String.class, String.class);
        method.setAccessible(true);

        when(rlResultTextForTestRepository.countResultTextByTestCode("T5")).thenReturn(1L);
        when(rlResultTextForTestRepository.findResultTextWithValidation("T5", "RT5", LANG))
                .thenThrow(new EmptyResultDataAccessException(1));

        ResultTextResponseDTO resp = (ResultTextResponseDTO) method.invoke(service, "rt5", "T5", LANG);
        assertEquals(Variables.N, resp.getStatus());
    }


    @Test
    void GIVEN_nullOrWhitespaceCode_WHEN_called_doesNotUppercase() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getResultText", String.class, String.class, String.class);
        method.setAccessible(true);

        when(rlResultTextForTestRepository.countResultTextByTestCode("T6")).thenReturn(0L);
        when(rlResultTextForTestRepository.findResultTextWithoutValidation("T6", " ", LANG))
                .thenReturn(Collections.emptyList());

        ResultTextResponseDTO resp = (ResultTextResponseDTO) method.invoke(service, " ", "T6", LANG);

        assertEquals(Variables.N, resp.getStatus());
    }

    @Test
    void GIVEN_notifyTextExists_WHEN_getNotifyText_THEN_returnsMappedValues() {
        RlResultNotifyCodeLangVw entity = new RlResultNotifyCodeLangVw();
        entity.setNotifyText("Notify Text");
        entity.setShortDesc("Short Desc");
        entity.setStatus("Y");

        when(rlResultNotifyCodeLangVwRepository.findBySectionCodeAndResultNotifyCodeAndLanguageId("SC", "NT1", "EN"))
                .thenReturn(Optional.of(entity));

        Map<String, Object> result = service.getNotifyText("NT1", "SC", "EN");

        assertEquals("Notify Text", result.get("notifyText"));
        assertEquals("Short Desc", result.get("shortDesc"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    void GIVEN_notifyTextNotExists_WHEN_getNotifyText_THEN_returnsStatusN() {
        when(rlResultNotifyCodeLangVwRepository.findBySectionCodeAndResultNotifyCodeAndLanguageId("SC", "NT2", "EN"))
                .thenReturn(Optional.empty());

        Map<String, Object> result = service.getNotifyText("NT2", "SC", "EN");

        assertEquals("N", result.get("status"));
        assertFalse(result.containsKey("notifyText"));
        assertFalse(result.containsKey("shortDesc"));
    }

    @Test
    void GIVEN_blankUserMarkerCode_WHEN_getLongDescByUserMarker_THEN_returnsNull() {
        String result = service.getLongDescByUserMarker("   ", FACILITY, LANG);
        assertNull(result);
    }

    @Test
    void GIVEN_nullUserMarkerCode_WHEN_getLongDescByUserMarker_THEN_returnsNull() {
        String result = service.getLongDescByUserMarker(null, FACILITY, LANG);
        assertNull(result);
    }

    @Test
    void GIVEN_validNotifyTextCode_WHEN_handleNotifyCodeError_THEN_returnsSuccess() {
        RlResultNotifyCodeLangVw notifyRecord = new RlResultNotifyCodeLangVw();
        notifyRecord.setNotifyText("Note");
        notifyRecord.setShortDesc("Short");
        notifyRecord.setStatus("Y");

        when(rlResultNotifyCodeLangVwRepository.findBySectionCodeAndResultNotifyCodeAndLanguageId("SC01", "NTC", LANG))
                .thenReturn(Optional.of(notifyRecord));

        String result = service.handleNotifyCodeError("NTC", "SC01", LANG);

        assertEquals(Variables.SUCCESS, result);
    }

    @Test
    void GIVEN_nullList_WHEN_checkDuplicateTextCode_THEN_returnsN() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("checkDuplicateTextCode", List.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, (Object) null);

        assertEquals(Variables.N, result);
    }

    @Test
    void GIVEN_emptyList_WHEN_checkDuplicateTextCode_THEN_returnsN() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("checkDuplicateTextCode", List.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, List.of());

        assertEquals(Variables.N, result);
    }

    @Test
    void GIVEN_validCode_WHEN_getErrorMessageByErrorCode_THEN_returnMessage() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getErrorMessageByErrorCode", String.class, String.class);
        method.setAccessible(true);

        when(smMessageViewRepository.getErrorMessage("ERR123", LANG)).thenReturn("Some message");

        String result = (String) method.invoke(service, "ERR123", LANG);

        assertEquals("Some message", result);
    }

    @Test
    void GIVEN_repoThrows_WHEN_getErrorMessageByErrorCode_THEN_returnDefaultMessage() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getErrorMessageByErrorCode", String.class, String.class);
        method.setAccessible(true);

        when(smMessageViewRepository.getErrorMessage("ERR999", LANG)).thenThrow(new RuntimeException("DB failure"));

        String result = (String) method.invoke(service, "ERR999", LANG);

        assertEquals("An unexpected error occurred while processing the request.", result);
    }

    @Test
    void GIVEN_repoCountThrows_WHEN_getResultText_THEN_handlesGracefully() throws Exception {
        Method method = ResultEntryErrorServiceImpl.class.getDeclaredMethod("getResultText", String.class, String.class, String.class);
        method.setAccessible(true);

        when(rlResultTextForTestRepository.countResultTextByTestCode("T7"))
                .thenThrow(new RuntimeException("DB failure"));

        when(rlResultTextForTestRepository.findResultTextWithoutValidation("T7", "RT7", LANG))
                .thenReturn(Collections.emptyList());

        ResultTextResponseDTO result = (ResultTextResponseDTO) method.invoke(service, "rt7", "T7", LANG);

        assertEquals(Variables.N, result.getStatus());
    }

}
