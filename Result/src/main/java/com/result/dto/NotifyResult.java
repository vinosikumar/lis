package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotifyResult {
    private String dupFound;
    private String notifyTo;
    private String notifyBy;
    private LocalDateTime notifyDate;
    private String dateNull;
    private String dateGrt;
    private String notifyNull;

}