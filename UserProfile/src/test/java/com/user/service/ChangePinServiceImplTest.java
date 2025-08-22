package com.user.service;

import com.user.dto.ChangePinRequestDTO;
import com.user.dto.ChangePinResponseDTO;
import com.user.model.ApplUser;
import com.user.repository.ApplUserRepository;
import com.user.service.impl.ChangePinServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ChangePinServiceImplTest {

    @Mock
    private ApplUserRepository applUserRepository;

    @InjectMocks
    private ChangePinServiceImpl changePinService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void changePinSuccess(){
        ChangePinRequestDTO changePinRequestDTO = new ChangePinRequestDTO();
        changePinRequestDTO.setUserId("user456");
        changePinRequestDTO.setOldPin("��");
        changePinRequestDTO.setNewPin("5678");
        changePinRequestDTO.setReEnterNewPin("5678");
        ReflectionTestUtils.setField(changePinService, "encryptionKey", "7aa:qER[PP=00a0+");
        ApplUser applUser = new ApplUser();
        applUser.setPinNo("1234556");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ChangePinResponseDTO changePinResponseDTO = changePinService.changePin(changePinRequestDTO);
        assertNotNull(changePinResponseDTO);
        assertEquals("PIN changed successfully.", changePinResponseDTO.getMessage());
    }

    @Test
    void changePinFailureWhenOldPinIsNull(){
        ChangePinRequestDTO changePinRequestDTO = new ChangePinRequestDTO();
        changePinRequestDTO.setUserId("user456");
        changePinRequestDTO.setNewPin("5678");
        changePinRequestDTO.setReEnterNewPin("5678");
        ChangePinResponseDTO changePinResponseDTO = changePinService.changePin(changePinRequestDTO);
        assertNotNull(changePinResponseDTO);
        assertEquals("Old PIN cannot be blank.", changePinResponseDTO.getMessage());
    }

    @Test
    void changePinFailureWhenNewPinIsNull(){
        ChangePinRequestDTO changePinRequestDTO = new ChangePinRequestDTO();
        changePinRequestDTO.setUserId("user456");
        changePinRequestDTO.setOldPin("5678");
        changePinRequestDTO.setReEnterNewPin("5678");
        ChangePinResponseDTO changePinResponseDTO = changePinService.changePin(changePinRequestDTO);
        assertNotNull(changePinResponseDTO);
        assertEquals("New PIN and re-enter PIN cannot be blank.", changePinResponseDTO.getMessage());
    }

    @Test
    void changePinFailureWhenNewPinIsNotEqualToReEnterNewPin(){
        ChangePinRequestDTO changePinRequestDTO = new ChangePinRequestDTO();
        changePinRequestDTO.setUserId("user456");
        changePinRequestDTO.setOldPin("5678");
        changePinRequestDTO.setNewPin("5678");
        changePinRequestDTO.setReEnterNewPin("7853");
        ChangePinResponseDTO changePinResponseDTO = changePinService.changePin(changePinRequestDTO);
        assertNotNull(changePinResponseDTO);
        assertEquals("New PIN and Re-entered PIN do not match.", changePinResponseDTO.getMessage());
    }

    @Test
    void changePinFailureWhenUserIsNotFound(){
        ChangePinRequestDTO changePinRequestDTO = new ChangePinRequestDTO();
        changePinRequestDTO.setUserId("user456");
        changePinRequestDTO.setOldPin("5678");
        changePinRequestDTO.setNewPin("5678");
        changePinRequestDTO.setReEnterNewPin("5678");
        ApplUser applUser = new ApplUser();
        applUser.setPinNo("1234556");
        when(applUserRepository.findById(any())).thenReturn(Optional.empty());
        ChangePinResponseDTO changePinResponseDTO = changePinService.changePin(changePinRequestDTO);
        assertNotNull(changePinResponseDTO);
        assertEquals("User not found.", changePinResponseDTO.getMessage());
    }

    @Test
    void changePinFailureWhenOldPinIsIncorrect(){
        ChangePinRequestDTO changePinRequestDTO = new ChangePinRequestDTO();
        changePinRequestDTO.setUserId("user456");
        changePinRequestDTO.setOldPin("12345");
        changePinRequestDTO.setNewPin("5678");
        changePinRequestDTO.setReEnterNewPin("5678");
        ReflectionTestUtils.setField(changePinService, "encryptionKey", "7aa:qER[PP=00a0+");
        ApplUser applUser = new ApplUser();
        applUser.setPinNo("1234556");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ChangePinResponseDTO changePinResponseDTO = changePinService.changePin(changePinRequestDTO);
        assertNotNull(changePinResponseDTO);
        assertEquals("Old PIN is incorrect.", changePinResponseDTO.getMessage());
    }
}
