package com.result.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemplateHeaderDTO {

    @NotNull(message = "Template code is required")
    @Size(max = 10, message = "Template code cannot exceed 10 characters")
    private String templateCode;

    @NotNull(message = "Template name is required")
    @Size(max = 30, message = "Template name cannot exceed 30 characters")
    private String templateName;

    private String effStatus;
    private String addedById;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
}
