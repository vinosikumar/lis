package com.emlis.common.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface HelperService {

   // String getMachineName();

    String getCurrentDate();

    void sortByYearThenDateTimeDesc(List<Map<String, String>> resultList);

    Long parseLongSafe(String value, Long defaultValue);

    Integer parseIntSafe(String value, Integer defaultValue);

    <T> T getArrayIndexSafely(T[] array, int index);

    Double parseDoubleSafe(String value, Double defaultValue);

    boolean areRequiredStringsPresent(String... params);

    String safeCastObjectToString(Object value);

    Double safeCastObjectToDouble(Object value, Double defaultValue);

    Long safeCastObjectToLong(Object value, Long defaultValue);

    Integer safeCastObjectToInt(Object value, Integer defaultValue);
  
    Long convertStringToLong(String input);

    boolean checkForDuplicatesInList(List<String> values);

    BigDecimal parseBigDecimalSafe(String value, BigDecimal defaultValue);

}
