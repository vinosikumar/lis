package com.emlis.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TurnAroundTimeDTO {

    private Integer statWarnTurnAroundTime;
    private String statWarnTurnAroundType;
    private Integer urgeWarnTurnAroundTime;
    private String urgeWarnTurnAroundType;
    private Integer routWarnTurnAroundTime;
    private String routWarnTurnAroundType;
    private Integer statTurnAroundTime;
    private String statTurnAroundType;
    private Integer urgentTurnAroundTime;
    private String urgentTurnAroundType;
    private Integer routineTurnAroundTime;
    private String routineTurnAroundType;

}