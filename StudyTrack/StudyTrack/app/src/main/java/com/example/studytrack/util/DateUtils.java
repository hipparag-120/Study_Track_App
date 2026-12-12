package com.example.studytrack.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Keeps date formatting and comparison logic in one place. Dates in SQLite use
 * yyyy-MM-dd so they can be sorted and compared safely as text values.
 */
public final class DateUtils {
    private static final String STORAGE_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_PATTERN = "dd MMM yyyy";

    private DateUtils() {
        // Utility class.
    }

    public static String todayForStorage() {
        return storageFormatter().format(new Date());
    }

    public static String toStorageDate(int year, int monthZeroBased, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, monthZeroBased, dayOfMonth, 0, 0, 0);
        return storageFormatter().format(calendar.getTime());
    }

    public static String toDisplayDate(String storageDate) {
        Date date = parseStorageDate(storageDate);
        return date == null ? storageDate : displayFormatter().format(date);
    }

    public static boolean isOverdue(String storageDate) {
        Date dueDate = parseStorageDate(storageDate);
        if (dueDate == null) {
            return false;
        }

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        return dueDate.before(today.getTime());
    }

    public static boolean isToday(String storageDate) {
        return todayForStorage().equals(storageDate);
    }

    public static Calendar calendarFromStorageDate(String storageDate) {
        Date date = parseStorageDate(storageDate);
        Calendar calendar = Calendar.getInstance();
        if (date != null) {
            calendar.setTime(date);
        }
        return calendar;
    }

    private static Date parseStorageDate(String storageDate) {
        try {
            SimpleDateFormat format = storageFormatter();
            format.setLenient(false);
            return format.parse(storageDate);
        } catch (ParseException | NullPointerException exception) {
            return null;
        }
    }

    private static SimpleDateFormat storageFormatter() {
        return new SimpleDateFormat(STORAGE_PATTERN, Locale.US);
    }

    private static SimpleDateFormat displayFormatter() {
        return new SimpleDateFormat(DISPLAY_PATTERN, Locale.getDefault());
    }
}

