package com.soloskyblock.progression;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Deterministic SkyBlock calendar and recurring event timetable.
 *
 * One SkyBlock day lasts 20 real minutes (same as Hypixel). The anchor real time
 * 2026-12-31T13:30:00Z maps to "Early Autumn 20th, 1:30pm" so a fresh install
 * matches the Fakepixel scan. The calendar is derived from the system clock and
 * is therefore consistent on every server tick and every restart.
 */
public final class CalendarMath {

    public static final long DAY_MILLIS = 20L * 60L * 1000L; // 1,200,000 ms
    public static final int DAYS_PER_MONTH = 31;
    public static final int MONTHS_PER_YEAR = 12;
    public static final int DAYS_PER_YEAR = DAYS_PER_MONTH * MONTHS_PER_YEAR; // 372

    public static final String[] SEASONS = {
            "Early Spring", "Spring", "Late Spring",
            "Early Summer", "Summer", "Late Summer",
            "Early Autumn", "Autumn", "Late Autumn",
            "Early Winter", "Winter", "Late Winter"
    };

    /** 2026-12-31T13:30:00Z */
    public static final long ANCHOR_REAL_MILLIS = 1798723800000L;
    /** Early Autumn is season index 6, 20th day -> 6 * 31 + 19 = 205. */
    public static final int ANCHOR_DAY_NUMBER = 6 * DAYS_PER_MONTH + 19;
    public static final double ANCHOR_TIME_FRACTION = 13.5 / 24.0;

    public static final class SkyblockDate {
        public final long absoluteDay;
        public final int year;
        public final int dayOfYear;
        public final int seasonIndex;
        public final int dayOfMonth;
        public final int hour;
        public final int minute;
        public final boolean dayTime;

        SkyblockDate(long absoluteDay, int year, int dayOfYear, int seasonIndex,
                     int dayOfMonth, int hour, int minute, boolean dayTime) {
            this.absoluteDay = absoluteDay;
            this.year = year;
            this.dayOfYear = dayOfYear;
            this.seasonIndex = seasonIndex;
            this.dayOfMonth = dayOfMonth;
            this.hour = hour;
            this.minute = minute;
            this.dayTime = dayTime;
        }

        public String getSeason() {
            return SEASONS[seasonIndex];
        }

        /** Example: "Early Autumn 20th" */
        public String formatDate() {
            return getSeason() + " " + dayOfMonth + ordinalSuffix(dayOfMonth);
        }

        /** Example: "&e1:30pm \u2600" (plain am/pm time with sun/moon icon). */
        public String formatTime() {
            int h12 = hour % 12;
            if (h12 == 0) {
                h12 = 12;
            }
            String ampm = hour >= 12 ? "pm" : "am";
            String icon = dayTime ? "\u2600" : "\u263D";
            String color = dayTime ? "&e" : "&b";
            return String.format(Locale.US, "%s%d:%02d%s %s", color, h12, minute, ampm, icon);
        }

        /** Example: "1:30pm" (no color codes). */
        public String formatClock() {
            int h12 = hour % 12;
            if (h12 == 0) {
                h12 = 12;
            }
            String ampm = hour >= 12 ? "pm" : "am";
            return String.format(Locale.US, "%d:%02d%s", h12, minute, ampm);
        }
    }

    public static final class RecurringEvent {
        public final String name;
        public final String description;
        public final int periodDays;
        public final int phaseDay;
        public final double startHour;
        public final int durationHours;

        RecurringEvent(String name, String description, int periodDays, int phaseDay,
                       double startHour, int durationHours) {
            this.name = name;
            this.description = description;
            this.periodDays = periodDays;
            this.phaseDay = phaseDay;
            this.startHour = startHour;
            this.durationHours = durationHours;
        }

        public long getDurationMillis() {
            return (long) (DAY_MILLIS * (durationHours / 24.0));
        }
    }

    public static final class ScheduledEvent {
        public final RecurringEvent event;
        public final long startMillis;
        public final long endMillis;

        ScheduledEvent(RecurringEvent event, long startMillis) {
            this.event = event;
            this.startMillis = startMillis;
            this.endMillis = startMillis + event.getDurationMillis();
        }

        public boolean isActive(long nowMillis) {
            return nowMillis >= startMillis && nowMillis < endMillis;
        }

        public long millisUntilStart(long nowMillis) {
            return Math.max(0L, startMillis - nowMillis);
        }
    }

    public static final List<RecurringEvent> EVENTS = new ArrayList<RecurringEvent>();

