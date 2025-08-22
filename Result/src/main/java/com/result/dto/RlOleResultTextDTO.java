package com.result.dto;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlOleResultTextDTO {

    @NotBlank(message = "Operating Facility ID is required")
    private String operatingFacilityId;

    @NotNull(message = "Specimen number is required")
    private Long specimenNo;

    @NotBlank(message = "Patient ID is required")
    private String patientId;

    @NotBlank(message = "Group Test Code is required")
    private String groupTestCode;

    @NotBlank(message = "Test Code is required")
    private String testCode;

    @NotBlank(message = "Result Data HTML is required")
    private String resultDataHtml;

    @NotBlank(message = "Added By ID is required")
    private String addedById;

    @NotBlank(message = "Modified By ID is required")
    private String modifiedById;

    @NotNull(message = "Added Date is required")
    private Date addedDate;

    @NotNull(message = "Modified Date is required")
    private Date modifiedDate;

    @NotBlank(message = "Added At WS No is required")
    private String addedAtWsNo;

    @NotBlank(message = "Added Facility ID is required")
    private String addedFacilityId;

    @NotBlank(message = "Modified At WS No is required")
    private String modifiedAtWsNo;

    @NotBlank(message = "Modified Facility ID is required")
    private String modifiedFacilityId;

    private String resultDesc;

    private List<ResultTextDTO> resultTextDTOList;

}
