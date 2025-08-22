package com.user.controller;

import com.user.dto.ChangePasswordRequestDto;
import com.user.dto.ChangePinRequestDTO;
import com.user.dto.ChangePinResponseDTO;
import com.user.service.ChangepasswordService;
import com.user.service.ChangePinService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for handling both password and PIN change operations.
 */
@RestController
@RequestMapping("/api/security")
public class ChangeSecurityController {

    private final ChangepasswordService changepasswordService;
    private final ChangePinService changePinService;

    /**
     * Constructor for ChangeSecurityController.
     *
     * @param changepasswordService The service that handles password change logic.
     * @param changePinService The service that handles PIN change logic.
     */
    @Autowired
    public ChangeSecurityController(ChangepasswordService changepasswordService, ChangePinService changePinService) {
        this.changepasswordService = changepasswordService;
        this.changePinService = changePinService;
    }

    /**
     * Endpoint to change a user's password.
     *
     * @param requestDto The request body containing the old password, new password, and user ID.
     * @param token The authorization token from the request header.
     * @return ResponseEntity containing the result of the password change operation.
     */
    @PutMapping("/password/change")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestBody ChangePasswordRequestDto requestDto, 
            @RequestHeader("Authorization") String token) {
        
        return changepasswordService.changePassword(requestDto, token);
    }

    /**
     * Endpoint to change a user's PIN.
     *
     * @param requestDTO The request body containing the necessary information to change the PIN.
     * @return A response DTO containing the result of the PIN change operation.
     */
    @PutMapping("/pin/change")
    public ChangePinResponseDTO changePin(@RequestBody ChangePinRequestDTO requestDTO) {
        return changePinService.changePin(requestDTO);
    }
}