    static {
        EVENTS.add(new RecurringEvent("Farming Contest", "Harvest crops to earn Farming rewards.", 2, 1, 14.0, 1));
        EVENTS.add(new RecurringEvent("Mining Fiesta", "Extra Mining XP and drops.", 5, 2, 10.0, 2));
        EVENTS.add(new RecurringEvent("Fishing Festival", "Special sea creatures appear.", 6, 3, 16.0, 1));
        EVENTS.add(new RecurringEvent("Spooky Festival", "Spooky mobs and candy.", 9, 4, 20.0, 2));
        EVENTS.add(new RecurringEvent("Season of Jerry", "Winter celebration with Jerry.", 11, 5, 21.0, 3));
        EVENTS.add(new RecurringEvent("New Year Celebration", "Celebrate a new SkyBlock year.", 13, 6, 0.0, 2));
    }

    private CalendarMath() {
    }

    private static long floorDiv(long a, long b) {
        long q = a / b;
        if ((a ^ b) < 0 && q * b != a) {
            q--;
        }
        return q;
    }

    private static long floorMod(long a, long b) {
        return a - floorDiv(a, b) * b;
    }

    /** Absolute SkyBlock day plus fraction of day (0.0 = midnight) at the given real time. */
    private static double toSkyblockDayFloat(long realMillis) {
        long elapsed = realMillis - ANCHOR_REAL_MILLIS;
        long dayDelta = floorDiv(elapsed, DAY_MILLIS);
        long dayRemainder = floorMod(elapsed, DAY_MILLIS);
        long absoluteDay = ANCHOR_DAY_NUMBER + dayDelta;
        double fraction = ANCHOR_TIME_FRACTION + (double) dayRemainder / (double) DAY_MILLIS;
        if (fraction >= 1.0) {
            fraction -= 1.0;
            absoluteDay++;
        }
        return absoluteDay + fraction;
    }

    public static SkyblockDate dateAt(long realMillis) {
        double skyblockDayFloat = toSkyblockDayFloat(realMillis);
        long absoluteDay = (long) Math.floor(skyblockDayFloat);
        double fraction = skyblockDayFloat - absoluteDay;

        long totalDays = absoluteDay;
        int year = (int) floorDiv(totalDays, DAYS_PER_YEAR) + 1;
        long dayOfYearLong = floorMod(totalDays, DAYS_PER_YEAR);
        int dayOfYear = (int) dayOfYearLong;
        int seasonIndex = dayOfYear / DAYS_PER_MONTH;
        int dayOfMonth = dayOfYear % DAYS_PER_MONTH + 1;

        double hours = fraction * 24.0;
        int hour = (int) Math.floor(hours);
        int minute = (int) Math.floor((hours - hour) * 60.0);
        minute = (minute / 10) * 10;
        if (hour >= 24) {
            hour = 23;
        }
        boolean dayTime = hour >= 6 && hour < 18;
        return new SkyblockDate(absoluteDay, year, dayOfYear, seasonIndex, dayOfMonth, hour, minute, dayTime);
    }

    /** Next occurrence of a recurring event at or after nowMillis. */
    public static ScheduledEvent nextOccurrence(RecurringEvent event, long nowMillis) {
        double nowDayFloat = toSkyblockDayFloat(nowMillis);
        long absoluteDay = (long) Math.floor(nowDayFloat);

        long mod = floorMod(absoluteDay - event.phaseDay, event.periodDays);
        double candidateDay = (absoluteDay - mod) + event.startHour / 24.0;
        if (candidateDay <= nowDayFloat) {
            candidateDay += event.periodDays;
        }
        long startMillis = nowMillis + Math.round((candidateDay - nowDayFloat) * DAY_MILLIS);
        return new ScheduledEvent(event, startMillis);
    }

    public static ScheduledEvent nextEvent(long nowMillis) {
        ScheduledEvent best = null;
        for (RecurringEvent event : EVENTS) {
            ScheduledEvent candidate = nextOccurrence(event, nowMillis);
            if (best == null || candidate.startMillis < best.startMillis) {
                best = candidate;
            }
        }
        return best;
    }

    public static ScheduledEvent getActiveEvent(long nowMillis) {
        for (RecurringEvent event : EVENTS) {
            ScheduledEvent next = nextOccurrence(event, nowMillis);
            long periodMillis = event.periodDays * DAY_MILLIS;
            long start = next.startMillis - periodMillis;
            ScheduledEvent current = new ScheduledEvent(event, start);
            if (current.isActive(nowMillis)) {
                return current;
            }
        }
        return null;
    }

    public static String ordinalSuffix(int day) {
        if (day % 100 >= 11 && day % 100 <= 13) {
            return "th";
        }
        switch (day % 10) {
            case 1:
                return "st";
            case 2:
                return "nd";
            case 3:
                return "rd";
            default:
                return "th";
        }
    }

    /** Formats a millisecond duration like "8m 40s". */
    public static String formatCountdown(long millis) {
        long totalSeconds = Math.max(0L, millis / 1000L);
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0) {
            return hours + "h " + minutes + "m " + seconds + "s";
        }
        if (minutes > 0) {
            return minutes + "m " + seconds + "s";
        }
        return seconds + "s";
    }
}
