package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotifyRecord {
    private String userId;
    private String applUserId;
    private String shortDesc;
    private String resultNotifyCode;
    private String notifyText;
    private LocalDateTime notifyDateTime;
    private String sectionCode;
}