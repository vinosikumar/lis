package com.user.service;

import com.user.dto.ChangePinRequestDTO;
import com.user.dto.ChangePinResponseDTO;

public interface ChangePinService {
    ChangePinResponseDTO changePin(ChangePinRequestDTO requestDTO);
}
