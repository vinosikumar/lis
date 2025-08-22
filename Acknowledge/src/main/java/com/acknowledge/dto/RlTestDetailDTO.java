package com.acknowledge.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class RlTestDetailDTO {

    private String testCode;
    private String promptResultYn;
    private String resultNameText;
    private String errorWarningFlag;
}
