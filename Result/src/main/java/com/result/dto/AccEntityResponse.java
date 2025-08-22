package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccEntityResponse {

    private String status;
    private String entityId;
    private String entityName;
    private String telNum;
    private String faxNum;


}

