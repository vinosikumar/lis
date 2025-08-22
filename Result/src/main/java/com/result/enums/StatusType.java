package com.result.enums;

public enum StatusType {
    T("TECH_STATUS"),
    D("DELTA_STATUS"),
    Q("QLTY_STATUS"),
    C("CMNT_STATUS"),
    S("RSLT_STATUS"),
    L("RULE_STATUS"),
    M("SPEC_RULE_STATUS"),
    A("PATH_STATUS");

    private final String columnName;

    StatusType(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnName() {
        return columnName;
    }
}
