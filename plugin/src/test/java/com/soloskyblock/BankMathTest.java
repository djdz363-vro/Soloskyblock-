package com.soloskyblock;

import com.soloskyblock.economy.BankMath;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BankMathTest {

    private static final long PERIOD = 20L * 60L * 1000L; // 20 minutes
    private static final long T0 = 1_000_000_000_000L;

    @Test
    public void testPeriodsElapsedWholePeriodsOnly() {
        assertEquals(0, BankMath.periodsElapsed(T0, T0 + PERIOD - 1, PERIOD, 48));
        assertEquals(1, BankMath.periodsElapsed(T0, T0 + PERIOD, PERIOD, 48));
        assertEquals(3, BankMath.periodsElapsed(T0, T0 + 3 * PERIOD + 1, PERIOD, 48));
        // Bad inputs never earn periods.
        assertEquals(0, BankMath.periodsElapsed(0, T0 + PERIOD, PERIOD, 48));
        assertEquals(0, BankMath.periodsElapsed(T0, T0 - 1, PERIOD, 48));
        assertEquals(0, BankMath.periodsElapsed(T0, T0 + PERIOD, 0, 48));
    }

    @Test
    public void testOfflineCapMirrorsMinionCap() {
        // 10 days elapsed, capped at 48h = 144 twenty-minute periods.
        long tenDays = 10L * 24L * 3600L * 1000L;
        assertEquals(144, BankMath.periodsElapsed(T0, T0 + tenDays, PERIOD, 48));
        // Just under the cap is unaffected.
        assertEquals(71, BankMath.periodsElapsed(T0, T0 + 71 * PERIOD, PERIOD, 48));
    }

    @Test
    public void testInterestPerPeriodAndPayoutCap() {
        // 1% per period on 10,000 = 100 per period.
        assertEquals(100.0, BankMath.interestFor(10_000.0, 1, 1.0, 25_000.0), 0.0001);
        assertEquals(300.0, BankMath.interestFor(10_000.0, 3, 1.0, 25_000.0), 0.0001);
        // Per-payout cap wins over a huge balance * many periods.
        assertEquals(25_000.0, BankMath.interestFor(10_000_000.0, 144, 1.0, 25_000.0), 0.0001);
        // Nothing to earn from an empty bank or a disabled rate.
        assertEquals(0.0, BankMath.interestFor(0.0, 10, 1.0, 25_000.0), 0.0001);
        assertEquals(0.0, BankMath.interestFor(10_000.0, 10, 0.0, 25_000.0), 0.0001);
        assertEquals(0.0, BankMath.interestFor(10_000.0, 0, 1.0, 25_000.0), 0.0001);
    }

    @Test
    public void testPendingInterestCombinesCapAndPeriods() {
        // 2 periods pending on 5,000 at 1% = 100.
        double pending = BankMath.pendingInterest(5_000.0, T0, T0 + 2 * PERIOD, PERIOD, 1.0, 25_000.0, 48);
        assertEquals(100.0, pending, 0.0001);
        // Half a period pending earns nothing yet.
        double none = BankMath.pendingInterest(5_000.0, T0, T0 + PERIOD / 2, PERIOD, 1.0, 25_000.0, 48);
        assertEquals(0.0, none, 0.0001);
    }

    @Test
    public void testAdvanceTimestampKeepsRemainderButDiscardsBeyondCap() {
        // 2 whole periods + 5 minutes: remainder (5 min) is preserved.
        long after = BankMath.advanceInterestTimestamp(T0, T0 + 2 * PERIOD + 5L * 60L * 1000L, PERIOD, 48);
        assertEquals(T0 + 2 * PERIOD, after);
        // Beyond the 48h cap the excess is discarded.
        long farFuture = T0 + 10L * 24L * 3600L * 1000L;
        assertEquals(farFuture, BankMath.advanceInterestTimestamp(T0, farFuture, PERIOD, 48));
        // Unknown start settles at now (no retroactive interest).
        assertEquals(T0, BankMath.advanceInterestTimestamp(0, T0, PERIOD, 48));
    }

    @Test
    public void testMillisUntilNextPeriod() {
        assertEquals(PERIOD, BankMath.millisUntilNextPeriod(T0, T0, PERIOD));
        assertEquals(PERIOD - 60_000L, BankMath.millisUntilNextPeriod(T0, T0 + 60_000L, PERIOD));
        assertEquals(PERIOD, BankMath.millisUntilNextPeriod(T0, T0 + PERIOD, PERIOD));
    }

    @Test
    public void testFractionAndTokenAmounts() {
        assertEquals(250.0, BankMath.fractionAmount(1_000.0, 25.0), 0.0001);
        assertEquals(1_000.0, BankMath.fractionAmount(1_000.0, 250.0), 0.0001);
        assertEquals(0.0, BankMath.fractionAmount(1_000.0, 0.0), 0.0001);
        assertEquals(0.0, BankMath.fractionAmount(0.0, 50.0), 0.0001);

        assertEquals(1_000.0, BankMath.parseAmountToken("all", 1_000.0), 0.0001);
        assertEquals(500.0, BankMath.parseAmountToken("50%", 1_000.0), 0.0001);
        assertEquals(250.0, BankMath.parseAmountToken("250", 1_000.0), 0.0001);
        // Plain numbers clamp to the source balance (cannot overdraw purse/bank).
        assertEquals(1_000.0, BankMath.parseAmountToken("99999", 1_000.0), 0.0001);
        // Invalid tokens are rejected, never silently treated as 0.
        assertEquals(-1.0, BankMath.parseAmountToken("-5", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("banana", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken(null, 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("", 1_000.0), 0.0001);
    }
}
