package com.result.enums;

public enum TestStatusEnum {
    REFERRED_OUT("REFERREDOUT_VA"),
    INHIBIT_YN("INHIBIT_YN_VA"),
    ESSENTIAL("ESSENTIAL_VA"),
    COMPLETED("VB_RESULTED"),
    GROUPTESTCODE("VB_ABNORMAL"),
    ABNORMALTEST("VB_ABNORMAL_TEST");

    private final String value;

    TestStatusEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}

