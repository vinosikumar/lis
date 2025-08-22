package com.user.service;

import com.user.dto.ApplUserDTO;
import com.user.exception.PropertyCopyException;
import com.user.exception.ResourceNotFoundException;
import com.user.model.ApplUser;
import com.user.repository.ApplUserRepository;
import com.user.service.impl.ApplUserServiceImpl;
import org.apache.commons.beanutils.BeanUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import static org.mockito.Mockito.mockStatic;
import org.mockito.MockedStatic;

import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ApplUserServiceImplTest {

    @Mock
    private ApplUserRepository applUserRepository;

    @InjectMocks
    private ApplUserServiceImpl applUserService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllUsersSuccess(){
        when(applUserRepository.findAll()).thenReturn(List.of(new ApplUser()));
        assertNotNull(applUserService.getAllUsers());
    }

    @Test
    void getUserByIdSuccess(){
        String userId = "userId";
        when(applUserRepository.findById(userId)).thenReturn(Optional.of(new ApplUser()));
        assertNotNull(applUserService.getUserById(userId));
    }

    @Test
    void getUserByIdFailure(){
        String userId = "userId";
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> applUserService.getUserById(userId));
        assertEquals("User not found " + userId, resourceNotFoundException.getMessage());
    }

    @Test
    void createUserSuccess(){
        ApplUserDTO applUserDTO = new ApplUserDTO();
        ApplUser savedUser = new ApplUser();
        when(applUserRepository.save(ArgumentMatchers.any(ApplUser.class))).thenReturn(savedUser);
        assertNotNull(applUserService.createUser(applUserDTO));
    }

    @Test
    void createUserFailure(){
        ApplUserDTO applUserDTO = new ApplUserDTO();
        try (MockedStatic<BeanUtils> mockedBeanUtils = mockStatic(BeanUtils.class)) {
            mockedBeanUtils.when(() -> BeanUtils.copyProperties(new ApplUser(), new ApplUserDTO()))
                    .thenThrow(new InvocationTargetException(new RuntimeException("Simulated")));
            assertThrows(PropertyCopyException.class, () ->
                applUserService.createUser(applUserDTO)
            );
        }
    }

    @Test
    void updateUserSuccess(){
        String userId = "userId";
        ApplUserDTO applUserDTO = new ApplUserDTO();
        ApplUser existingUser = new ApplUser();
        when(applUserRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(applUserRepository.save(ArgumentMatchers.any(ApplUser.class))).thenReturn(existingUser);
        assertNotNull(applUserService.updateUser(userId, applUserDTO));
    }

    @Test
    void updateUserFailure(){
        String userId = "userId";
        ApplUserDTO applUserDTO = new ApplUserDTO();
        when(applUserRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> {
            applUserService.updateUser(userId, applUserDTO);
        });
    }

    @Test
    void updateUserFailureWhenConvertingValues(){
        String userId = "userId";
        ApplUserDTO applUserDTO = new ApplUserDTO();
        ApplUser existingUser = new ApplUser();
        when(applUserRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        try (MockedStatic<BeanUtils> mockedBeanUtils = mockStatic(BeanUtils.class)) {
            mockedBeanUtils.when(() -> BeanUtils.copyProperties(new ApplUser(), new ApplUserDTO()))
                    .thenThrow(new InvocationTargetException(new RuntimeException("Simulated")));
            assertThrows(PropertyCopyException.class, () ->
                    applUserService.updateUser(userId, applUserDTO)
            );
        }
    }

    @Test
    void deleteUserSuccess(){
        String userId = "userId";
        ApplUser existingUser = new ApplUser();
        when(applUserRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        applUserService.deleteUser(userId);
    }

    @Test
    void deleteUserFailure(){
        String userId = "userId";
        when(applUserRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
                applUserService.deleteUser(userId)
        );
    }
}
