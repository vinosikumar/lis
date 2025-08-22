package com.patient.dto;

import jakarta.persistence.ColumnResult;
import jakarta.persistence.ConstructorResult;
import jakarta.persistence.SqlResultSetMapping;
import lombok.Data;


@SqlResultSetMapping(
    name = "GroupDetailsDTOMapping",
    classes = @ConstructorResult(
        targetClass = GroupDetailsDTO.class,
        columns = {
            @ColumnResult(name = "patSerGrpLength", type = Integer.class),
            @ColumnResult(name = "genPatIdYn", type = String.class),
            @ColumnResult(name = "prefixReqdYn", type = String.class),
            @ColumnResult(name = "patNoCtrl", type = String.class),
            @ColumnResult(name = "schemeId", type = String.class),
            @ColumnResult(name = "genPidUsingAltId1RuleYn", type = String.class),
            @ColumnResult(name = "pidUseAltId1OrSysGen", type = String.class),
            @ColumnResult(name = "yearPrefixReqdYn", type = String.class)
        }
    )
)
@Data
public class GroupDetailsDTO {

    private int patSerGrpLength;
    private String genPatIdYn;
    private String prefixReqdYn;
    private String patNoCtrl;
    private String schemeId;
    private String genPidUsingAltId1RuleYn;
    private String pidUseAltId1OrSysGen;
    private String yearPrefixReqdYn;


    public GroupDetailsDTO(int patSerGrpLength, String genPatIdYn, String prefixReqdYn, String patNoCtrl,
                           String schemeId, String genPidUsingAltId1RuleYn, String pidUseAltId1OrSysGen,
                           String yearPrefixReqdYn) {
        this.patSerGrpLength = patSerGrpLength;
        this.genPatIdYn = genPatIdYn;
        this.prefixReqdYn = prefixReqdYn;
        this.patNoCtrl = patNoCtrl;
        this.schemeId = schemeId;
        this.genPidUsingAltId1RuleYn = genPidUsingAltId1RuleYn;
        this.pidUseAltId1OrSysGen = pidUseAltId1OrSysGen;
        this.yearPrefixReqdYn = yearPrefixReqdYn;
    }

    public GroupDetailsDTO() {

    }
}
