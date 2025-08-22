package com.result.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum OrderStatusTypeCode {
    A("93"),
    B("96"),
    C("99");

    private final String code;

    OrderStatusTypeCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    // Utility method to get all codes as a list
    public static List<String> getAllCodes() {
        return Arrays.stream(OrderStatusTypeCode.values())
                .map(OrderStatusTypeCode::getCode)
                .collect(Collectors.toList());
    }
}
