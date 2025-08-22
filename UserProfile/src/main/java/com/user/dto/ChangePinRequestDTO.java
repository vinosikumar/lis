package com.user.dto;

import lombok.Data;

@Data
public class ChangePinRequestDTO {
    private String userId;
    private String oldPin;
    private String newPin;
    private String reEnterNewPin;
}
