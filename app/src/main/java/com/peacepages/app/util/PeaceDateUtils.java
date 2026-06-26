package com.peacepages.app.util;

import com.peacepages.app.data.local.JournalEntryEntity;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class PeaceDateUtils {
    private PeaceDateUtils() {
    }

    public static long startOfDay(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    public static long endOfDay(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(startOfDay(millis));
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTimeInMillis() - 1;
    }

    public static String formatDate(long millis) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(millis);
    }

    public static String formatMonth(long millis) {
        return new SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(millis);
    }

    public static boolean isSameDay(long left, long right) {
        return startOfDay(left) == startOfDay(right);
    }

    public static int calculateStreak(List<JournalEntryEntity> entries) {
        if (entries == null || entries.isEmpty()) {
            return 0;
        }
        Set<Long> entryDays = new HashSet<>();
        for (JournalEntryEntity entry : entries) {
            entryDays.add(startOfDay(entry.createdAt));
        }

        int streak = 0;
        Calendar cursor = Calendar.getInstance();
        long today = startOfDay(cursor.getTimeInMillis());
        if (!entryDays.contains(today)) {
            cursor.add(Calendar.DAY_OF_MONTH, -1);
        }

        while (entryDays.contains(startOfDay(cursor.getTimeInMillis()))) {
            streak++;
            cursor.add(Calendar.DAY_OF_MONTH, -1);
        }
        return streak;
    }

    public static List<JournalEntryEntity> entriesForDay(List<JournalEntryEntity> entries, long dayMillis) {
        List<JournalEntryEntity> filtered = new ArrayList<>();
        if (entries == null) {
            return filtered;
        }
        long start = startOfDay(dayMillis);
        long end = endOfDay(dayMillis);
        for (JournalEntryEntity entry : entries) {
            if (entry.createdAt >= start && entry.createdAt <= end) {
                filtered.add(entry);
            }
        }
        return filtered;
    }
}
