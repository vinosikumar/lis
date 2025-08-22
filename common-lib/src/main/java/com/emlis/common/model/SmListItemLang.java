package com.emlis.common.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_LIST_ITEM_LANG_VW")
public class SmListItemLang {

    @Id
    @Column(name = "MODULE_ID", nullable = false)
    private String moduleId;

    @Column(name = "LIST_REF", nullable = false)
    private String listRef;

    @Column(name = "LIST_SRL_NO", nullable = false)
    private Integer listSrlNo;

    @Column(name = "LIST_ELMT_VALUE")
    private String listElmtValue;

    @Column(name = "LIST_ELMT_LABEL")
    private String listElmtLabel;

    @Column(name = "ITEM")
    private String item;

    @Column(name = "LANGUAGE_ID")
    private String languageId;
}
