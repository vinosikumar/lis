package com.result.controller;

import com.result.constant.Variables;
import com.result.dto.ValidateAndReflexDTO;
import com.result.dto.ValidateTestRgDTO;
import com.result.dto.ValidationRequestDTO;
import com.result.dto.ViewReflexReviewHdrDTO;
import com.result.service.ValidationAndReflexTests;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidationAndReflexTestsControllerTest {

    @Mock
    private ValidationAndReflexTests validationAndReflexTests;

    @InjectMocks
    private ValidationAndReflexTestsController controller;

    @Test
    void testComputeAndValidate_FirstLevelReview() throws IOException, ParseException, InterruptedException {
        ValidationRequestDTO request = new ValidationRequestDTO();
        ValidateAndReflexDTO responseDTO = new ValidateAndReflexDTO();

        when(validationAndReflexTests.flrWhenButtonPressed(request)).thenReturn(responseDTO);

        ResponseEntity<ValidateAndReflexDTO> response = controller.computeAndValidate(request, Variables.FIRST_LEVEL_REVIEW);

        assertEquals(responseDTO, response.getBody());
        verify(validationAndReflexTests).flrWhenButtonPressed(request);
    }

    @Test
    void testComputeAndValidate_OtherFunction() throws IOException, ParseException, InterruptedException {
        ValidationRequestDTO request = new ValidationRequestDTO();
        ValidateAndReflexDTO responseDTO = new ValidateAndReflexDTO();
        String callingFunction = "OTHER_FUNC";

        when(validationAndReflexTests.whenButtonPressed(request, callingFunction)).thenReturn(responseDTO);

        ResponseEntity<ValidateAndReflexDTO> response = controller.computeAndValidate(request, callingFunction);

        assertEquals(responseDTO, response.getBody());
        verify(validationAndReflexTests).whenButtonPressed(request, callingFunction);
    }

    @Test
    void testComputeAndValidateOk() throws IOException {
        String userId = "user123";
        String languageId = "en";
        Map<String, Object> expected = new HashMap<>();
        expected.put("key", "value");

        when(validationAndReflexTests.viewReflexReviewDetailsAlert(userId, languageId)).thenReturn(expected);

        ResponseEntity<Map<String, Object>> response = controller.computeAndValidateOk(userId, languageId);

        assertEquals(expected, response.getBody());
        verify(validationAndReflexTests).viewReflexReviewDetailsAlert(userId, languageId);
    }

    @Test
    void testComputeAndValidateYesButton() throws IOException, InterruptedException, ParseException {
        ValidationRequestDTO request = new ValidationRequestDTO();
        Map<String, Object> expected = new HashMap<>();
        expected.put("status", "yesClicked");

        when(validationAndReflexTests.whenAlertBoxClickedYes(request)).thenReturn(expected);

        ResponseEntity<Map<String, Object>> response = controller.computeAndValidateYesButton(request);

        assertEquals(expected, response.getBody());
        verify(validationAndReflexTests).whenAlertBoxClickedYes(request);
    }

    @Test
    void testUpdateReflexReview() {
        ViewReflexReviewHdrDTO dto = new ViewReflexReviewHdrDTO();

        controller.updateReflexReview(dto);

        verify(validationAndReflexTests).updatePathReviewStatusOnListChange(dto);
    }

    @Test
    void testInsertValidateTestsRg() {
        ValidateTestRgDTO dto = new ValidateTestRgDTO();

        controller.insertValidateTestsRg(dto);

        verify(validationAndReflexTests).insertValidateTestsRg(dto);
    }

    @Test
    void testComputeAndValidate_FirstLevelReview_NullResponse() throws IOException, ParseException, InterruptedException {
        ValidationRequestDTO request = new ValidationRequestDTO();

        when(validationAndReflexTests.flrWhenButtonPressed(request)).thenReturn(null);

        ResponseEntity<ValidateAndReflexDTO> response = controller.computeAndValidate(request, Variables.FIRST_LEVEL_REVIEW);

        assertNull(response.getBody());
        verify(validationAndReflexTests).flrWhenButtonPressed(request);
    }

    @Test
    void testComputeAndValidate_OtherFunction_NullResponse() throws IOException, ParseException, InterruptedException {
        ValidationRequestDTO request = new ValidationRequestDTO();
        String callingFunction = "SOME_FUNC";

        when(validationAndReflexTests.whenButtonPressed(request, callingFunction)).thenReturn(null);

        ResponseEntity<ValidateAndReflexDTO> response = controller.computeAndValidate(request, callingFunction);

        assertNull(response.getBody());
        verify(validationAndReflexTests).whenButtonPressed(request, callingFunction);
    }

    @Test
    void testComputeAndValidateOk_EmptyResult() throws IOException {
        String userId = "user123";
        String languageId = "en";

        when(validationAndReflexTests.viewReflexReviewDetailsAlert(userId, languageId)).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = controller.computeAndValidateOk(userId, languageId);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(validationAndReflexTests).viewReflexReviewDetailsAlert(userId, languageId);
    }

    @Test
    void testComputeAndValidateYesButton_EmptyMap() throws IOException, InterruptedException, ParseException {
        ValidationRequestDTO request = new ValidationRequestDTO();

        when(validationAndReflexTests.whenAlertBoxClickedYes(request)).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = controller.computeAndValidateYesButton(request);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(validationAndReflexTests).whenAlertBoxClickedYes(request);
    }

    @Test
    void testUpdateReflexReview_NoException() {
        ViewReflexReviewHdrDTO dto = new ViewReflexReviewHdrDTO();

        assertDoesNotThrow(() -> controller.updateReflexReview(dto));
        verify(validationAndReflexTests).updatePathReviewStatusOnListChange(dto);
    }

    @Test
    void testInsertValidateTestsRg_NoException() {
        ValidateTestRgDTO dto = new ValidateTestRgDTO();

        assertDoesNotThrow(() -> controller.insertValidateTestsRg(dto));
        verify(validationAndReflexTests).insertValidateTestsRg(dto);
    }

    @Test
    void computeAndValidate_whenCallingFunctionIsSecondLevelReview_shouldCallSlrMethod() throws Exception {
        // GIVEN
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        ValidateAndReflexDTO expectedResponse = new ValidateAndReflexDTO();
        when(validationAndReflexTests.slrWhenButtonPressed(requestDTO)).thenReturn(expectedResponse);

        // WHEN
        ResponseEntity<ValidateAndReflexDTO> response = controller.computeAndValidate(requestDTO, Variables.SECOND_LEVEL_REVIEW);

        // THEN
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());
        verify(validationAndReflexTests).slrWhenButtonPressed(requestDTO);
    }

}
