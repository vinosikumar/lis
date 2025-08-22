package com.first_review.enums;

public enum Sex {
    M("M"),
    F("F"),
    U("U");

    private final String value;

    Sex(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Sex fromValue(String value) {
        for (Sex sex : Sex.values()) {
            if (sex.getValue().equalsIgnoreCase(value)) {
                return sex;
            }
        }
        throw new IllegalArgumentException("Invalid sex input: " + value);
    }
}
