package com.user.service.impl;


import com.user.dto.FunctionControlDTO;
import com.user.exception.ErrorCodeException;
import com.user.model.FunctionControl;
import com.user.repository.FunctionControlRepository;
import com.user.repository.RLUserDeptRepository;
import com.user.repository.SmMessageViewRepository;
import com.user.repository.UserLangRepository;
import jakarta.persistence.EntityNotFoundException;
import org.apache.commons.beanutils.BeanUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FunctionControlServiceImplTest {

    @Mock
    private FunctionControlRepository functionControlRepository;

    @Mock
    private RLUserDeptRepository rlUserDeptRepository;

    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @Mock
    private UserLangRepository userLangRepository;

    @InjectMocks
    private FunctionControlServiceImpl functionControlService;

    @Test
    public void testCheckUserAssignment_WhenAssignToIsN_AllConditionsMet() {
        when(functionControlRepository.findAssignToParam()).thenReturn("N");
        when(rlUserDeptRepository.countValidSections(anyString(), anyString(), anyString())).thenReturn(1);
        when(rlUserDeptRepository.countValidSectionsWithPhysician(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(1);
        when(userLangRepository.countValidUser(anyString(), anyString(), anyString())).thenReturn(1);

        String result = functionControlService.checkUserAssignment("user1", "fac1", "sec1", "en", "v1");

        assertEquals("user1", result);
        verify(functionControlRepository).findAssignToParam();
        verify(rlUserDeptRepository).countValidSections("fac1", "user1", "sec1");
        verify(rlUserDeptRepository).countValidSectionsWithPhysician("fac1", "user1", "sec1", "fac1", "v1");
        verify(userLangRepository).countValidUser("fac1", "en", "user1");
    }

    @Test
    public void testCheckUserAssignment_WhenAssignToIsNotN() {
        when(functionControlRepository.findAssignToParam()).thenReturn("Y");

        String result = functionControlService.checkUserAssignment("user1", "fac1", "sec1", "en", "v1");

        assertEquals("user1", result);
        verify(functionControlRepository).findAssignToParam();
        verifyNoInteractions(rlUserDeptRepository, userLangRepository);
    }

    @Test
    void testCheckUserAssignment_WhenAssignToIsNull() {
        when(functionControlRepository.findAssignToParam()).thenReturn(null);
        when(userLangRepository.countValidUser(anyString(), anyString(), anyString())).thenReturn(1);
        when(rlUserDeptRepository.countValidSections(anyString(), anyString(), anyString())).thenReturn(1);
        when(rlUserDeptRepository.countValidSectionsWithPhysician(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(1);

        String result = functionControlService.checkUserAssignment("user1", "fac1", "sec1", "en", "v1");

        assertEquals("user1", result);
        verify(functionControlRepository).findAssignToParam();
    }


    @Test
    void testCheckUserAssignment_WhenUserDoesNotExist() {
        when(functionControlRepository.findAssignToParam()).thenReturn("N");
        when(userLangRepository.countValidUser(anyString(), anyString(), anyString())).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(eq("SY0229"), anyString()))
                .thenReturn("User not found");

        ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
            functionControlService.checkUserAssignment("user1", "fac1", "sec1", "en", "v1");
        });

        assertTrue(exception.getMessage().contains("SY0229"));
        assertTrue(exception.getMessage().contains("User not found"));

        verify(functionControlRepository).findAssignToParam();
        verify(userLangRepository).countValidUser("fac1", "en", "user1");
    }


    @Test
    public void testCheckUserAssignment_WhenNoValidSections() {
        when(functionControlRepository.findAssignToParam()).thenReturn("N");
        when(userLangRepository.countValidUser(anyString(), anyString(), anyString())).thenReturn(1);
        when(rlUserDeptRepository.countValidSections(anyString(), anyString(), anyString())).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(eq("RL0000"), anyString()))
                .thenReturn("No valid sections");

        ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
            functionControlService.checkUserAssignment("user1", "fac1", "sec1", "en", "v1");
        });

        assertTrue(exception.getMessage().contains("RL0000"));
        verify(functionControlRepository).findAssignToParam();
        verify(userLangRepository).countValidUser("fac1", "en", "user1");
        verify(rlUserDeptRepository).countValidSections("fac1", "user1", "sec1");
    }

    @Test
    public void testCheckUserAssignment_WhenNoValidSectionsWithPhysician() {
        when(functionControlRepository.findAssignToParam()).thenReturn("N");
        when(userLangRepository.countValidUser(anyString(), anyString(), anyString())).thenReturn(1);
        when(rlUserDeptRepository.countValidSections(anyString(), anyString(), anyString())).thenReturn(1);
        when(rlUserDeptRepository.countValidSectionsWithPhysician(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(eq("RL1021"), anyString()))
                .thenReturn("No valid sections with physician");

        ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
            functionControlService.checkUserAssignment("user1", "fac1", "sec1", "en", "v1");
        });

        assertTrue(exception.getMessage().contains("RL1021"));
        verify(functionControlRepository).findAssignToParam();
        verify(userLangRepository).countValidUser("fac1", "en", "user1");
        verify(rlUserDeptRepository).countValidSections("fac1", "user1", "sec1");
        verify(rlUserDeptRepository).countValidSectionsWithPhysician("fac1", "user1", "sec1", "fac1", "v1");
    }

    @Test
    public void testCheckUserAssignment_WhenUserIdIsNull() {

        String result = functionControlService.checkUserAssignment(null, "fac1", "sec1", "en", "v1");

        assertNull(result);
        verifyNoInteractions(functionControlRepository, rlUserDeptRepository, userLangRepository);
    }

    @Test
    public void testGetErrorMessageByErrorCode_WhenRepositoryThrowsException() {
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        String result = functionControlService.getErrorMessageByErrorCode("TEST_CODE", "en");

        assertEquals("An unexpected error occurred while processing the request.", result);
        verify(smMessageViewRepository).getErrorMessage("TEST_CODE", "en");
    }

    @Test
    void testCreateFunctionControl_Success() throws InvocationTargetException, IllegalAccessException {
        FunctionControlDTO inputDto = new FunctionControlDTO();
        inputDto.setSiteId("SITE001");
        inputDto.setModuleId("MOD001");
        inputDto.setFunctionalityId("FUNC001");
        inputDto.setFunctionalityDesc("Test Description");
        inputDto.setKey1("K1");
        inputDto.setValue1("V1");
        inputDto.setAddedById("admin");
        inputDto.setAddedDate(new Date());

        FunctionControl savedEntity = new FunctionControl();
        BeanUtils.copyProperties(inputDto, savedEntity);

        when(functionControlRepository.save(any(FunctionControl.class))).thenReturn(savedEntity);

        FunctionControlDTO result = functionControlService.createFunctionControl(inputDto);

        assertNotNull(result);
        assertEquals(inputDto.getSiteId(), result.getSiteId());
        assertEquals(inputDto.getFunctionalityId(), result.getFunctionalityId());
        assertEquals(inputDto.getValue1(), result.getValue1());

        verify(functionControlRepository, times(1)).save(any(FunctionControl.class));
    }

    @Test
    void testUpdateFunctionControl_Success() {
        String siteId = "SITE_001";
        Date now = new Date();

        FunctionControl existingEntity = new FunctionControl();
        existingEntity.setSiteId(siteId);
        existingEntity.setModuleId("MOD_OLD");
        existingEntity.setFunctionalityId("FUNC_OLD");
        existingEntity.setModifiedDate(new Date(0)); // Old date

        FunctionControlDTO updateDto = new FunctionControlDTO();
        updateDto.setSiteId(siteId);
        updateDto.setModuleId("MOD_NEW");
        updateDto.setFunctionalityId("FUNC_NEW");
        updateDto.setKey1("NEW_KEY");
        updateDto.setValue1("NEW_VALUE");
        updateDto.setModifiedById("USER_123");
        updateDto.setModifiedDate(now);
        updateDto.setModifiedAtWsNo("WS_456");
        updateDto.setModifiedFacilityId("FAC_789");

        when(functionControlRepository.findById(siteId)).thenReturn(java.util.Optional.of(existingEntity));
        when(functionControlRepository.save(any(FunctionControl.class))).thenAnswer(invocation -> {
            FunctionControl saved = invocation.getArgument(0);
            // Verify the entity was updated before save
            assertEquals("MOD_NEW", saved.getModuleId());
            assertEquals("FUNC_NEW", saved.getFunctionalityId());
            assertEquals("NEW_KEY", saved.getKey1());
            assertEquals("NEW_VALUE", saved.getValue1());
            assertEquals("USER_123", saved.getModifiedById());
            assertEquals(now, saved.getModifiedDate());
            assertEquals("WS_456", saved.getModifiedAtWsNo());
            assertEquals("FAC_789", saved.getModifiedFacilityId());
            return saved;
        });

        FunctionControlDTO result = functionControlService.updateFunctionControl(updateDto);

        assertNotNull(result);
        assertEquals(siteId, result.getSiteId());
        assertEquals("MOD_NEW", result.getModuleId());
        assertEquals("FUNC_NEW", result.getFunctionalityId());
        assertEquals("NEW_KEY", result.getKey1());
        assertEquals("NEW_VALUE", result.getValue1());
        assertEquals("USER_123", result.getModifiedById());
        assertEquals(now, result.getModifiedDate());
        assertEquals("WS_456", result.getModifiedAtWsNo());
        assertEquals("FAC_789", result.getModifiedFacilityId());

        verify(functionControlRepository).findById(siteId);
        verify(functionControlRepository).save(any(FunctionControl.class));
    }

    @Test
    void testDeleteFunctionControl_Success() {
        String siteId = "SITE_001";
        FunctionControl mockEntity = new FunctionControl();
        mockEntity.setSiteId(siteId);

        when(functionControlRepository.findById(siteId))
                .thenReturn(Optional.of(mockEntity));
        doNothing().when(functionControlRepository).delete(mockEntity);

        functionControlService.deleteFunctionControl(siteId);

        verify(functionControlRepository).findById(siteId);
        verify(functionControlRepository).delete(mockEntity);
    }

    @Test
    void testDeleteFunctionControl_WhenNotFound_ShouldThrowException() {
        String siteId = "NON_EXISTENT_SITE";

        when(functionControlRepository.findById(siteId))
                .thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            functionControlService.deleteFunctionControl(siteId);
        });

        assertEquals("FunctionControl not found with siteId: " + siteId, exception.getMessage());
        verify(functionControlRepository).findById(siteId);
        verify(functionControlRepository, never()).delete(any());
    }

    @Test
    void testGetFunctionControlById_Success() {

        String siteId = "SITE_001";
        FunctionControl mockEntity = new FunctionControl();
        mockEntity.setSiteId(siteId);
        mockEntity.setModuleId("MOD_001");
        mockEntity.setFunctionalityId("FUNC_001");

        when(functionControlRepository.findById(siteId))
                .thenReturn(Optional.of(mockEntity));

        FunctionControlDTO result = functionControlService.getFunctionControlById(siteId);

        assertNotNull(result);
        assertEquals(siteId, result.getSiteId());
        assertEquals("MOD_001", result.getModuleId());
        assertEquals("FUNC_001", result.getFunctionalityId());

        verify(functionControlRepository).findById(siteId);
    }

    @Test
    void testGetFunctionControlById_WhenNotFound_ShouldThrowException() {
        String siteId = "NON_EXISTENT_SITE";

        when(functionControlRepository.findById(siteId))
                .thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            functionControlService.getFunctionControlById(siteId);
        });

        assertEquals("FunctionControl not found with siteId: " + siteId, exception.getMessage());
        verify(functionControlRepository).findById(siteId);
    }

    @Test
    void testGetAllFunctionControls_Success() {
        List<FunctionControl> mockEntities = Arrays.asList(
                createMockFunctionControl("SITE_001", "MOD_001", "FUNC_001"),
                createMockFunctionControl("SITE_002", "MOD_002", "FUNC_002"),
                createMockFunctionControl("SITE_003", "MOD_003", "FUNC_003")
        );

        when(functionControlRepository.findAll()).thenReturn(mockEntities);

        List<FunctionControlDTO> result = functionControlService.getAllFunctionControls();

        assertNotNull(result);
        assertEquals(3, result.size());

        FunctionControlDTO firstDto = result.get(0);
        assertEquals("SITE_001", firstDto.getSiteId());
        assertEquals("MOD_001", firstDto.getModuleId());
        assertEquals("FUNC_001", firstDto.getFunctionalityId());

        FunctionControlDTO secondDto = result.get(1);
        assertEquals("SITE_002", secondDto.getSiteId());
        assertEquals("MOD_002", secondDto.getModuleId());
        assertEquals("FUNC_002", secondDto.getFunctionalityId());

        FunctionControlDTO thirdDto = result.get(2);
        assertEquals("SITE_003", thirdDto.getSiteId());
        assertEquals("MOD_003", thirdDto.getModuleId());
        assertEquals("FUNC_003", thirdDto.getFunctionalityId());

        verify(functionControlRepository).findAll();
    }

    private FunctionControl createMockFunctionControl(String siteId, String moduleId, String functionalityId) {
        FunctionControl entity = new FunctionControl();
        entity.setSiteId(siteId);
        entity.setModuleId(moduleId);
        entity.setFunctionalityId(functionalityId);
        entity.setKey1("KEY_" + siteId);
        entity.setValue1("VALUE_" + siteId);
        entity.setAddedById("USER_" + siteId);
        entity.setAddedDate(new Date());
        return entity;
    }

}

