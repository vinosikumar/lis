package com.result.utils;

import com.result.constant.Variables;
import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

@UtilityClass
public class NumericResultPrefixEvaluator {

    public Double calcNumericResultBasedOnPrefix(Double numericResult, String numericPrefix) {
        Double calculatedNumericResult = numericResult;
        if(numericResult!=null && StringUtils.hasText(numericPrefix)) {
           if(Variables.GREATER_THAN.equals(numericPrefix)) {
               calculatedNumericResult++;
           }
           if(Variables.LESS_THAN.equals(numericPrefix)) {
               calculatedNumericResult--;
           }
        }
        return calculatedNumericResult;
    }
}
