package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemplateCreationRequestDTO {
    private TemplateHeaderDTO header;
    private List<TemplateDetailDTO> details;
}
