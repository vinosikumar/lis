package com.registration.dto;

import com.registration.enums.YesOrNoValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidationStatusDTO {
        private String categoryStatus;
        private String quantityStatus;
        private String dateStatus;

        public void setCategoryStatus(String status) {
            this.categoryStatus = status;
        }

        public void setQuantityStatus(String status) {
            this.quantityStatus = status;
        }

        public void setDateStatus(String status) {
            this.dateStatus = status;
        }

        public boolean isValid() {
            return YesOrNoValue.YES.getValue().equals(categoryStatus) &&
                   YesOrNoValue.YES.getValue().equals(quantityStatus) &&
                   YesOrNoValue.YES.getValue().equals(dateStatus);
        }
    }