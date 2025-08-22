package com.example.gateway.constant;

/**
 * Enum representing various function IDs used for role-based access control.
 * Each function ID corresponds to a specific user permission within the system.
 */
public enum FunctionID {
    RL_SPEC_REG,
    RL_SPEC_VERIFY,
    RL_RESULT_ENT_SPEC,
    RL_LAB_OPEN;

    public String getAuthority() {
        return this.name();
    }
}
