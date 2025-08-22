package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmListItemDto {
    private Integer listSrlNo;
    private String listElmtLabel;
    private String listElmtValue;
    private String listRef;
    private String blk;
    private String item;
}

