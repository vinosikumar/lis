package com.result.enums;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum ExitForms {
    RLIOSWRG, RLIOSWRK, RLIOSOVD, RLIDSBRD,
    RLTRESAS, RLPATHLB, RLTRESBT, RLQRLINK,
    BDTUNTRS, BDTRSBAT, RLKUPATC;

    public static Set<String> getExitFormNames() {
        return Stream.of(values())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }
}
