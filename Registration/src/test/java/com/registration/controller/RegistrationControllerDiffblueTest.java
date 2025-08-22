//package com.registration.controller;
//
//import static org.mockito.Mockito.doNothing;
//import static org.mockito.Mockito.doThrow;
//import static org.mockito.Mockito.when;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.registration.dto.PrintLabelRequestDTO;
//import com.registration.dto.SubmitRegistrationRequestDTO;
//import com.registration.dto.TestCodesDTO;
//import com.registration.exception.GlobalExceptionHandler;
//import com.registration.exception.InvalidInputException;
//import com.registration.service.InsertReflexTestService;
//import com.registration.service.PopulateOrderTestService;
//import com.registration.service.PostFormsCommitService;
//import com.registration.service.PreInsertDetailBlock;
//import com.registration.service.RegistrationService;
//import com.registration.service.impl.PreInsertHeaderBlkServiceImpl;
//import com.registration.service.impl.RegistrationServiceImpl;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.HashMap;
//
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Tag;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.MediaType;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.aot.DisabledInAotMode;
//import org.springframework.test.context.junit.jupiter.SpringExtension;
//import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
//import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
//import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
//import org.springframework.test.web.servlet.result.StatusResultMatchers;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//@ContextConfiguration(classes = {RegistrationController.class, GlobalExceptionHandler.class, RegistrationService.class})
//@DisabledInAotMode
//@ExtendWith(SpringExtension.class)
//@ExtendWith(MockitoExtension.class)
//class RegistrationControllerDiffblueTest {
//    @Autowired
//    private GlobalExceptionHandler globalExceptionHandler;
//
//    @MockBean
//    private InsertReflexTestService insertReflexTestService;
//
//    @MockBean
//    private PopulateOrderTestService populateOrderTestService;
//
//    @MockBean
//    private PostFormsCommitService postFormsCommitService;
//
//    @MockBean
//    private PreInsertDetailBlock preInsertDetailBlock;
//
//    @MockBean
//    private PreInsertHeaderBlkServiceImpl preInsertHeaderBlkServiceImpl;
//
//    @Autowired
//    private RegistrationController registrationController;
//
//    @MockBean
//    private RegistrationService registrationService;
//
//    @MockBean
//    private RegistrationServiceImpl registrationServiceImpl;
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    /**
//     * Test {@link RegistrationController#getAllSpecimensForAcknowledgeAndVerify(String, String, String, String, String, int, int, String)}.
//     * <ul>
//     *   <li>When {@code foo}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getAllSpecimensForAcknowledgeAndVerify(String, String, String, String, String, int, int, String)}
//     */
//    @Test
//    @DisplayName("Test getAllSpecimensForAcknowledgeAndVerify(String, String, String, String, String, int, int, String); when 'foo'")
//    @Tag("MaintainedByDiffblue")
//    void testGetAllSpecimensForAcknowledgeAndVerify_whenFoo() throws Exception {
//        // Arrange
//        when(registrationService.getAllSpecimensForAcknowledgeAndVerify(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<Pageable>any()))
//                .thenReturn(new ArrayList<>());
//        when(registrationServiceImpl.getAllSpecimensForAcknowledgeAndVerify(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<Pageable>any()))
//                .thenReturn(new ArrayList<>());
//        MockHttpServletRequestBuilder getResult = MockMvcRequestBuilders
//                .get("/api/registration/acknowledge-and-verify/{facilityId}/{userId}/{sectionCode}/{performSiteCode}/"
//                        + "{languageId}", "42", "42", "Section Code", "Perform Site Code", "en");
//        MockHttpServletRequestBuilder paramResult = getResult.param("page", String.valueOf(1));
//        MockHttpServletRequestBuilder requestBuilder = paramResult.param("size", String.valueOf(1)).param("sort", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("[]"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getAllSpecimensForAcknowledgeAndVerify(String, String, String, String, String, int, int, String)}.
//     * <ul>
//     *   <li>When {@code https://example.org/example} and {@code 42}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getAllSpecimensForAcknowledgeAndVerify(String, String, String, String, String, int, int, String)}
//     */
//    @Test
//    @DisplayName("Test getAllSpecimensForAcknowledgeAndVerify(String, String, String, String, String, int, int, String); when 'https://example.org/example' and '42'")
//    @Tag("MaintainedByDiffblue")
//    void testGetAllSpecimensForAcknowledgeAndVerify_whenHttpsExampleOrgExampleAnd42() throws Exception {
//        // Arrange
//        when(registrationService.getAllSpecimensForAcknowledgeAndVerify(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<Pageable>any()))
//                .thenReturn(new ArrayList<>());
//        when(registrationServiceImpl.getAllSpecimensForAcknowledgeAndVerify(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<Pageable>any()))
//                .thenReturn(new ArrayList<>());
//        MockHttpServletRequestBuilder getResult = MockMvcRequestBuilders
//                .get("/api/registration/acknowledge-and-verify/{facilityId}/{userId}/{sectionCode}/{performSiteCode}/"
//                        + "{languageId}", "42", "42", "Section Code", "Perform Site Code", "en");
//        MockHttpServletRequestBuilder paramResult = getResult.param("page", String.valueOf(1));
//        MockHttpServletRequestBuilder requestBuilder = paramResult.param("size", String.valueOf(1))
//                .param("sort", "https://example.org/example", "42");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("[]"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getSpecimenDescription(String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getSpecimenDescription(String, String)}
//     */
//    @Test
//    @DisplayName("Test getSpecimenDescription(String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testGetSpecimenDescription_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.getSpecimenDescription(Mockito.<String>any(), Mockito.<String>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/getSpecimenDescription/{specimenTypeCode}/{languageId}", "Specimen Type Code", "en");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getSpecimenDescription(String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getSpecimenDescription(String, String)}
//     */
//    @Test
//    @DisplayName("Test getSpecimenDescription(String, String); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testGetSpecimenDescription_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(registrationService.getSpecimenDescription(Mockito.<String>any(), Mockito.<String>any()))
//                .thenReturn("Specimen Description");
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/getSpecimenDescription/{specimenTypeCode}/{languageId}", "Specimen Type Code", "en");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Specimen Description"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getPreviousDateForPatient(String, String, String, String, LocalDateTime)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getPreviousDateForPatient(String, String, String, String, LocalDateTime)}
//     */
//    @Test
//    @DisplayName("Test getPreviousDateForPatient(String, String, String, String, LocalDateTime); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testGetPreviousDateForPatient_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.getPreviousDateForPatient(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<LocalDateTime>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder getResult = MockMvcRequestBuilders.get(
//                "/api/registration/previous-date/{patientId}/{specimenNo}/{facilityId}/{sectionCode}", "42", "Specimen No",
//                "42", "Section Code");
//        MockHttpServletRequestBuilder requestBuilder = getResult.param("specimenRegisteredDate",
//                String.valueOf(LocalDate.of(1970, 1, 1).atStartOfDay()));
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getPreviousDateForPatient(String, String, String, String, LocalDateTime)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getPreviousDateForPatient(String, String, String, String, LocalDateTime)}
//     */
//    @Test
//    @DisplayName("Test getPreviousDateForPatient(String, String, String, String, LocalDateTime); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testGetPreviousDateForPatient_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(registrationService.getPreviousDateForPatient(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<LocalDateTime>any())).thenReturn(new ArrayList<>());
//        MockHttpServletRequestBuilder getResult = MockMvcRequestBuilders.get(
//                "/api/registration/previous-date/{patientId}/{specimenNo}/{facilityId}/{sectionCode}", "42", "Specimen No",
//                "42", "Section Code");
//        MockHttpServletRequestBuilder requestBuilder = getResult.param("specimenRegisteredDate",
//                String.valueOf(LocalDate.of(1970, 1, 1).atStartOfDay()));
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("[]"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getSpecimenDetailsForResultEntry(Long)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getSpecimenDetailsForResultEntry(Long)}
//     */
//    @Test
//    @DisplayName("Test getSpecimenDetailsForResultEntry(Long); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testGetSpecimenDetailsForResultEntry_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.getSpecimenDetailsForResultEntry(Mockito.<Long>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/specimen-details/{specimenNo}", 1L);
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getSpecimenDetailsForResultEntry(Long)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getSpecimenDetailsForResultEntry(Long)}
//     */
//    @Test
//    @DisplayName("Test getSpecimenDetailsForResultEntry(Long); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testGetSpecimenDetailsForResultEntry_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(registrationService.getSpecimenDetailsForResultEntry(Mockito.<Long>any())).thenReturn(new HashMap<>());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/specimen-details/{specimenNo}", 1L);
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("{}"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getRequestDetailStatus(String, String, String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getRequestDetailStatus(String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test getRequestDetailStatus(String, String, String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testGetRequestDetailStatus_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.getRequestDetailStatus(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any())).thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get(
//                "/api/registration/get-color-code/{specimenNo}/{patientId}/{testCode}/{facilityId}", "Specimen No", "42",
//                "Test Code", "42");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getRequestDetailStatus(String, String, String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getRequestDetailStatus(String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test getRequestDetailStatus(String, String, String, String); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testGetRequestDetailStatus_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(registrationService.getRequestDetailStatus(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any())).thenReturn(new HashMap<>());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get(
//                "/api/registration/get-color-code/{specimenNo}/{patientId}/{testCode}/{facilityId}", "Specimen No", "42",
//                "Test Code", "42");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("{}"));
//    }
//
//    /**
//     * Test {@link RegistrationController#populateOrderTests(String, String, String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#populateOrderTests(String, String, String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test populateOrderTests(String, String, String, String, String, String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testPopulateOrderTests_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(
//                populateOrderTestService.populateOrderTests(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/checkTestCodeStatus")
//                .param("applicationVersion", "foo")
//                .param("facilityId", "foo")
//                .param("languageId", "foo")
//                .param("orderId", "foo")
//                .param("orderTypeCode", "foo")
//                .param("sectionCode", "foo")
//                .param("testCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#populateOrderTests(String, String, String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#populateOrderTests(String, String, String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test populateOrderTests(String, String, String, String, String, String, String); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testPopulateOrderTests_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(
//                populateOrderTestService.populateOrderTests(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenReturn(new ArrayList<>());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/checkTestCodeStatus")
//                .param("applicationVersion", "foo")
//                .param("facilityId", "foo")
//                .param("languageId", "foo")
//                .param("orderId", "foo")
//                .param("orderTypeCode", "foo")
//                .param("sectionCode", "foo")
//                .param("testCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("[]"));
//    }
//
//    /**
//     * Test {@link RegistrationController#checkPromtResultAndDateStatus(String, String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#checkPromtResultAndDateStatus(String, String, String)}
//     */
//    @Test
//    @DisplayName("Test checkPromtResultAndDateStatus(String, String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testCheckPromtResultAndDateStatus_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.checkPromtResultAndDateStatus(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any())).thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/checkPromtResultStatus")
//                .param("languageId", "foo")
//                .param("numericResult", "foo")
//                .param("testCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#checkPromtResultAndDateStatus(String, String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#checkPromtResultAndDateStatus(String, String, String)}
//     */
//    @Test
//    @DisplayName("Test checkPromtResultAndDateStatus(String, String, String); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testCheckPromtResultAndDateStatus_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(registrationService.checkPromtResultAndDateStatus(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any())).thenReturn(new HashMap<>());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/checkPromtResultStatus")
//                .param("languageId", "foo")
//                .param("numericResult", "foo")
//                .param("testCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("{}"));
//    }
//
//    /**
//     * Test {@link RegistrationController#updateOrderLineBilledYn(String, String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#updateOrderLineBilledYn(String, String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test updateOrderLineBilledYn(String, String, String, String, String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testUpdateOrderLineBilledYn_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(insertReflexTestService.updateOrderLineBilledYn(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/update-billed-yn")
//                .param("applicationVersion", "foo")
//                .param("billedYn", "foo")
//                .param("orderId", "foo")
//                .param("orderTypeCode", "foo")
//                .param("stat", "foo")
//                .param("testCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#updateOrderLineBilledYn(String, String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#updateOrderLineBilledYn(String, String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test updateOrderLineBilledYn(String, String, String, String, String, String); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testUpdateOrderLineBilledYn_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(insertReflexTestService.updateOrderLineBilledYn(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenReturn("2020-03-01");
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/update-billed-yn")
//                .param("applicationVersion", "foo")
//                .param("billedYn", "foo")
//                .param("orderId", "foo")
//                .param("orderTypeCode", "foo")
//                .param("stat", "foo")
//                .param("testCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("2020-03-01"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getSpecimenTypeDesc(String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getSpecimenTypeDesc(String, String)}
//     */
//    @Test
//    @DisplayName("Test getSpecimenTypeDesc(String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testGetSpecimenTypeDesc_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.getSpecimenTypeDesc(Mockito.<String>any(), Mockito.<String>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/specimen-type-desc")
//                .param("languageId", "foo")
//                .param("specimenTypeCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getSpecimenTypeDesc(String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getSpecimenTypeDesc(String, String)}
//     */
//    @Test
//    @DisplayName("Test getSpecimenTypeDesc(String, String); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testGetSpecimenTypeDesc_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(registrationService.getSpecimenTypeDesc(Mockito.<String>any(), Mockito.<String>any()))
//                .thenReturn(new HashMap<>());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/specimen-type-desc")
//                .param("languageId", "foo")
//                .param("specimenTypeCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("{}"));
//    }
//
//    /**
//     * Test {@link RegistrationController#printLabel(PrintLabelRequestDTO)}.
//     * <p>
//     * Method under test: {@link RegistrationController#printLabel(PrintLabelRequestDTO)}
//     */
//    @Test
//    @DisplayName("Test printLabel(PrintLabelRequestDTO)")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel() throws Exception {
//        // Arrange
//        when(registrationService.runC(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Integer>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenReturn("Run C");
//        when(registrationServiceImpl.runC(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Integer>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenReturn("Run C");
//
//        ArrayList<TestCodesDTO> testCodes = new ArrayList<>();
//        testCodes.add(new TestCodesDTO());
//
//        PrintLabelRequestDTO printLabelRequestDTO = new PrintLabelRequestDTO();
//        printLabelRequestDTO.setCategoryCode("Category Code");
//        printLabelRequestDTO.setFacilityId("42");
//        printLabelRequestDTO.setLanguageId("en");
//        printLabelRequestDTO.setOrderId("42");
//        printLabelRequestDTO.setSectionCode("Section Code");
//        printLabelRequestDTO.setSourceCode("Source Code");
//        printLabelRequestDTO.setSourceType("Source Type");
//        printLabelRequestDTO.setSpecimenNo("Specimen No");
//        printLabelRequestDTO.setTestCodes(testCodes);
//        printLabelRequestDTO.setUserId("42");
//        printLabelRequestDTO.setWsNo("Ws No");
//        String content = (new ObjectMapper()).writeValueAsString(printLabelRequestDTO);
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(content);
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Run C"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getPreviousDate(String, String, String, LocalDateTime)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getPreviousDate(String, String, String, LocalDateTime)}
//     */
//    @Test
//    @DisplayName("Test getPreviousDate(String, String, String, LocalDateTime); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testGetPreviousDate_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.previousDate(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<LocalDateTime>any())).thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder getResult = MockMvcRequestBuilders.get(
//                "/api/registration/past-dates/{patientId}/{specimenNo}/{sectionCode}", "42", "Specimen No", "Section Code");
//        MockHttpServletRequestBuilder requestBuilder = getResult.param("specimenRegisteredDate",
//                String.valueOf(LocalDate.of(1970, 1, 1).atStartOfDay()));
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#getPreviousDate(String, String, String, LocalDateTime)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#getPreviousDate(String, String, String, LocalDateTime)}
//     */
//    @Test
//    @DisplayName("Test getPreviousDate(String, String, String, LocalDateTime); then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testGetPreviousDate_thenStatusIsOk() throws Exception {
//        // Arrange
//        when(registrationService.previousDate(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<LocalDateTime>any())).thenReturn(new ArrayList<>());
//        MockHttpServletRequestBuilder getResult = MockMvcRequestBuilders.get(
//                "/api/registration/past-dates/{patientId}/{specimenNo}/{sectionCode}", "42", "Specimen No", "Section Code");
//        MockHttpServletRequestBuilder requestBuilder = getResult.param("specimenRegisteredDate",
//                String.valueOf(LocalDate.of(1970, 1, 1).atStartOfDay()));
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content().string("[]"));
//    }
//
//    /**
//     * Test {@link RegistrationController#validatePerformSite(String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#validatePerformSite(String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test validatePerformSite(String, String, String, String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testValidatePerformSite_thenStatusFourHundred() throws Exception {
//        // Arrange
//        doThrow(new InvalidInputException("An error occurred", "An error occurred")).when(registrationService)
//                .whenValidateItemPerformSiteCode(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                        Mockito.<String>any(), Mockito.<String>any());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/validate-perform-site")
//                .param("facilityId", "foo")
//                .param("languageId", "foo")
//                .param("sectionCode", "foo")
//                .param("userId", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#validatePerformSite(String, String, String, String, String)}.
//     * <ul>
//     *   <li>When {@link MockHttpServletRequestBuilder#param(String, String[])} {@code performSiteCode} is {@code foo}.</li>
//     *   <li>Then status {@link StatusResultMatchers#isNoContent()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#validatePerformSite(String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test validatePerformSite(String, String, String, String, String); when param(String, String[]) 'performSiteCode' is 'foo'; then status isNoContent()")
//    @Tag("MaintainedByDiffblue")
//    void testValidatePerformSite_whenParamPerformSiteCodeIsFoo_thenStatusIsNoContent() throws Exception {
//        // Arrange
//        doNothing().when(registrationService)
//                .whenValidateItemPerformSiteCode(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                        Mockito.<String>any(), Mockito.<String>any());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/validate-perform-site")
//                .param("facilityId", "foo")
//                .param("languageId", "foo")
//                .param("sectionCode", "foo")
//                .param("userId", "foo")
//                .param("performSiteCode", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isNoContent());
//    }
//
//    /**
//     * Test {@link RegistrationController#validatePerformSite(String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isNoContent()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#validatePerformSite(String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test validatePerformSite(String, String, String, String, String); then status isNoContent()")
//    @Tag("MaintainedByDiffblue")
//    void testValidatePerformSite_thenStatusIsNoContent() throws Exception {
//        // Arrange
//        doNothing().when(registrationService)
//                .whenValidateItemPerformSiteCode(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                        Mockito.<String>any(), Mockito.<String>any());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/registration/validate-perform-site")
//                .param("facilityId", "foo")
//                .param("languageId", "foo")
//                .param("sectionCode", "foo")
//                .param("userId", "foo");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isNoContent());
//    }
//
//    /**
//     * Test {@link RegistrationController#submitRegistration(SubmitRegistrationRequestDTO, String)}.
//     * <ul>
//     *   <li>When {@link MockMvcRequestBuilders#post(String, Object[])} {@code /api/registration/submitRegistration}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#submitRegistration(SubmitRegistrationRequestDTO, String)}
//     */
//    @Test
//    @DisplayName("Test submitRegistration(SubmitRegistrationRequestDTO, String); when post(String, Object[]) '/api/registration/submitRegistration'")
//    void testSubmitRegistration_whenPostApiRegistrationSubmitRegistration() throws Exception {
//        // Arrange
//        SubmitRegistrationRequestDTO submitRegistrationRequestDTO = new SubmitRegistrationRequestDTO();
//        submitRegistrationRequestDTO.setAddedById("42");
//        submitRegistrationRequestDTO.setAddedDate("2020-03-01");
//        submitRegistrationRequestDTO.setAddedFacilityId("42");
//        submitRegistrationRequestDTO.setAmountPaid(1);
//        submitRegistrationRequestDTO.setApplicationVersion("1.0.2");
//        submitRegistrationRequestDTO.setAssignTo("alice.liddell@example.org");
//        submitRegistrationRequestDTO.setBedClassCode("Bed Class Code");
//        submitRegistrationRequestDTO.setBedNum("Bed Num");
//        submitRegistrationRequestDTO.setBill("Bill");
//        submitRegistrationRequestDTO.setCallingForm("Calling Form");
//        submitRegistrationRequestDTO.setCancelCode("Cancel Code");
//        submitRegistrationRequestDTO.setCancelled("Cancelled");
//        submitRegistrationRequestDTO.setCancelledReason("Just cause");
//        submitRegistrationRequestDTO.setCategory("Category");
//        submitRegistrationRequestDTO.setCategoryCode("Category Code");
//        submitRegistrationRequestDTO.setCategoryNo("Category No");
//        submitRegistrationRequestDTO.setCategoryNumber("42");
//        submitRegistrationRequestDTO.setCategoryYear("Category Year");
//        submitRegistrationRequestDTO.setChrgPatOrExtl("Chrg Pat Or Extl");
//        submitRegistrationRequestDTO.setComments(new ArrayList<>());
//        submitRegistrationRequestDTO.setConsultantCode("Consultant Code");
//        submitRegistrationRequestDTO.setCopy("Copy");
//        submitRegistrationRequestDTO.setCurrentTime("Current Time");
//        submitRegistrationRequestDTO.setDocNum(10);
//        submitRegistrationRequestDTO.setDocTypeCode("Doc Type Code");
//        submitRegistrationRequestDTO.setEncounterId(1L);
//        submitRegistrationRequestDTO.setEpisodeNo(1);
//        submitRegistrationRequestDTO.setEpisodeType("Episode Type");
//        submitRegistrationRequestDTO.setExtraCopiesTo("alice.liddell@example.org");
//        submitRegistrationRequestDTO.setInvoiced("Invoiced");
//        submitRegistrationRequestDTO.setLanguageId("en");
//        submitRegistrationRequestDTO.setModifiedById("42");
//        submitRegistrationRequestDTO.setModifiedDate("2020-03-01");
//        submitRegistrationRequestDTO.setModifiedFacilityId("42");
//        submitRegistrationRequestDTO.setNdCategoryUsedYn("Nd Category Used Yn");
//        submitRegistrationRequestDTO.setNdLocAccessType("Nd Loc Access Type");
//        submitRegistrationRequestDTO.setNdSpecNoNullYn("Nd Spec No Null Yn");
//        submitRegistrationRequestDTO.setNoOfSlides(1);
//        submitRegistrationRequestDTO.setNumEssential(10);
//        submitRegistrationRequestDTO.setNumTests(10);
//        submitRegistrationRequestDTO.setNumberOFSample("42");
//        submitRegistrationRequestDTO.setNumericPrefix("Numeric Prefix");
//        submitRegistrationRequestDTO.setNumericResult("Numeric Result");
//        submitRegistrationRequestDTO.setOperatingFacilityId("42");
//        submitRegistrationRequestDTO.setOrderDate("2020-03-01");
//        submitRegistrationRequestDTO.setOrderId("42");
//        submitRegistrationRequestDTO.setOrderLineNo(2);
//        submitRegistrationRequestDTO.setOrderTypeCode("Order Type Code");
//        submitRegistrationRequestDTO.setOrderedFacilityId("42");
//        submitRegistrationRequestDTO.setParameterConfidential("Parameter Confidential");
//        submitRegistrationRequestDTO.setParameterParentForm("Parameter Parent Form");
//        submitRegistrationRequestDTO.setParameterSourceExt("Parameter Source Ext");
//        submitRegistrationRequestDTO.setPatientClass("Patient Class");
//        submitRegistrationRequestDTO.setPatientId("42");
//        submitRegistrationRequestDTO.setPerformSiteCode("Perform Site Code");
//        submitRegistrationRequestDTO.setPrintLabelUrl("https://example.org/example");
//        submitRegistrationRequestDTO.setPrintRequestSlip("127.0.0.1");
//        submitRegistrationRequestDTO.setPrintRequestSlipUrl("https://example.org/example");
//        submitRegistrationRequestDTO.setPrioritySpecimen(true);
//        submitRegistrationRequestDTO.setRefSpecimenNo(1);
//        submitRegistrationRequestDTO.setReleasedById("42");
//        submitRegistrationRequestDTO.setReleasedDate("2020-03-01");
//        submitRegistrationRequestDTO.setRequestCheck("Request Check");
//        submitRegistrationRequestDTO.setRequestCheckFlag("Request Check Flag");
//        submitRegistrationRequestDTO.setRequestCommentCode1("Request Comment Code1");
//        submitRegistrationRequestDTO.setRequestCommentCode2("Request Comment Code2");
//        submitRegistrationRequestDTO.setRequestCommentCode3("Request Comment Code3");
//        submitRegistrationRequestDTO.setRequestCommentDesc1("Request Comment Desc1");
//        submitRegistrationRequestDTO.setRequestCommentDesc2("Request Comment Desc2");
//        submitRegistrationRequestDTO.setRequestCommentDesc3("Request Comment Desc3");
//        submitRegistrationRequestDTO.setResultPrintedDate("2020-03-01");
//        submitRegistrationRequestDTO.setResultSentYn("Result Sent Yn");
//        submitRegistrationRequestDTO.setRoomNum("Room Num");
//        submitRegistrationRequestDTO.setSectionCode("Section Code");
//        submitRegistrationRequestDTO.setSourceCode("Source Code");
//        submitRegistrationRequestDTO.setSourceType("Source Type");
//        submitRegistrationRequestDTO.setSpecColltdDateTime("2020-03-01");
//        submitRegistrationRequestDTO.setSpecGenYn("Spec Gen Yn");
//        submitRegistrationRequestDTO.setSpecRecdDateTime("2020-03-01");
//        submitRegistrationRequestDTO.setSpecRegdDateTime("2020-03-01");
//        submitRegistrationRequestDTO.setSpecimenNo("Specimen No");
//        submitRegistrationRequestDTO.setSpecimenTypeCode("Specimen Type Code");
//        submitRegistrationRequestDTO.setStatus("Status");
//        submitRegistrationRequestDTO.setTelNum("Tel Num");
//        submitRegistrationRequestDTO.setTestCode(new ArrayList<>());
//        submitRegistrationRequestDTO.setTfrVisitNo(1);
//        submitRegistrationRequestDTO.setUrgentIndicator("Urgent Indicator");
//        submitRegistrationRequestDTO.setUser("User");
//        submitRegistrationRequestDTO.setVerifiedDate("2020-03-01");
//        submitRegistrationRequestDTO.setVerifiedId("42");
//        submitRegistrationRequestDTO.setWardCode("Ward Code");
//        submitRegistrationRequestDTO.setWorkStationNo("Work Station No");
//        String content = (new ObjectMapper()).writeValueAsString(submitRegistrationRequestDTO);
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/registration/submitRegistration")
//                .param("languageId", "foo")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(content);
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Text '2020-03-01' could not be parsed at index 10"));
//    }
//
//    /**
//     * Test {@link RegistrationController#searchBySpecimenNoAck(String, String, String, String, String)}.
//     * <ul>
//     *   <li>Given {@link HashMap#HashMap()} a string is {@code 42}.</li>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#searchBySpecimenNoAck(String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test searchBySpecimenNoAck(String, String, String, String, String); given HashMap() a string is '42'; then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testSearchBySpecimenNoAck_givenHashMapAStringIs42_thenStatusIsOk() throws Exception {
//        // Arrange
//        HashMap<String, Object> stringObjectMap = new HashMap<>();
//        stringObjectMap.put(
//                "Received request to search for registration details with specimenNo: {}, facilityId: {}, applicationVersion:"
//                        + " {}, languageId: {}",
//                "42");
//        when(registrationService.getRegistrationDetailsAck(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(stringObjectMap);
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/searchBySpecimenNoAck/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/"
//                        + "{callingForm}", "Specimen No", "42", "1.0.2", "en", "Calling Form");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content()
//                        .string(
//                                "{\"Received request to search for registration details with specimenNo: {}, facilityId: {}, applicationVersion"
//                                        + ": {}, languageId: {}\":\"42\"}"));
//    }
//
//    /**
//     * Test {@link RegistrationController#searchBySpecimenNoAck(String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status four hundred.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#searchBySpecimenNoAck(String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test searchBySpecimenNoAck(String, String, String, String, String); then status four hundred")
//    @Tag("MaintainedByDiffblue")
//    void testSearchBySpecimenNoAck_thenStatusFourHundred() throws Exception {
//        // Arrange
//        when(registrationService.getRegistrationDetailsAck(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/searchBySpecimenNoAck/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/"
//                        + "{callingForm}", "Specimen No", "42", "1.0.2", "en", "Calling Form");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//    /**
//     * Test {@link RegistrationController#searchBySpecimenNoAck(String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then status {@link StatusResultMatchers#isNotFound()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#searchBySpecimenNoAck(String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test searchBySpecimenNoAck(String, String, String, String, String); then status isNotFound()")
//    @Tag("MaintainedByDiffblue")
//    void testSearchBySpecimenNoAck_thenStatusIsNotFound() throws Exception {
//        // Arrange
//        when(registrationService.getRegistrationDetailsAck(Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(new HashMap<>());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/searchBySpecimenNoAck/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/"
//                        + "{callingForm}", "Specimen No", "42", "1.0.2", "en", "Calling Form");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isNotFound())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content()
//                        .string(
//                                "{\"errorCode\":\"Error\",\"message\":\"No registration details found for the provided inputs.\"}"));
//    }
//
//    /**
//     * Test {@link RegistrationController#searchBySpecimenNo(String, String, String, String, String, String)}.
//     * <p>
//     * Method under test: {@link RegistrationController#searchBySpecimenNo(String, String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test searchBySpecimenNo(String, String, String, String, String, String)")
//    @Tag("MaintainedByDiffblue")
//    void testSearchBySpecimenNo() throws Exception {
//        // Arrange
//        when(registrationService.getRegistrationDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(new HashMap<>());
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/searchBySpecimenNo/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/"
//                        + "{userId}/{callingForm}", "Specimen No", "42", "1.0.2", "en", "42", "Calling Form");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("No registration details found for the provided inputs."));
//    }
//
//    /**
//     * Test {@link RegistrationController#searchBySpecimenNo(String, String, String, String, String, String)}.
//     * <ul>
//     *   <li>Given {@link HashMap#HashMap()} a string is {@code 42}.</li>
//     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#searchBySpecimenNo(String, String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test searchBySpecimenNo(String, String, String, String, String, String); given HashMap() a string is '42'; then status isOk()")
//    @Tag("MaintainedByDiffblue")
//    void testSearchBySpecimenNo_givenHashMapAStringIs42_thenStatusIsOk() throws Exception {
//        // Arrange
//        HashMap<String, Object> stringObjectMap = new HashMap<>();
//        stringObjectMap.put(
//                "Received request to search for registration details with specimenNo: {}, facilityId: {}, applicationVersion:"
//                        + " {}, languageId: {}",
//                "42");
//        when(registrationService.getRegistrationDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(stringObjectMap);
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/searchBySpecimenNo/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/"
//                        + "{userId}/{callingForm}", "Specimen No", "42", "1.0.2", "en", "42", "Calling Form");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
//                .andExpect(MockMvcResultMatchers.content()
//                        .string(
//                                "{\"Received request to search for registration details with specimenNo: {}, facilityId: {}, applicationVersion"
//                                        + ": {}, languageId: {}\":\"42\"}"));
//    }
//
//    /**
//     * Test {@link RegistrationController#searchBySpecimenNo(String, String, String, String, String, String)}.
//     * <ul>
//     *   <li>Then content string 'An error occurred'.</li>
//     * </ul>
//     * <p>
//     * Method under test: {@link RegistrationController#searchBySpecimenNo(String, String, String, String, String, String)}
//     */
//    @Test
//    @DisplayName("Test searchBySpecimenNo(String, String, String, String, String, String); then content string 'An error occurred'")
//    @Tag("MaintainedByDiffblue")
//    void testSearchBySpecimenNo_thenContentStringAnErrorOccurred() throws Exception {
//        // Arrange
//        when(registrationService.getRegistrationDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
//                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
//                .thenThrow(new InvalidInputException("An error occurred", "An error occurred"));
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .get("/api/registration/searchBySpecimenNo/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/"
//                        + "{userId}/{callingForm}", "Specimen No", "42", "1.0.2", "en", "42", "Calling Form");
//
//        // Act and Assert
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("An error occurred"));
//    }
//
//
//
//    /**
//     * Test validation: null userId in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with null userId")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_nullUserId() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId("42");
//        dto.setLanguageId("en");
//        dto.setUserId(null);
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid user ID. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: blank userId in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with blank userId")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_blankUserId() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId("42");
//        dto.setLanguageId("en");
//        dto.setUserId("");
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid user ID. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: null sectionCode in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with null sectionCode")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_nullSectionCode() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId("42");
//        dto.setLanguageId("en");
//        dto.setUserId("42");
//        dto.setSectionCode(null);
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid section code. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: blank sectionCode in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with blank sectionCode")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_blankSectionCode() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId("42");
//        dto.setLanguageId("en");
//        dto.setUserId("42");
//        dto.setSectionCode("");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid section code. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: null specimenNo in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with null specimenNo")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_nullSpecimenNo() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo(null);
//        dto.setFacilityId("42");
//        dto.setLanguageId("en");
//        dto.setUserId("42");
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid specimen number. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: blank specimenNo in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with blank specimenNo")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_blankSpecimenNo() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("");
//        dto.setFacilityId("42");
//        dto.setLanguageId("en");
//        dto.setUserId("42");
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid specimen number. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: null facilityId in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with null facilityId")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_nullFacilityId() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId(null);
//        dto.setLanguageId("en");
//        dto.setUserId("42");
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid facility ID. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: blank facilityId in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with blank facilityId")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_blankFacilityId() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId("");
//        dto.setLanguageId("en");
//        dto.setUserId("42");
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid facility ID. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: null languageId in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with null languageId")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_nullLanguageId() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId("42");
//        dto.setLanguageId(null);
//        dto.setUserId("42");
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid language ID. It cannot be a null or blank"));
//    }
//
//    /**
//     * Test validation: blank languageId in printLabel
//     */
//    @Test
//    @DisplayName("Test printLabel with blank languageId")
//    @Tag("MaintainedByDiffblue")
//    void testPrintLabel_blankLanguageId() throws Exception {
//        PrintLabelRequestDTO dto = new PrintLabelRequestDTO();
//        dto.setSpecimenNo("SP001");
//        dto.setFacilityId("42");
//        dto.setLanguageId("");
//        dto.setUserId("42");
//        dto.setSectionCode("Section Code");
//        dto.setTestCodes(new ArrayList<>());
//
//        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
//                .post("/api/registration/print-label")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(dto));
//
//        MockMvcBuilders.standaloneSetup(registrationController)
//                .setControllerAdvice(globalExceptionHandler)
//                .build()
//                .perform(requestBuilder)
//                .andExpect(MockMvcResultMatchers.status().is(400))
//                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
//                .andExpect(MockMvcResultMatchers.content().string("Invalid language ID. It cannot be a null or blank"));
//    }
//}