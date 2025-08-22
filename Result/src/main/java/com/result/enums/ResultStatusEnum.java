package com.result.enums;

import lombok.Getter;

@Getter
public enum ResultStatusEnum {
    PENDING("P"),
    REVIEWED("R"),
    ABNORMAL("A");

    private final String value;

    ResultStatusEnum(String value) {
        this.value = value;
    }

    public static ResultStatusEnum fromValue(String value) {
        for (ResultStatusEnum status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown result status: " + value);
    }
}
