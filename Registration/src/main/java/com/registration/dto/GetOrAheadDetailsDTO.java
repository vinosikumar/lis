package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetOrAheadDetailsDTO {

    private String orderCatalogCode;
    private String chkForDupl;
    private String chkForDuplStatus;
    private String chkForDuplBehindAction;
    private String chkForDuplBehindUnit;
    private Integer chkForDuplBehindPeriod;
    private String chkForDuplAheadAction;
    private String chkForDuplAheadUnit;
    private Integer chkForDuplAheadPeriod;

}
