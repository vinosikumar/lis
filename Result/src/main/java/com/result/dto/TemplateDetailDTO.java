package com.result.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemplateDetailDTO {

    @NotNull(message = "Template code is required")
    private String templateCode;
    private Integer templateSeq;
    private String templateDataItemCode;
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
    private boolean itemsSelected;
}
