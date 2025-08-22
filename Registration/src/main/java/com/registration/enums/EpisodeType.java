package com.registration.enums;

import lombok.Getter;

@Getter
public enum EpisodeType {

    I("I"), // Inpatient
    O("O"), // Outpatient
    H("H"),
    R("R"),
    E("E");

    private final String value;

    EpisodeType(String value) {
        this.value = value;
    }

}
