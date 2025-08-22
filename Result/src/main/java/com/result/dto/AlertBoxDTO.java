package com.result.dto;

import com.result.constant.Variables;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlertBoxDTO {
    private String code;
    private String message;
    private int orderBy;
    private String[] buttons;

    public AlertBoxDTO(String code,String message,int orderBy) {
        this.code = code;
        this.message = message;
        this.orderBy = orderBy;
        this.buttons = new String[]{Variables.OK };
    }
}
