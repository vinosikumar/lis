package com.first_review.enums;

import lombok.Getter;

@Getter
public enum YesOrNoValue {

    YES("Y"),
    NO("N");

    private final String value;

    YesOrNoValue(String value) {
        this.value = value;
    }

}
