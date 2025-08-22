package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RULE_SENSITIVITY_DTL")
public class RlRuleSensitivityDtl {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "RULE_CODE")
    private String ruleCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "ORGANISM_CODE")
    private String organismCode;

    @Column(name = "ANTIBIOTIC_GROUP_CODE")
    private String antibioticGroupCode;

    @Column(name = "ANTIBIOTIC_CODE")
    private String antibioticCode;

    @Column(name = "OPERATOR_1")
    private String operator1;

    @Column(name = "SENSITIVITY_INDR")
    private String sensitivityIndr;

    @Column(name = "OPERATOR_2")
    private String operator2;
}
