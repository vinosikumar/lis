package com.result.service.impl;

import com.emlis.common.model.TestCode;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.result.dto.*;
import com.result.exception.BusinessException;
import com.result.exception.ResourceNotFoundException;
import com.result.model.*;
import com.result.model.compositekeys.RlTemplateResultDetailId;
import com.result.model.compositekeys.TemplateDetailId;
import com.result.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TemplateServiceImplTest {

    @Mock
    private RlOleResultTextRepository rlOleResultTextRepository;

    @InjectMocks
    private TemplateServiceImpl templateService;

    @Mock
    private TemplateHeaderRepository headerRepo;

    @Mock
    private TemplateDetailRepository detailRepo;

    @Mock
    private TemplateDataItemRepository dataItemRepo;

    @Mock
    private TestCodeRepository testCodeRepository;

    @Mock
    private RlTemplateResultDetailRepository rlTemplateResultDetailRepository;

    @Mock
    private HelperService helperService;


    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        objectMapper.registerModule(new JavaTimeModule());

        Field objectMapperField = TemplateServiceImpl.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(templateService, objectMapper);
    }
    private RlOleResultTextDTO buildSampleDTO() {
        RlOleResultTextDTO dto = new RlOleResultTextDTO();
        dto.setOperatingFacilityId("QF");
        dto.setSpecimenNo(5013000010L);
        dto.setPatientId("149877");
        dto.setGroupTestCode("FNA");
        dto.setTestCode("FNA");
        dto.setResultDataHtml("<html>Sample</html>");
        dto.setAddedById("SATHIARAJ");
        dto.setModifiedById("SATHIARAJ");
        dto.setAddedDate(new Date());
        dto.setModifiedDate(new Date());
        dto.setAddedAtWsNo("ISOFT01");
        dto.setAddedFacilityId("QF");
        dto.setModifiedAtWsNo("ISOFT01");
        dto.setModifiedFacilityId("QF");
        return dto;
    }

    private TemplateCreationRequestDTO buildRequestDTO() {
        TemplateHeaderDTO headerDTO = new TemplateHeaderDTO();
        headerDTO.setTemplateCode("TMP001");
        headerDTO.setTemplateName("Blood Test");
        headerDTO.setEffStatus("A");
        headerDTO.setAddedById("USR001");
        headerDTO.setAddedDate(LocalDate.now().atStartOfDay());
        headerDTO.setAddedAtWsNo("WS001");
        headerDTO.setAddedFacilityId("FAC001");
        headerDTO.setModifiedById("USR002");
        headerDTO.setModifiedDate(LocalDate.now().atStartOfDay());
        headerDTO.setModifiedAtWsNo("WS002");
        headerDTO.setModifiedFacilityId("FAC002");

        TemplateDetailDTO detailDTO = new TemplateDetailDTO();
        detailDTO.setTemplateCode("TMP001");
        detailDTO.setTemplateSeq(1);
        detailDTO.setTemplateDataItemCode("ITEM001");
        detailDTO.setAddedById("USR001");
        detailDTO.setAddedDate(LocalDate.now().atStartOfDay());
        detailDTO.setModifiedById("USR002");
        detailDTO.setModifiedDate(LocalDate.now().atStartOfDay());
        detailDTO.setItemsSelected(true);

        TemplateCreationRequestDTO requestDTO = new TemplateCreationRequestDTO();
        requestDTO.setHeader(headerDTO);
        requestDTO.setDetails(List.of(detailDTO));

        return requestDTO;
    }

    @Test
    void testCreateOrUpdateTemplate_UpdateExisting() {
        TemplateCreationRequestDTO dto = buildRequestDTO();
        TemplateHeader existing = new TemplateHeader();
        existing.setTemplateDetails(new ArrayList<>());

        when(headerRepo.findById("TMP001")).thenReturn(Optional.of(existing));
        when(dataItemRepo.findAllDataItemCodes()).thenReturn(List.of("ITEM001"));

        assertDoesNotThrow(() -> templateService.createOrUpdateTemplate(dto));
        verify(headerRepo, times(1)).save(any(TemplateHeader.class));
    }

    @Test
    void testCreateOrUpdateTemplate_InvalidItemCode() {
        TemplateCreationRequestDTO dto = buildRequestDTO();

        when(headerRepo.findById("TMP001")).thenReturn(Optional.empty());
        when(dataItemRepo.findAllDataItemCodes()).thenReturn(List.of("WRONG_ITEM_CODE"));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> templateService.createOrUpdateTemplate(dto));

    }

        @Test
    void testDeleteTemplateByCode_Success() {
        TemplateHeader header = new TemplateHeader();
        when(headerRepo.findById("TMP001")).thenReturn(Optional.of(header));

        assertDoesNotThrow(() -> templateService.deleteTemplateByCode("TMP001"));
        verify(headerRepo, times(1)).delete(header);
    }

    @Test
    void testDeleteTemplateByCode_NotFound() {
        when(headerRepo.findById("TMP001")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> templateService.deleteTemplateByCode("TMP001"));

        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Template code 'TMP001' not found."));
    }

    @Test
    void testGetTemplateByCode_Success() {
        TemplateHeader header = new TemplateHeader();
        header.setTemplateCode("TMP001");
        header.setTemplateName("Test");

        TemplateDetail detail = new TemplateDetail();
        TemplateDetailId id = TemplateDetailId.builder()
                .templateCode("TMP001")
                .dataItemSeq(1)
                .dataItemCode("ITEM001")
                .build();
        detail.setId(id);

        when(headerRepo.findById("TMP001")).thenReturn(Optional.of(header));
        when(detailRepo.findAllByIdTemplateCode("TMP001")).thenReturn(List.of(detail));

        TemplateCreationRequestDTO result = templateService.getTemplateByCode("TMP001");

        assertNotNull(result);
        assertEquals("TMP001", result.getHeader().getTemplateCode());
        assertEquals(1, result.getDetails().size());
        assertEquals("ITEM001", result.getDetails().get(0).getTemplateDataItemCode());
    }

    @Test
    void testGetTemplateByCode_NotFound() {
        when(headerRepo.findById("TMP001")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> templateService.getTemplateByCode("TMP001"));

        assertEquals("Template not found with code: TMP001", ex.getMessage());
    }
    @Test
    void testSaveRlOleResultTextDataSuccess() {
        RlOleResultTextDTO dto = buildSampleDTO();
        doReturn(new TestCode()).when(testCodeRepository).findByTestCode(any());
        doReturn("Template Name").when(headerRepo).findTemplateNameByCode(any());
        assertDoesNotThrow(() -> templateService.saveRlOleResultTextData(dto));
        verify(rlOleResultTextRepository, times(1)).save(any(RlOleResultText.class));
    }

    @Test
    void testSaveRlOleResultTextDataDataAccessException() {
        RlOleResultTextDTO dto = buildSampleDTO();
        doReturn(new TestCode()).when(testCodeRepository).findByTestCode(any());
        doReturn("Template Name").when(headerRepo).findTemplateNameByCode(any());
        doThrow(new DataAccessException("DB error") {}).when(rlOleResultTextRepository).save(any(RlOleResultText.class));
        DataAccessException exception = assertThrows(DataAccessException.class, () ->
                templateService.saveRlOleResultTextData(dto)
        );
        assertEquals("DB error", exception.getMessage());
        verify(rlOleResultTextRepository, times(1)).save(any(RlOleResultText.class));
    }

    @Test
    void displayTextEditorSuccess() {
        String testCode = "TEST123";
        String specimenNo = "1234234242";

        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setTemplateCode("TMP001");

        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        when(rlTemplateResultDetailRepository.countBySpecimenNoAndTestCodeNative(anyLong(), eq(testCode)))
                .thenReturn(0L);


        // Mock detailRepo to return dataItemCodes as List<Map<String,Object>>
        List<Map<String, Object>> dataItemCodes = new ArrayList<>();
        Map<String, Object> code1 = new HashMap<>();
        code1.put("dataItemCode", "0001");
        code1.put("dataItemText", "Result1");
        dataItemCodes.add(code1);

        Map<String, Object> code2 = new HashMap<>();
        code2.put("dataItemCode", "0002");
        code2.put("dataItemText", "Result2");
        dataItemCodes.add(code2);

        when(detailRepo.findDataItemCodesByTemplateCode("TMP001"))
                .thenReturn(dataItemCodes);

        // Mock dataItemRepo to return descriptions in bulk
        List<Map<String, Object>> descList = new ArrayList<>();
        Map<String, Object> d1 = new HashMap<>();
        d1.put("dataItemCode", "0001");
        d1.put("description", "Glucose");
        descList.add(d1);

        Map<String, Object> d2 = new HashMap<>();
        d2.put("dataItemCode", "0002");
        d2.put("description", "Cholesterol");
        descList.add(d2);

        when(dataItemRepo.findDataItemDescriptionsByDataItemCodeIn(List.of("0001", "0002")))
                .thenReturn(descList);

        // Call the service
        List<Map<String, Object>> result = templateService.displayTextEditor(testCode, specimenNo);

        // Verify result
        assertNotNull(result);
        assertEquals(2, result.size());

        Map<String, Object> first = result.get(0);
        assertEquals("0001", first.get("dataItemCode"));
        assertEquals("Glucose", first.get("description"));
        assertEquals("Result1", first.get("resultText"));

        Map<String, Object> second = result.get(1);
        assertEquals("0002", second.get("dataItemCode"));
        assertEquals("Cholesterol", second.get("description"));
        assertEquals("Result2", second.get("resultText"));

        // Verify mocks
        verify(testCodeRepository).findByTestCode(testCode);
        verify(detailRepo).findDataItemCodesByTemplateCode("TMP001");
        verify(dataItemRepo).findDataItemDescriptionsByDataItemCodeIn(List.of("0001", "0002"));
    }



    @Test
    void displayTextEditorFailureWhenTestCodeNotFound() {
        String testCode = "INVALID";
        String specimenNo = "INVALID";
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(null);
        List<Map<String, Object>> result = templateService.displayTextEditor(testCode, specimenNo);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(testCodeRepository).findByTestCode(testCode);
        verifyNoInteractions(detailRepo, dataItemRepo);
    }

    @Test
    void displayTextEditorFailureWhenTemplateCodeIsNull() {
        String testCode = "TEST123";
        String specimenNo = "346324123";
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setTemplateCode(null);
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        List<Map<String, Object>> result = templateService.displayTextEditor(testCode, specimenNo);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(testCodeRepository).findByTestCode(testCode);
        verifyNoInteractions(detailRepo, dataItemRepo);
    }

    @Test
    void displayTextEditorFailurewhenNoDataItemsFound() {
        String testCode = "TEST123";
        String specimenNo = "12350002324";
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setTemplateCode("TMP001");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        when(detailRepo.findDataItemCodesByTemplateCode("TMP001")).thenReturn(Collections.emptyList());
        List<Map<String, Object>> result = templateService.displayTextEditor(testCode, specimenNo);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(testCodeRepository).findByTestCode(testCode);
        verify(detailRepo).findDataItemCodesByTemplateCode("TMP001");
        verifyNoInteractions(dataItemRepo);
    }

    @Test
    void testGetTemplateCodeByTestCode_Success() {
        String testCode = "T123";
        String expectedTemplateCode = "TEMP001";
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setTemplateCode(expectedTemplateCode);
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        String result = templateService.getTemplateCodeByTestCode(testCode);
        assertNotNull(result);
        assertEquals(expectedTemplateCode, result);
        verify(testCodeRepository, times(1)).findByTestCode(testCode);
    }

    @Test
    void testGetTemplateCodeByTestCode_Failure_NotFound() {
        String testCode = "INVALID";
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(null);

        String result = templateService.getTemplateCodeByTestCode(testCode);

        assertNull(result);
        verify(testCodeRepository, times(1)).findByTestCode(testCode);
    }

    @Test
    void testGetAllTemplates_Success() {
        TemplateHeader header = new TemplateHeader();
        header.setTemplateCode("1");
        header.setAddedDate(LocalDateTime.of(2025, 8, 10, 10, 0));
        header.setModifiedDate(LocalDateTime.of(2025, 8, 12, 12, 0));

        TemplateDetailId detailId = new TemplateDetailId("TMP001", 1, "ITEM001");
        TemplateDetail detail = new TemplateDetail();
        detail.setId(detailId);
        header.setTemplateDetails(Collections.singletonList(detail));

        when(headerRepo.findAll()).thenReturn(Collections.singletonList(header));

        List<TemplateCreationRequestDTO> result = templateService.getAllTemplates();

        assertNotNull(result);
        assertEquals(1, result.size());

        TemplateCreationRequestDTO dto = result.get(0);
        assertEquals("TMP001", dto.getDetails().get(0).getTemplateCode());
    }

    @Test
    void testGetAllTemplates_EmptyList() {
        // Given
        when(headerRepo.findAll()).thenReturn(Collections.emptyList());

        // When
        List<TemplateCreationRequestDTO> result = templateService.getAllTemplates();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllTemplates_NullDatesHandled() {
        TemplateHeader header = new TemplateHeader();
        header.setEffStatus("E");
        header.setTemplateDetails(new ArrayList<>());

        when(headerRepo.findAll()).thenReturn(Collections.singletonList(header));

        List<TemplateCreationRequestDTO> result = templateService.getAllTemplates();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("E", result.get(0).getHeader().getEffStatus());
    }

    @Test
    void testGetAllTemplates_ExceptionCase() {
        when(headerRepo.findAll()).thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> templateService.getAllTemplates());
        assertEquals("DB error", ex.getMessage());
    }

    @Test
    void testGetAllTemplateDataItems_Success() {
        List<TemplateDataItemDTO> result = templateService.getAllTemplateDataItems();
        assertNotNull(result);
        assertEquals(0, result.size());

    }

    @Test
    void testGetAllTemplateDataItems_Failure_EmptyList() {
        when(dataItemRepo.findAllSortedByDataItemCodeIgnoreCase())
                .thenReturn(Collections.emptyList());

        List<TemplateDataItemDTO> result = templateService.getAllTemplateDataItems();

        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result should be empty when no data items exist");
    }

    @Test
    void testGetAllTemplateDataItems_Failure_Exception() {
        when(dataItemRepo.findAllSortedByDataItemCodeIgnoreCase())
                .thenThrow(new RuntimeException("DB connection failed"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> templateService.getAllTemplateDataItems());

        assertEquals("DB connection failed", exception.getMessage());
    }

    @Test
    void validateTemplateCode_success_whenCodeDoesNotExist() {
        String templateCode = "TMP123";
        when(headerRepo.existsById(templateCode)).thenReturn(false);

        assertDoesNotThrow(() -> templateService.validateTemplateCode(templateCode));

        verify(headerRepo, times(1)).existsById(templateCode);
    }

    @Test
    void validateTemplateCode_failure_whenCodeExists() {
        String templateCode = "TMP123";
        when(headerRepo.existsById(templateCode)).thenReturn(true);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> templateService.validateTemplateCode(templateCode)
        );

        assertEquals("Template code already exists", exception.getExceptionMessage());
        assertEquals("404", exception.getErrorCode());

        verify(headerRepo, times(1)).existsById(templateCode);
    }

    @Test
    void validateTemplateCode_failure_dueToDataAccessException() {
        String templateCode = "TMP123";
        when(headerRepo.existsById(templateCode)).thenThrow(new DataAccessException("DB error") {});

        DataAccessException exception = assertThrows(
                DataAccessException.class,
                () -> templateService.validateTemplateCode(templateCode)
        );

        assertEquals("DB error", exception.getMessage());

        verify(headerRepo, times(1)).existsById(templateCode);
    }

    @Test
    void testSaveTemplateStatus_NullList_ShouldReturnWithoutCallingRepo() throws DataAccessException {
        templateService.saveTemplateStatus(null);
        verifyNoInteractions(headerRepo);
    }

    @Test
    void testSaveTemplateStatus_EmptyList_ShouldReturnWithoutCallingRepo() throws DataAccessException {
        templateService.saveTemplateStatus(Collections.emptyList());
        verifyNoInteractions(headerRepo);
    }

    @Test
    void testSaveTemplateStatus_ValidList_ShouldCallUpdateStatusBulk() throws DataAccessException {
        TemplateHeaderDTO dto1 = new TemplateHeaderDTO();
        TemplateHeaderDTO dto2 = new TemplateHeaderDTO();
        TemplateHeaderDTO dto3 = new TemplateHeaderDTO();

        dto1.setEffStatus("ACTIVE");
        dto1.setTemplateCode("CODE1");

        dto2.setEffStatus("INACTIVE");
        dto2.setTemplateCode("CODE2");

        dto3.setEffStatus("ACTIVE");
        dto3.setTemplateCode("CODE3");

        List<TemplateHeaderDTO> dtoList = Arrays.asList(dto1, dto2, dto3);

        templateService.saveTemplateStatus(dtoList);

        verify(headerRepo, times(1))
                .updateStatusBulk(eq("ACTIVE"), eq(Arrays.asList("CODE1", "CODE3")));
        verify(headerRepo, times(1))
                .updateStatusBulk(eq("INACTIVE"), eq(Arrays.asList("CODE2")));
    }

    @Test
    void testSaveRlOleResultTextData_NoResultText_ShouldSaveOnlyRlOleResultText() {
        RlOleResultTextDTO dto = new RlOleResultTextDTO();
        dto.setSpecimenNo(1001L);
        dto.setTestCode("TEST123");
        dto.setResultDataHtml("<p>dummy</p>");
        dto.setResultTextDTOList(Collections.emptyList());

        templateService.saveRlOleResultTextData(dto);

        verify(rlOleResultTextRepository, times(1)).save(any(RlOleResultText.class));
        verifyNoInteractions(dataItemRepo, rlTemplateResultDetailRepository);
    }


    @Test
    void testSaveRlOleResultTextData_UpdateExistingRecord() {
        RlOleResultTextDTO dto = new RlOleResultTextDTO();
        dto.setSpecimenNo(2001L);
        dto.setTestCode("TEST123");
        dto.setResultTextDTOList(List.of(new ResultTextDTO("Glucose", "NEW_VALUE")));

        when(dataItemRepo.findCodesByDataItemNames(anyList()))
                .thenReturn(List.of(Map.of("dataItemName", "Glucose", "dataItemCode", "D001")));

        RlTemplateResultDetailId id = new RlTemplateResultDetailId();
        id.setDataItemCode("D001");
        id.setSpecimenNo(2001L);
        id.setTestCode("TEST123");

        RlTemplateResultDetail existing = RlTemplateResultDetail.builder()
                .id(id)
                .dataItemText("OLD_VALUE")
                .build();

        when(rlTemplateResultDetailRepository.findAllByIdSpecimenNoAndIdTestCode(2001L, "TEST123"))
                .thenReturn(List.of(existing));

        templateService.saveRlOleResultTextData(dto);

        verify(rlTemplateResultDetailRepository, times(1))
                .updateTemplateResultDetail(any(), any(), eq("NEW_VALUE"), any(), eq(2001L), eq("TEST123"), eq("D001"));
    }

    @Test
    void testSaveRlOleResultTextData_InsertNewRecord() {
        RlOleResultTextDTO dto = new RlOleResultTextDTO();
        dto.setSpecimenNo(3001L);
        dto.setTestCode("TEST123");
        dto.setPatientId("99");
        dto.setGroupTestCode("GRP1");
        dto.setResultTextDTOList(List.of(new ResultTextDTO("Cholesterol", "VAL123")));

        when(dataItemRepo.findCodesByDataItemNames(anyList()))
                .thenReturn(List.of(Map.of("dataItemName", "Cholesterol", "dataItemCode", "D002")));

        when(rlTemplateResultDetailRepository.findAllByIdSpecimenNoAndIdTestCode(3001L, "TEST123"))
                .thenReturn(Collections.emptyList());
        TestCode testCode = new TestCode();
        testCode.setTestCode("TEST123");
        when(testCodeRepository.findByTestCode("TEST123"))
                .thenReturn(testCode);
        when(rlTemplateResultDetailRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));
        templateService.saveRlOleResultTextData(dto);
    }


    @Test
    void testSaveRlOleResultTextData_NoDataItemCodeFound_ShouldSkip() {
        RlOleResultTextDTO dto = new RlOleResultTextDTO();
        dto.setSpecimenNo(4001L);
        dto.setTestCode("TEST123");
        dto.setResultTextDTOList(List.of(new ResultTextDTO("UnknownName", "VAL999")));

        when(dataItemRepo.findCodesByDataItemNames(anyList()))
                .thenReturn(Collections.emptyList());

        when(rlTemplateResultDetailRepository.findAllByIdSpecimenNoAndIdTestCode(anyLong(), anyString()))
                .thenReturn(Collections.emptyList());

        templateService.saveRlOleResultTextData(dto);

        verify(rlTemplateResultDetailRepository, never()).saveAll(anyList());
    }

    @Test
    void testSaveRlOleResultTextData_WhenSaveThrows_ShouldPropagate() {
        RlOleResultTextDTO dto = new RlOleResultTextDTO();
        dto.setSpecimenNo(5001L);
        dto.setTestCode("TEST123");

        when(rlOleResultTextRepository.save(any(RlOleResultText.class)))
                .thenThrow(new DataAccessResourceFailureException("DB error"));

        assertThrows(DataAccessException.class, () -> templateService.saveRlOleResultTextData(dto));
    }

}
