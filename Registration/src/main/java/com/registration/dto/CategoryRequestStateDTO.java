package com.registration.dto;

import com.registration.enums.YesOrNoValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryRequestStateDTO {
    private String codeYn = YesOrNoValue.NO.getValue();
    private String qtyYn = YesOrNoValue.NO.getValue();
    private String dateYn = YesOrNoValue.NO.getValue();
    private String remarksYn = YesOrNoValue.NO.getValue();
    private String categoryCode;
    private Integer categoryQty;
    private Date categoryDate;
    private String remarks;

    public void setCategoryRequest(String value) {
        this.codeYn = YesOrNoValue.YES.getValue();
        this.categoryCode = value;
        this.categoryQty = 0;
    }

    public void setCategoryQuantity(Integer value) {
        this.qtyYn = YesOrNoValue.YES.getValue();
        this.categoryQty = value;
    }

    public void setCategoryDate(Date value) {
        this.dateYn = YesOrNoValue.YES.getValue();
        this.categoryDate = value;
    }

    public void setRemarks(String value) {
        this.remarksYn = YesOrNoValue.YES.getValue();
        this.remarks = value;
    }

    public boolean isComplete() {
        return YesOrNoValue.YES.getValue().equals(codeYn) &&
                YesOrNoValue.YES.getValue().equals(qtyYn) &&
                YesOrNoValue.YES.getValue().equals(dateYn) &&
                YesOrNoValue.YES.getValue().equals(remarksYn);
    }

    public void reset() {
        this.codeYn = YesOrNoValue.NO.getValue();
        this.qtyYn = YesOrNoValue.NO.getValue();
        this.dateYn = YesOrNoValue.NO.getValue();
        this.remarksYn = YesOrNoValue.NO.getValue();
    }


} 