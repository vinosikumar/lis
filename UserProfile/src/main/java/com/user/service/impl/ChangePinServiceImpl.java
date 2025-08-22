package com.user.service.impl;

import com.user.config.PasswordEncryptionAndDecryption;
import com.user.dto.ChangePinRequestDTO;
import com.user.dto.ChangePinResponseDTO;
import com.user.model.ApplUser;
import com.user.repository.ApplUserRepository;
import com.user.service.ChangePinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangePinServiceImpl implements ChangePinService {

    @Value("${decrypt.key}")
    private String encryptionKey;

    private final ApplUserRepository applUserRepository;

    /**
     * Changes the PIN for a given user after verifying the old PIN and ensuring the new PINs match.
     *
     * @param requestDTO the request object containing userId, old PIN, new PIN, and re-entered new PIN
     * @return ChangePinResponseDTO containing the result of the PIN change operation
     */
    @Override
    public ChangePinResponseDTO changePin(ChangePinRequestDTO requestDTO) {
        String userId = requestDTO.getUserId().toUpperCase();
        ChangePinResponseDTO response = new ChangePinResponseDTO();

        log.info("Starting PIN change process for userId: {}", userId);

        // Validate old PIN
        if (requestDTO.getOldPin() == null || requestDTO.getOldPin().isEmpty()) {
            log.warn("Old PIN is blank for userId: {}", userId);
            response.setMessage("Old PIN cannot be blank.");
            return response;
        }

        // Validate new PIN and re-enter PIN
        if (requestDTO.getNewPin() == null || requestDTO.getReEnterNewPin() == null) {
            log.warn("New PIN or Re-enter PIN is blank for userId: {}", userId);
            response.setMessage("New PIN and re-enter PIN cannot be blank.");
            return response;
        }

        // Check if new PIN and re-entered PIN match
        if (!requestDTO.getNewPin().equals(requestDTO.getReEnterNewPin())) {
            log.warn("New PIN and Re-enter PIN do not match for userId: {}", userId);
            response.setMessage("New PIN and Re-entered PIN do not match.");
            return response;
        }

        // Retrieve user from repository
        log.info("Retrieving user details for userId: {}", userId);
        ApplUser user = applUserRepository.findById(userId).orElse(null);
        if (user == null) {
            log.error("User not found for userId: {}", userId);
            response.setMessage("User not found.");
            return response;
        }

        // Decrypt current PIN and compare with old PIN
        log.info("Validating old PIN for userId: {}", userId);
        String currentPin = PasswordEncryptionAndDecryption.decrypt(user.getPinNo(), encryptionKey);
        if (!requestDTO.getOldPin().equals(currentPin)) {
            log.warn("Old PIN is incorrect for userId: {}", userId);
            response.setMessage("Old PIN is incorrect.");
            return response;
        }

        // Encrypt new PIN and save to repository
        log.info("Encrypting and updating new PIN for userId: {}", userId);
        user.setPinNo(PasswordEncryptionAndDecryption.encrypt(requestDTO.getNewPin()));
        applUserRepository.save(user);

        log.info("PIN changed successfully for userId: {}", userId);
        response.setMessage("PIN changed successfully.");
        return response;
    }
}


