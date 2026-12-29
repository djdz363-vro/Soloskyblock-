package com.soloskyblock;

import com.soloskyblock.util.RomanNumeral;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class RomanNumeralTest {

    @Test
    public void testMinionTiers() {
        assertEquals("I", RomanNumeral.toRoman(1));
        assertEquals("II", RomanNumeral.toRoman(2));
        assertEquals("III", RomanNumeral.toRoman(3));
        assertEquals("IV", RomanNumeral.toRoman(4));
        assertEquals("V", RomanNumeral.toRoman(5));
        assertEquals("VI", RomanNumeral.toRoman(6));
        assertEquals("VII", RomanNumeral.toRoman(7));
        assertEquals("VIII", RomanNumeral.toRoman(8));
        assertEquals("IX", RomanNumeral.toRoman(9));
        assertEquals("X", RomanNumeral.toRoman(10));
        assertEquals("XI", RomanNumeral.toRoman(11));
    }
}
