package com.soloskyblock;

import com.soloskyblock.util.ColorUtil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ColorUtilTest {

    @Test
    public void testColorAndStrip() {
        String colored = ColorUtil.color("&e&lSKYBLOCK &aHello");
        assertEquals("\u00A7e\u00A7lSKYBLOCK \u00A7aHello", colored);
        assertEquals("SKYBLOCK Hello", ColorUtil.strip(colored));
    }

    @Test
    public void testFormatNumbers() {
        assertEquals("1,234", ColorUtil.formatInt(1234));
        assertEquals("1,250.5", ColorUtil.formatCoins(1250.5));
        assertEquals("1.5k", ColorUtil.formatCompact(1500));
        assertEquals("2M", ColorUtil.formatCompact(2_000_000));
        assertEquals("1.2B", ColorUtil.formatCompact(1_200_000_000));
    }

    @Test
    public void testFormatDuration() {
        assertEquals("45s", ColorUtil.formatDuration(45));
        assertEquals("2m 5s", ColorUtil.formatDuration(125));
        assertEquals("1h 30m", ColorUtil.formatDuration(5400));
        assertEquals("2d", ColorUtil.formatDuration(172800));
    }
}
