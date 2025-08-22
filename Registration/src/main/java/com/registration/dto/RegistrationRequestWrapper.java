package com.registration.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegistrationRequestWrapper {
    private RequestHeaderDTO requestHeader;
    private RlRequestDetailDto rlRequestDetail;
    private String user;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private LocalDateTime currentTime;
}
