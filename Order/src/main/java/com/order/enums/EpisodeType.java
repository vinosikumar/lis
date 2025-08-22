package com.order.enums;

public enum EpisodeType {
    INPATIENT("IP", "Inpatient"),
    OUTPATIENT_OP("OP", "Outpatient"),
    OUTPATIENT_EM("EM", "Outpatient"),
    OUTPATIENT_DC("DC", "Outpatient"),
    REFERRAL("XT", "Referral");

    private final String code;
    private final String description;

    EpisodeType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static String getDescriptionByCode(String code) {
        for (EpisodeType type : values()) {
            if (type.code.equals(code)) {
                return type.description;
            }
        }
        return "OutPatient";
    }
}

