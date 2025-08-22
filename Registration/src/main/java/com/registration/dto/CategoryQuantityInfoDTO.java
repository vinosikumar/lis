package com.registration.dto;

//import jakarta.validation.constraints.NegativeOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryQuantityInfoDTO {

    private Integer categoryQty;
    private Integer orderVol;

    public Integer getCategoryQty() {
        return categoryQty;
    }

    public Integer getOrderVol() {
        return orderVol;
    }

}