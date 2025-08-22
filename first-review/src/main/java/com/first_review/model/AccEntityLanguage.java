package com.first_review.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;
@Entity
@Data
@Table(name = "SY_ACC_ENTITY_LANG_VW")
public class AccEntityLanguage {

    @Id
    @Column(name = "ACC_ENTITY_ID", length = 2)
    private String accEntityId;

    @Column(name = "ACC_ENTITY_CODE", length = 2)
    private String accEntityCode;

    @Column(name = "LANGUAGE_ID", length = 2)
    private String languageId;

    @Column(name = "ACC_ENTITY_NAME", length = 100)
    private String accEntityName;

    @Column(name = "ACCOUNTING_NAME", length = 30)
    private String accountingName;

    @Column(name = "LN1_ADD", length = 30)
    private String ln1Add;

    @Column(name = "LN2_ADD", length = 30)
    private String ln2Add;

    @Column(name = "LN3_ADD", length = 30)
    private String ln3Add;

    @Column(name = "ZIP_CODE", length = 8)
    private String zipCode;

    @Column(name = "TEL_NUM", length = 20)
    private String telNum;

    @Column(name = "TLX_NUM", length = 20)
    private String tlxNum;

    @Column(name = "FAX_NUM", length = 20)
    private String faxNum;

    @Column(name = "HEAD_OF_COMPANY_NAME", length = 30)
    private String headOfCompanyName;

    @Column(name = "HEAD_OF_COMPANY_DESIG", length = 30)
    private String headOfCompanyDesig;

    @Column(name = "PRACTICE_NUM", length = 15)
    private String practiceNum;

    @Column(name = "NUM_OF_ACC_PERIODS")
    private Integer numOfAccPeriods;

    @Column(name = "START_FISCAL_MONTH")
    private Integer startFiscalMonth;

    @Column(name = "DEPT_CODE_LNGTH")
    private Integer deptCodeLngth;

    @Column(name = "BASE_CURRENCY")
    private String baseCurrency;

    @Column(name = "BASE_CURRENCY_DEC", length = 6)
    private String baseCurrencyDec;

    @Column(name = "NO_OF_DECIMAL")
    private Integer noOfDecimal;

    @Column(name = "ALIGNMENT_LOC_LANG", length = 1)
    private String alignmentLocLang;

    @Column(name = "ACC_ENTITY_NAME_LOC_LANG", length = 100)
    private String accEntityNameLocLang;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "FAX_INTERFACE_YN", length = 1)
    private String faxInterfaceYn;

    @Column(name = "MAIL_INTERFACE_YN", length = 1)
    private String mailInterfaceYn;

}

