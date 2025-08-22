package com.result.utils;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

@UtilityClass
@Slf4j
public class DateUtils {

    public static  final String pattern = "dd/MM/yyyy";
    public static final String DATE_TIME_PATTERN = "dd-MM-yyyy HH:mm:ss";

    public String getCurrentDate() {
        log.debug("Getting Current Date");
        LocalDateTime dateTime = LocalDateTime.now();
        log.debug("Current DateTime: {}", dateTime);
        LocalDate currentDate = dateTime.toLocalDate();
        log.debug("Current Date: {}", currentDate);
        return currentDate.toString();
    }

    public  Integer getDayInYear(Date specRegdDateTime) {
        try {
            if (specRegdDateTime == null) return null;

            // Format to 'dd/MM/yyyy' if needed (to mimic Oracle logic)
            String formattedDate = formatDate(specRegdDateTime, pattern);

            // Parse again to strip time (optional)
            Date cleanDate = getSimpleDateFormat(pattern).parse(formattedDate);

            // Use Calendar to get day of year
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(cleanDate);

            return calendar.get(Calendar.DAY_OF_YEAR);

        } catch (Exception e) {
            // Equivalent to PL/SQL WHEN OTHERS THEN NULL
            return 0;
        }
    }

    public String formatDate(Date date, String formatter) {
        SimpleDateFormat sdf = getSimpleDateFormat(formatter);
         return  sdf.format(date);
    }

    public  LocalDateTime convertDateToLocalDateTime(Date date) {
        if (date == null) return null;

        return date.toInstant()
                .atZone(ZoneId.systemDefault()) // or specify your zone, e.g., ZoneId.of("UTC")
                .toLocalDateTime();
    }

    private SimpleDateFormat getSimpleDateFormat(String formatter) {
        return new SimpleDateFormat(formatter);
    }
}
