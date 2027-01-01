package com.soloskyblock;

import com.soloskyblock.progression.CalendarMath;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CalendarMathTest {

    @Test
    public void testAnchorMatchesScan() {
        CalendarMath.SkyblockDate date = CalendarMath.dateAt(CalendarMath.ANCHOR_REAL_MILLIS);
        assertEquals("Early Autumn", date.getSeason());
        assertEquals(20, date.dayOfMonth);
        assertEquals("Early Autumn 20th", date.formatDate());
        assertEquals(13, date.hour);
        assertEquals(30, date.minute);
        assertEquals("1:30pm", date.formatClock());
        assertTrue(date.dayTime);
    }

    @Test
    public void testDayAndSeasonRollover() {
        CalendarMath.SkyblockDate nextDay = CalendarMath.dateAt(CalendarMath.ANCHOR_REAL_MILLIS + CalendarMath.DAY_MILLIS);
        assertEquals("Early Autumn", nextDay.getSeason());
        assertEquals(21, nextDay.dayOfMonth);

        CalendarMath.SkyblockDate monthEnd = CalendarMath.dateAt(CalendarMath.ANCHOR_REAL_MILLIS + 11L * CalendarMath.DAY_MILLIS);
        assertEquals(31, monthEnd.dayOfMonth);
        assertEquals("Early Autumn", monthEnd.getSeason());

        CalendarMath.SkyblockDate nextSeason = CalendarMath.dateAt(CalendarMath.ANCHOR_REAL_MILLIS + 12L * CalendarMath.DAY_MILLIS);
        assertEquals("Autumn", nextSeason.getSeason());
        assertEquals(1, nextSeason.dayOfMonth);
    }

    @Test
    public void testNextEventAndActiveEvent() {
        long anchor = CalendarMath.ANCHOR_REAL_MILLIS;
        CalendarMath.ScheduledEvent next = CalendarMath.nextEvent(anchor);
        assertEquals("Farming Contest", next.event.name);
        long untilStart = next.millisUntilStart(anchor);
        assertTrue("Expected Farming Contest within 30s, got " + untilStart, untilStart > 0 && untilStart <= 30000L);
        assertNull(CalendarMath.getActiveEvent(anchor));

        CalendarMath.ScheduledEvent active = CalendarMath.getActiveEvent(anchor + 30000L);
        assertNotNull(active);
        assertEquals("Farming Contest", active.event.name);
        assertTrue(active.isActive(anchor + 30000L));
    }

    @Test
    public void testOrdinalSuffixAndCountdown() {
        assertEquals("1st", 1 + CalendarMath.ordinalSuffix(1));
        assertEquals("2nd", 2 + CalendarMath.ordinalSuffix(2));
        assertEquals("3rd", 3 + CalendarMath.ordinalSuffix(3));
        assertEquals("4th", 4 + CalendarMath.ordinalSuffix(4));
        assertEquals("11th", 11 + CalendarMath.ordinalSuffix(11));
        assertEquals("12th", 12 + CalendarMath.ordinalSuffix(12));
        assertEquals("13th", 13 + CalendarMath.ordinalSuffix(13));
        assertEquals("21st", 21 + CalendarMath.ordinalSuffix(21));
        assertEquals("8m 40s", CalendarMath.formatCountdown(520000L));
        assertEquals("40s", CalendarMath.formatCountdown(40000L));
    }
}
