package com.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.user.dto.ChangePasswordRequestDto;
import com.user.dto.ChangePinRequestDTO;
import com.user.dto.ChangePinResponseDTO;
import com.user.service.ChangePinService;
import com.user.service.ChangepasswordService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChangeSecurityController.class)
class ChangeSecurityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChangepasswordService changepasswordService;

    @MockBean
    private ChangePinService changePinService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testChangePassword_shouldReturnSuccessResponse() throws Exception {
        ChangePasswordRequestDto requestDto = new ChangePasswordRequestDto();
        requestDto.setUserId("user1");
        requestDto.setOldPassword("old123");
        requestDto.setNewPassword("new123");

        Map<String, String> responseMap = Map.of("message", "Password changed successfully");
        ResponseEntity<Map<String, String>> responseEntity = new ResponseEntity<>(responseMap, HttpStatus.OK);

        Mockito.when(changepasswordService.changePassword(any(ChangePasswordRequestDto.class), eq("Bearer token123")))
                .thenReturn(responseEntity);

        mockMvc.perform(put("/api/security/password/change")
                        .header("Authorization", "Bearer token123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));
    }

    @Test
    void testChangePin_shouldReturnSuccessResponse() throws Exception {
        ChangePinRequestDTO requestDTO = new ChangePinRequestDTO();
        requestDTO.setUserId("user1");
        requestDTO.setOldPin("1234");
        requestDTO.setNewPin("5678");

        ChangePinResponseDTO responseDTO = new ChangePinResponseDTO();
        responseDTO.setMessage("PIN changed successfully");

        Mockito.when(changePinService.changePin(any(ChangePinRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/security/pin/change")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("PIN changed successfully"));
    }
}
