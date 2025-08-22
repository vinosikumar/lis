package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SY_ACC_ENTITY")
public class SyAccEntity {
    @Id
    @Column(name = "ACC_ENTITY_ID")
    private String accEntityId;

    @Column(name = "ACC_ENTITY_CODE")
    private String accEntityCode;

    @Column(name = "ACC_ENTITY_NAME")
    private String accEntityName;

    @Column(name = "ACCOUNTING_NAME")
    private String accountingName;

    @Column(name = "LN1_ADD")
    private String ln1Add;

    @Column(name = "LN2_ADD")
    private String ln2Add;

    @Column(name = "LN3_ADD")
    private String ln3Add;

    @Column(name = "ZIP_CODE")
    private String zipCode;

    @Column(name = "TEL_NUM")
    private String telNum;

    @Column(name = "TLX_NUM")
    private String tlxNum;

    @Column(name = "FAX_NUM")
    private String faxNum;

    @Column(name = "HEAD_OF_COMPANY_NAME")
    private String headOfCompanyName;

    @Column(name = "HEAD_OF_COMPANY_DESIG")
    private String headOfCompanyDesig;

    @Column(name = "PRACTICE_NUM")
    private String practiceNum;

    @Column(name = "NUM_OF_ACC_PERIODS")
    private Integer numOfAccPeriods;

    @Column(name = "START_FISCAL_MONTH")
    private Integer startFiscalMonth;

    @Column(name = "DEPT_CODE_LNGTH")
    private Integer deptCodeLngth;

    @Column(name = "BASE_CURRENCY")
    private String baseCurrency;

    @Column(name = "BASE_CURRENCY_DEC")
    private String baseCurrencyDec;

    @Column(name = "NO_OF_DECIMAL")
    private Integer noOfDecimal;

    @Column(name = "ALIGNMENT_LOC_LANG")
    private String alignmentLocLang;

    @Column(name = "ACC_ENTITY_NAME_LOC_LANG")
    private String accEntityNameLocLang;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "FAX_INTERFACE_YN")
    private String faxInterfaceYn;

    @Column(name = "MAIL_INTERFACE_YN")
    private String mailInterfaceYn;
}
