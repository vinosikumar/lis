package com.patient.constant;

public enum EpisodeType {
    INPATIENT("I"),
    OUTPATIENT("O"),
    EXTERNAL_PATIENT("R"),
    REFERRAL_PATIENT("H");

    private final String code;

    EpisodeType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static EpisodeType fromCode(String code) {
        for (EpisodeType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown EpisodeType code: " + code);
    }
}

