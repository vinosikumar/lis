package com.facility.enums;

import lombok.Getter;

@Getter
public enum NdLocAccessType {

    AS("AS"),
    SS("SS");

    private final String value;

    NdLocAccessType(String value) {
        this.value = value;
    }

}
