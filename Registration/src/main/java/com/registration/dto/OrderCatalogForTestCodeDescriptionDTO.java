package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCatalogForTestCodeDescriptionDTO {

    private Integer chkForDuplBehindPeriod;
    private String chkForDuplBehindUnit;
    private String chkForDuplBehindAction;
    private String deptOnly;
    private String bill;
}
