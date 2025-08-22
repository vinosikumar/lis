package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BtReflexBloodGroupTestDTO {

    private String bloodGroupTest;
    private String rhesusTest;
    private String antibodyTest;
    private String antibodyScrnTest;
    private String bloodTypingTestCode;

}
