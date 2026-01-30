package com.webknot.webtrak.leaveservice.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class LeaveDateUtil {

    private LeaveDateUtil() {
    }

    public static long countWorkingDays(LocalDate from, LocalDate to, boolean halfDay) {
        if (from.isAfter(to)) return 0;
        long days = 0;
        LocalDate d = from;
        while (!d.isAfter(to)) {
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) {
                days++;
            }
            d = d.plusDays(1);
        }
        if (halfDay && from.equals(to) && days == 1) {
            return 0; // caller will use 0.5
        }
        return days;
    }

    public static double countLeaveDays(LocalDate from, LocalDate to, boolean halfDay) {
        long workingDays = countWorkingDays(from, to, halfDay);
        if (workingDays == 0) return 0;
        if (halfDay && from.equals(to)) return 0.5;
        return (double) workingDays;
    }
}
