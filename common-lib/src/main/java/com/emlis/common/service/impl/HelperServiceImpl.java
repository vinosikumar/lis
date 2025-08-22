package com.emlis.common.service.impl;

import com.emlis.common.service.HelperService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
public class HelperServiceImpl implements HelperService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

/*
    @Override
    public String getMachineName() {
        String hostName = "";
        try {
            hostName = InetAddress.getLocalHost().getHostName();
            log.debug("Machine Name (Hostname): " + hostName);
        } catch (UnknownHostException e) {
            log.error("Error retrieving machine name: " + e.getMessage());
        }
        return hostName;
    }
*/

    @Override
    public String getCurrentDate() {
        log.debug("Getting Current Date");
        LocalDateTime dateTime = LocalDateTime.now();
        log.debug("Current DateTime: {}", dateTime);
        LocalDate currentDate = dateTime.toLocalDate();
        log.debug("Current Date: {}", currentDate);
        return currentDate.toString();
    }

    /**
     * Sorts a list of maps by:
     * 1. Year in ascending order.
     * 2. Full datetime in descending order.
     *
     * Assumes each map has exactly one entry where the value is a datetime string.
     */
    @Override
    public void sortByYearThenDateTimeDesc(List<Map<String, String>> resultList) {
            resultList.sort((a, b) -> {
                Map.Entry<String, String> entryA = a.entrySet().iterator().next();
                Map.Entry<String, String> entryB = b.entrySet().iterator().next();

                LocalDateTime dateA = LocalDateTime.parse(entryA.getValue(), FORMATTER);
                LocalDateTime dateB = LocalDateTime.parse(entryB.getValue(), FORMATTER);

                int yearCompare = Integer.compare(dateA.getYear(), dateB.getYear());
                if (yearCompare != 0) return yearCompare;

                return dateB.compareTo(dateA);
            });
    }

    /**
     * Safely parses a Long from a String.
     * @param value
     * @param defaultValue
     * @return
     */
    @Override
    public Long parseLongSafe(String value, Long defaultValue) {
        try {
            if(value == null) return defaultValue;
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Safely parses a Double from a String.
     * @param value
     * @param defaultValue
     * @return
     */
    @Override
    public Double parseDoubleSafe(String value, Double defaultValue) {
        try {
            if(value == null) return defaultValue;
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Safely parses an Integer from a String.
     * @param value
     * @param defaultValue
     * @return
     */
    @Override
    public Integer parseIntSafe(String value, Integer defaultValue) {
        try {
            if(value == null) return defaultValue;
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Safely retrieves an element from an array at the specified index.
     * @param array
     * @param index
     * @return
     * @param <T>
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getArrayIndexSafely(T[] array, int index) {
        if (array != null && index >= 0 && index < array.length) {
            return array[index];
        }
        return null; // or throw custom exception, or return default
    }

    /**
     * Validates that all provided String parameters are non-null and not empty after trimming.
     * Returns true if all are valid, false otherwise.
     */
    @Override
    public boolean areRequiredStringsPresent(String... params) {
        if (params == null) return false;

        for (String param : params) {
            if (param == null || param.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validates that all provided Object parameters are non-null.
     * Returns true if all are non-null, false otherwise.
     */
    public boolean areRequiredObjectsPresent(Object... params) {
        if (params == null) return false;

        for (Object param : params) {
            if (param == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Safely casts any object to its string representation.
     *
     * @param value the object to be converted to a string
     * @return the string representation of the object,
     *         or {@code null} if the object is {@code null}
     */
    @Override
    public String safeCastObjectToString(Object value) {
        return (value == null) ? null : String.valueOf(value);
    }

    /**
     * Safely casts an object to a {@code Double}. If the object cannot be parsed,
     * the specified default value is returned.
     *
     * @param value        the object to convert
     * @param defaultValue the default value to return if parsing fails
     * @return the parsed {@code Double} value or {@code defaultValue} if parsing fails
     */
    @Override
    public Double safeCastObjectToDouble(Object value, Double defaultValue) {
        return parseDoubleSafe(safeCastObjectToString(value), defaultValue);
    }

    /**
     * Safely casts an object to a {@code Long}. If the object cannot be parsed,
     * the specified default value is returned.
     *
     * @param value        the object to convert
     * @param defaultValue the default value to return if parsing fails
     * @return the parsed {@code Long} value or {@code defaultValue} if parsing fails
     */
    @Override
    public Long safeCastObjectToLong(Object value, Long defaultValue) {
        return parseLongSafe(safeCastObjectToString(value), defaultValue);
    }

    /**
     * Safely casts an object to an {@code Integer}. If the object cannot be parsed,
     * the specified default value is returned.
     *
     * @param value        the object to convert
     * @param defaultValue the default value to return if parsing fails
     * @return the parsed {@code Integer} value or {@code defaultValue} if parsing fails
     */
    @Override
    public Integer safeCastObjectToInt(Object value, Integer defaultValue) {
        return parseIntSafe(safeCastObjectToString(value), defaultValue);
    }

     /* Converts a string to a Long without using try-catch.
     * Returns null if input is null, empty, or not a valid number.
     */
    @Override
    public Long convertStringToLong(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        String trimmed = input.trim();
        // Optional: allow negative numbers by adjusting regex
        if (!trimmed.matches("^-?\\d+$")) {
            return null;
        }
        return Long.valueOf(trimmed);
    }
    
    /**
     * Checks whether the given list of strings contains any duplicate values.
     *
     * <p>This method iterates through the list and uses a {@link HashSet} to track
     * already seen elements. If any string is encountered more than once, the method
     * returns {@code true}. Otherwise, it returns {@code false}.</p>
     *
     * @param values the list of strings to check for duplicates; may be {@code null} or empty
     * @return {@code true} if a duplicate is found; {@code false} if the list is {@code null}, empty,
     *         or contains all unique values
     */
    @Override
    public boolean checkForDuplicatesInList(List<String> values) {
        if (values == null || values.isEmpty()) {
            return false; // No duplicates in a null or empty list
        }
        Set<String> seen = new HashSet<>();
        for (String str : values) {
            if (!seen.add(str)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Safely parses a BigDecimal from a String.
     * @param value         the string to parse
     * @param defaultValue  the fallback value if parsing fails
     * @return              the parsed BigDecimal or the default value
     */
    @Override
    public BigDecimal parseBigDecimalSafe(String value, BigDecimal defaultValue) {
        try {
            return value != null ? new BigDecimal(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

}
