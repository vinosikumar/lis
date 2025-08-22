package com.registration.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;

import com.registration.constant.DateTimeFormat;
import com.registration.exception.GlobalExceptionHandler;
import com.registration.service.RegistrationService;

import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.result.StatusResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ContextConfiguration(classes = {DateValidationController.class, GlobalExceptionHandler.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class DateValidationControllerDiffblueTest {
    @Autowired
    private DateValidationController dateValidationController;

    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @MockBean
    private RegistrationService registrationService;

    /**
     * Test {@link DateValidationController#validateAndCompareDates(String, String, String)}.
     * <ul>
     *   <li>Then status four hundred.</li>
     * </ul>
     * <p>
     * Method under test: {@link DateValidationController#validateAndCompareDates(String, String, String)}
     */
    @Test
    @DisplayName("Test validateAndCompareDates(String, String, String); then status four hundred")
    @Tag("MaintainedByDiffblue")
    void testValidateAndCompareDates_thenStatusFourHundred() throws Exception {
        // Arrange
        doThrow(new DateTimeParseException("Dates validated successfully.", DateTimeFormat.dateTimeFormatWithSeconds, 1))
                .when(registrationService)
                .validateAndCompareDates(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/dates/validate/specRegdDateTime")
                .param("languageId", "foo")
                .param("specRecdDateTime", "foo")
                .param("specRegdDateTime", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(dateValidationController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().is(400))
                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
                .andExpect(MockMvcResultMatchers.content().string("Dates validated successfully."));
    }

    /**
     * Test {@link DateValidationController#validateAndCompareDates(String, String, String)}.
     * <ul>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DateValidationController#validateAndCompareDates(String, String, String)}
     */
    @Test
    @DisplayName("Test validateAndCompareDates(String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testValidateAndCompareDates_thenStatusIsOk() throws Exception {
        // Arrange
        doNothing().when(registrationService)
                .validateAndCompareDates(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/dates/validate/specRegdDateTime")
                .param("languageId", "foo")
                .param("specRecdDateTime", "foo")
                .param("specRegdDateTime", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(dateValidationController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
                .andExpect(MockMvcResultMatchers.content().string("Dates validated successfully."));
    }

    /**
     * Test {@link DateValidationController#validateSpecRecDates(String, String, String)}.
     * <ul>
     *   <li>Then status four hundred.</li>
     * </ul>
     * <p>
     * Method under test: {@link DateValidationController#validateSpecRecDates(String, String, String)}
     */
    @Test
    @DisplayName("Test validateSpecRecDates(String, String, String); then status four hundred")
    @Tag("MaintainedByDiffblue")
    void testValidateSpecRecDates_thenStatusFourHundred() throws Exception {
        // Arrange
        doThrow(new DateTimeParseException("Dates validated successfully.", DateTimeFormat.dateTimeFormatWithSeconds, 1))
                .when(registrationService)
                .validatespecRecDates(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/dates/validate/specRecdDateTime")
                .param("languageId", "foo")
                .param("specColltdDateTime", "foo")
                .param("specRecdDateTime", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(dateValidationController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().is(400))
                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
                .andExpect(MockMvcResultMatchers.content().string("Dates validated successfully."));
    }

    /**
     * Test {@link DateValidationController#validateSpecRecDates(String, String, String)}.
     * <ul>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DateValidationController#validateSpecRecDates(String, String, String)}
     */
    @Test
    @DisplayName("Test validateSpecRecDates(String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testValidateSpecRecDates_thenStatusIsOk() throws Exception {
        // Arrange
        doNothing().when(registrationService)
                .validatespecRecDates(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/dates/validate/specRecdDateTime")
                .param("languageId", "foo")
                .param("specColltdDateTime", "foo")
                .param("specRecdDateTime", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(dateValidationController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
                .andExpect(MockMvcResultMatchers.content().string("Dates validated successfully."));
    }
}