package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PopulateInterfacedRecsResponseDTO {
    private String errCode;
    private String sysMessageId;
    private String errorText;
}
