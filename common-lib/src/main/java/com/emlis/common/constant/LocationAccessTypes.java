package com.emlis.common.constant;

import lombok.Getter;

@Getter
public enum LocationAccessTypes {
    SA("SA"),
    SS("SS"),
    AA("AA");

    private final String value;

    LocationAccessTypes(String value) {
        this.value = value;
    }

}