package com.soloskyblock;

import com.soloskyblock.util.ItemTagUtil;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ItemTagUtilTest {

    @Test
    public void testRawRoundTrip() {
        String plain = "SB1:sb_id=aote;sb_reforge=SPICY";
        String encoded = ItemTagUtil.encodeRaw(plain);
        assertEquals(plain, ItemTagUtil.decodeRaw(encoded));
    }

    @Test
    public void testTagMapRoundTripWithEscaping() {
        Map<String, String> tags = new LinkedHashMap<String, String>();
        tags.put("sb_id", "minion_cobblestone");
        tags.put("minion_type", "COBBLESTONE");
        tags.put("minion_tier", "7");
        tags.put("note", "a=b;c\\d");

        String line = ItemTagUtil.encodeTagMap(tags);
        Map<String, String> decoded = ItemTagUtil.decodeTagLine(line);
        assertEquals(tags, decoded);
        assertTrue(line.startsWith("\u00A7"));
    }

    @Test
    public void testInvalidLineReturnsEmpty() {
        assertTrue(ItemTagUtil.decodeTagLine("normal lore line").isEmpty());
        assertTrue(ItemTagUtil.decodeTagLine(null).isEmpty());
    }
}
