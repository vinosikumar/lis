package com.result.enums;


import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum AllowedCallingForm {
    RLTRESAS, RLKUPATC, RLPATHLB, RLTRECRS,
    RLTRESBT, RLQRLINK, BDTUNTRS, BDTRSBAT;

    public static Set<String> getAllowedFormNames() {
        return Stream.of(values())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }
}

