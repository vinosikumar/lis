package com.result.enums;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum AllowedForm {
    RLTRESAS, RLKUPATC, RLPATHLB, RLTRESBT, RLQRLINK, BDTUNTRS, BDTRSBAT, RLIDSBRD;

    public static Set<String> getAllFormNames() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }
}

