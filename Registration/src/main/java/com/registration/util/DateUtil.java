package com.registration.util;

import lombok.extern.slf4j.Slf4j;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import org.springframework.http.HttpStatus;

import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;

/**
 * Utility class for handling date operations across the application.
 * Provides methods for date conversion, formatting, and comparison.
 * All methods are thread-safe and use UTC timezone by default unless specified
 * otherwise.
 */
@Slf4j
public class DateUtil {

    private static final String DEFAULT_DATE_FORMAT = "dd/MM/yyyy";
    private static final String DEFAULT_DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm";
    private static final String ISO_DATE_TIME_SIMPLE = "yyyy-MM-dd'T'HH:mm";
    private static final String ISO_DATE_TIME_WITH_SECONDS = "yyyy-MM-dd'T'HH:mm:ss";
    private static final TimeZone UTC_TIMEZONE = TimeZone.getTimeZone("UTC");
    private static final ZoneId UTC_ZONE_ID = ZoneId.of("UTC");

    private DateUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Parses a date string in various ISO formats and compares it with current UTC
     * time.
     *
     * @param dateStr The date string in ISO format (supports multiple formats)
     * @return The difference in minutes between the parsed date and current UTC
     *         time
     * @throws BusinessException if parsing fails
     */
    public static long compareWithCurrentUtc(String dateStr) {
        try {
            // Parse the input date string to ZonedDateTime in UTC
            ZonedDateTime inputUtc = parseToZonedDateTime(dateStr);

            // Get current UTC time
            ZonedDateTime currentUtc = ZonedDateTime.now(UTC_ZONE_ID);

            // Calculate difference in minutes
            return ChronoUnit.MINUTES.between(currentUtc, inputUtc);

        } catch (Exception e) {
            log.error("Error parsing date string: {}", dateStr, e);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    "Invalid date format. Expected format: ISO date-time format");
        }
    }

    /**
     * Parses a string date in various ISO formats to a ZonedDateTime in UTC.
     *
     * @param dateStr The date string to parse
     * @return ZonedDateTime object in UTC timezone
     * @throws DateTimeParseException if parsing fails
     */
    public static ZonedDateTime parseToZonedDateTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }

        try {
            // Handle format: 2025-03-26T00:50
            if (dateStr.length() == 16 && dateStr.charAt(10) == 'T') {
                LocalDateTime localDateTime = LocalDateTime.parse(dateStr,
                        DateTimeFormatter.ofPattern(ISO_DATE_TIME_SIMPLE));
                return localDateTime.atZone(ZoneId.systemDefault()).withZoneSameInstant(UTC_ZONE_ID);
            }

            // Handle format: 2025-03-26T00:50:13
            else if (dateStr.length() == 19 && dateStr.charAt(10) == 'T') {
                LocalDateTime localDateTime = LocalDateTime.parse(dateStr,
                        DateTimeFormatter.ofPattern(ISO_DATE_TIME_WITH_SECONDS));
                return localDateTime.atZone(ZoneId.systemDefault()).withZoneSameInstant(UTC_ZONE_ID);
            }

            // Handle format: 2025-03-25T19:20:13.963Z
            else if (dateStr.endsWith("Z")) {
                // This format already has timezone information (UTC/Z)
                DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
                OffsetDateTime offsetDateTime = OffsetDateTime.parse(dateStr);
                return offsetDateTime.atZoneSameInstant(UTC_ZONE_ID);
            }

            // Try to parse with default ISO formatter as fallback
            else {
                return ZonedDateTime.parse(dateStr);
            }
        } catch (DateTimeParseException e) {
            log.error("Failed to parse date: {}", dateStr, e);
            throw e;
        }
    }

    /**
     * Converts a ZonedDateTime to Date object
     * 
     * @param zonedDateTime The ZonedDateTime to convert
     * @return Date object
     */
    public static Date toDate(ZonedDateTime zonedDateTime) {
        if (zonedDateTime == null) {
            return null;
        }
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * Parses a string date in various ISO formats to a Date object in UTC.
     *
     * @param dateStr The date string to parse
     * @return Date object in UTC timezone
     */
    public static Date parseToDate(String dateStr) {
        try {
            ZonedDateTime zonedDateTime = parseToZonedDateTime(dateStr);
            return Date.from(zonedDateTime.toInstant());
        } catch (Exception e) {
            log.error("Error parsing date string: {}", dateStr, e);
            return null;
        }
    }

    /**
     * Checks if first date is before second date
     * 
     * @param date1Str First date string in ISO format
     * @param date2Str Second date string in ISO format
     * @return true if first date is before second date
     */
    public static boolean isBefore(String date1Str, String date2Str) {
        try {
            ZonedDateTime date1 = parseToZonedDateTime(date1Str);
            ZonedDateTime date2 = parseToZonedDateTime(date2Str);
            return date1.isBefore(date2);
        } catch (Exception e) {
            log.error("Error comparing dates: {} and {}", date1Str, date2Str, e);
            return false;
        }
    }

    /**
     * Adds specified amount of time to a date
     * 
     * @param dateStr The date string in ISO format
     * @param amount  The amount to add
     * @param unit    The ChronoUnit (e.g., ChronoUnit.DAYS, ChronoUnit.HOURS)
     * @return The new date string in same format as input
     */
    public static String addTime(String dateStr, long amount, ChronoUnit unit) {
        try {
            ZonedDateTime dateTime = parseToZonedDateTime(dateStr);
            ZonedDateTime newDateTime = dateTime.plus(amount, unit);

            // Determine which format to use for output (match input format)
            if (dateStr.length() == 16 && dateStr.charAt(10) == 'T') {
                return newDateTime.format(DateTimeFormatter.ofPattern(ISO_DATE_TIME_SIMPLE));
            } else if (dateStr.length() == 19 && dateStr.charAt(10) == 'T') {
                return newDateTime.format(DateTimeFormatter.ofPattern(ISO_DATE_TIME_WITH_SECONDS));
            } else if (dateStr.endsWith("Z")) {
                return newDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            } else {
                return newDateTime.toString();
            }
        } catch (Exception e) {
            log.error("Error adding time to date: {}", dateStr, e);
            return dateStr;
        }
    }

    /**
     * Checks if a date is between two other dates (inclusive)
     * 
     * @param dateToCheckStr The date to check in ISO format
     * @param startDateStr   The start date in ISO format
     * @param endDateStr     The end date in ISO format
     * @return true if dateToCheck is between startDate and endDate (inclusive)
     */
    public static boolean isDateBetween(String dateToCheckStr, String startDateStr, String endDateStr) {
        try {
            ZonedDateTime dateToCheck = parseToZonedDateTime(dateToCheckStr);
            ZonedDateTime startDate = parseToZonedDateTime(startDateStr);
            ZonedDateTime endDate = parseToZonedDateTime(endDateStr);

            return !dateToCheck.isBefore(startDate) && !dateToCheck.isAfter(endDate);
        } catch (Exception e) {
            log.error("Error checking if date is between: {}, start: {}, end: {}",
                    dateToCheckStr, startDateStr, endDateStr, e);
            return false;
        }
    }

    /**
     * Converts a date string to a formatted date based on the specified locale.
     *
     * @param dateStr The input date string in ISO format (yyyy-MM-dd HH:mm:ss.S)
     * @param locale  The locale code (e.g., "th" for Thai, default is UTC if not
     *                specified)
     * @return Formatted date string according to the locale
     */
    public static String convertToLocaleDate(String dateStr, String locale) {
        if (dateStr == null) {
            log.warn("Input date string is null");
            return null;
        }

        try {
            ZonedDateTime zonedDateTime = parseToZonedDateTime(dateStr);

            SimpleDateFormat outputFormat;
            if ("th".equalsIgnoreCase(locale)) {
                outputFormat = new SimpleDateFormat(DEFAULT_DATE_TIME_FORMAT, new Locale("th", "TH"));
            } else {
                outputFormat = new SimpleDateFormat(DEFAULT_DATE_TIME_FORMAT);
                outputFormat.setTimeZone(UTC_TIMEZONE);
            }

            return outputFormat.format(Date.from(zonedDateTime.toInstant()));
        } catch (Exception e) {
            log.error("Error converting date: {} to locale: {}", dateStr, locale, e);
            return ErrorCodes.ERROR_009150;
        }
    }

    /**
     * Formats a Date object to a string using the specified format and locale.
     *
     * @param date   The date to format
     * @param format The desired output format (null for default format)
     * @param locale The desired locale (null for default UTC)
     * @return Formatted date string
     */
    public static String formatDate(Date date, String format, String locale) {
        if (date == null) {
            return null;
        }

        String dateFormat = format != null ? format : DEFAULT_DATE_FORMAT;
        SimpleDateFormat formatter;

        if ("th".equalsIgnoreCase(locale)) {
            formatter = new SimpleDateFormat(dateFormat, new Locale("th", "TH"));
        } else {
            formatter = new SimpleDateFormat(dateFormat);
            formatter.setTimeZone(UTC_TIMEZONE);
        }

        return formatter.format(date);
    }

    /**
     * Parses a date string to a Date object using the specified format.
     *
     * @param dateStr The date string to parse
     * @param format  The format of the input date string (null for default format)
     * @return Parsed Date object
     */
    public static Date parseDate(String dateStr, String format) {
        if (dateStr == null) {
            return null;
        }

        try {
            SimpleDateFormat parser = new SimpleDateFormat(format != null ? format : DEFAULT_DATE_FORMAT);
            parser.setTimeZone(UTC_TIMEZONE);
            return parser.parse(dateStr);
        } catch (ParseException e) {
            log.error("Error parsing date: {} with format: {}", dateStr, format, e);
            return null;
        }
    }

    /**
     * Compares two dates and returns the difference in days.
     *
     * @param date1 First date
     * @param date2 Second date
     * @return Number of days between dates (positive if date1 is after date2)
     */
    public static long getDaysBetween(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return 0;
        }

        LocalDate localDate1 = date1.toInstant().atZone(UTC_ZONE_ID).toLocalDate();
        LocalDate localDate2 = date2.toInstant().atZone(UTC_ZONE_ID).toLocalDate();

        return localDate1.toEpochDay() - localDate2.toEpochDay();
    }

    /**
     * Compares two date strings and returns the difference in specified unit.
     *
     * @param date1Str First date string in ISO format
     * @param date2Str Second date string in ISO format
     * @param unit     ChronoUnit to measure difference in (e.g., ChronoUnit.DAYS)
     * @return Difference in specified unit (positive if date1 is after date2)
     */
    public static long getTimeBetween(String date1Str, String date2Str, ChronoUnit unit) {
        try {
            ZonedDateTime date1 = parseToZonedDateTime(date1Str);
            ZonedDateTime date2 = parseToZonedDateTime(date2Str);
            return unit.between(date2, date1);
        } catch (Exception e) {
            log.error("Error calculating time between dates: {} and {}", date1Str, date2Str, e);
            return 0;
        }
    }

    /**
     * Checks if a date is between two other dates (inclusive).
     *
     * @param dateToCheck The date to check
     * @param startDate   The start date
     * @param endDate     The end date
     * @return true if dateToCheck is between startDate and endDate (inclusive)
     */
    public static boolean isDateBetween(Date dateToCheck, Date startDate, Date endDate) {
        if (dateToCheck == null || startDate == null || endDate == null) {
            return false;
        }

        return !dateToCheck.before(startDate) && !dateToCheck.after(endDate);
    }

    /**
     * Converts a LocalDateTime to a formatted string.
     *
     * @param localDateTime The LocalDateTime to convert
     * @param format        The desired output format (null for default format)
     * @return Formatted date string
     */
    public static String formatLocalDateTime(LocalDateTime localDateTime, String format) {
        if (localDateTime == null) {
            return null;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format != null ? format : DEFAULT_DATE_TIME_FORMAT);
        return localDateTime.format(formatter);
    }

    /**
     * Gets the current date-time in UTC.
     *
     * @return Current UTC DateTime
     */
    public static Date getCurrentUtcDateTime() {
        return Date.from(LocalDateTime.now(UTC_ZONE_ID).atZone(UTC_ZONE_ID).toInstant());
    }

    /**
     * Gets the current date-time in UTC as ZonedDateTime.
     *
     * @return Current UTC ZonedDateTime
     */
    public static ZonedDateTime getCurrentUtcZonedDateTime() {
        return ZonedDateTime.now(UTC_ZONE_ID);
    }

    /**
     * Gets the current date-time in UTC as ISO string.
     *
     * @param includeMillisAndZ Whether to include milliseconds and Z timezone
     *                          marker
     * @return Current UTC time as string
     */
    public static String getCurrentUtcTimeAsString(boolean includeMillisAndZ) {
        ZonedDateTime now = ZonedDateTime.now(UTC_ZONE_ID);
        if (includeMillisAndZ) {
            return now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } else {
            return now.format(DateTimeFormatter.ofPattern(ISO_DATE_TIME_WITH_SECONDS));
        }
    }

    /**
     * Adds or subtracts days from a given date.
     *
     * @param date The base date
     * @param days Number of days to add (negative to subtract)
     * @return New date with days added/subtracted
     */
    public static Date addDays(Date date, int days) {
        if (date == null) {
            return null;
        }

        LocalDateTime localDateTime = date.toInstant()
                .atZone(UTC_ZONE_ID)
                .toLocalDateTime()
                .plusDays(days);

        return Date.from(localDateTime.atZone(UTC_ZONE_ID).toInstant());
    }

    /**
     * Converts a Date object to UTC timezone.
     *
     * @param date The Date object to convert
     * @return Date object in UTC timezone, or null if input is null
     */
    public static Date convertToUtc(Date date) {
        if (date == null) {
            return null;
        }

        // Convert the date to UTC timezone using ZoneId
        LocalDateTime localDateTime = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
                
        // Create new date in UTC timezone
        return Date.from(localDateTime.atZone(UTC_ZONE_ID).toInstant());
    }
}