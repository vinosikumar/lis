package com.registration.enums;

import java.util.EnumSet;

public enum ValidForm {
    RLTVEREQ, RLTTECRV, RLTABNRV, RLTNORRV, RLTDIFRS, RLTRESVL, RLISPCMN,
    RLIWDENQ, RLTWKRST, RLTRTRS, RLTMLRIA, RLISPUSM, RLIDSBRD, BTTREQXM, RLBVEREQ;

    public static boolean isValid(String form) {
        if (form == null) {
            return false;
        }
        try {
            return EnumSet.allOf(ValidForm.class).contains(ValidForm.valueOf(form.toUpperCase()));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}

