package com.soloskyblock;

import com.soloskyblock.economy.BankMath;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BankMathTest {

    // Hypixel Starter season: 3 months x 31 days x 20 real minutes per Minecraft day.
    private static final long PERIOD = BankMath.PERIOD_MILLIS;
    private static final long T0 = 1_000_000_000_000L;

    private static final double FIRST_PERCENT = 2.0;
    private static final double FIRST_LIMIT = 10_000_000.0;
    private static final double SECOND_PERCENT = 1.0;
    private static final double SECOND_TRANCHE = 5_000_000.0;
    private static final double MAX_PER_PERIOD = 250_000.0;

    private static double interest(double balance, long periods) {
        return BankMath.interestFor(balance, periods, FIRST_PERCENT, FIRST_LIMIT,
                SECOND_PERCENT, SECOND_TRANCHE, MAX_PER_PERIOD);
    }

    @Test
    public void testStarterSeasonConstants() {
        assertEquals(1860L, BankMath.PERIOD_MINUTES);
        assertEquals(31L * 3600L * 1000L, BankMath.PERIOD_MILLIS);
        assertEquals(10_000_000.0, BankMath.FIRST_TRANCHE_LIMIT_COINS, 0.0001);
        assertEquals(2.0, BankMath.FIRST_TRANCHE_PERCENT, 0.0001);
        assertEquals(5_000_000.0, BankMath.SECOND_TRANCHE_COINS, 0.0001);
        assertEquals(1.0, BankMath.SECOND_TRANCHE_PERCENT, 0.0001);
        assertEquals(250_000.0, BankMath.MAX_INTEREST_PER_PERIOD, 0.0001);
    }

    @Test
    public void testPeriodsElapsedWholePeriodsOnly() {
        assertEquals(0, BankMath.periodsElapsed(T0, T0 + PERIOD - 1, PERIOD, 0));
        assertEquals(1, BankMath.periodsElapsed(T0, T0 + PERIOD, PERIOD, 0));
        assertEquals(3, BankMath.periodsElapsed(T0, T0 + 3 * PERIOD + 1, PERIOD, 0));
        // Bad inputs never earn periods.
        assertEquals(0, BankMath.periodsElapsed(0, T0 + PERIOD, PERIOD, 0));
        assertEquals(0, BankMath.periodsElapsed(T0, T0 - 1, PERIOD, 0));
        assertEquals(0, BankMath.periodsElapsed(T0, T0 + PERIOD, 0, 0));
    }

    @Test
    public void testOfflineCapIsOptionalAndCustom() {
        long tenDays = 10L * 24L * 3600L * 1000L;
        // No cap (maxHours = 0): seasons keep counting offline, 240h / 31h = 7 whole seasons.
        assertEquals(7, BankMath.periodsElapsed(T0, T0 + tenDays, PERIOD, 0));
        // An admin-set 48h cap still works: only the first 31h season counts.
        assertEquals(1, BankMath.periodsElapsed(T0, T0 + tenDays, PERIOD, 48));
    }

    @Test
    public void testStarterTrancheInterestPerPeriod() {
        // 2% on the first 10,000,000.
        assertEquals(20_000.0, BankMath.starterInterestForPeriod(1_000_000.0), 0.0001);
        assertEquals(100_000.0, BankMath.starterInterestForPeriod(5_000_000.0), 0.0001);
        assertEquals(200_000.0, BankMath.starterInterestForPeriod(10_000_000.0), 0.0001);
        // Plus 1% on the next 5,000,000.
        assertEquals(210_000.0, BankMath.starterInterestForPeriod(11_000_000.0), 0.0001);
        assertEquals(220_000.0, BankMath.starterInterestForPeriod(12_000_000.0), 0.0001);
        assertEquals(250_000.0, BankMath.starterInterestForPeriod(15_000_000.0), 0.0001);
        // Above 15,000,000 the 250,000 per-payout Starter cap binds.
        assertEquals(250_000.0, BankMath.starterInterestForPeriod(100_000_000.0), 0.0001);
        assertEquals(250_000.0, interest(20_000_000.0, 1), 0.0001);
        // Nothing to earn from an empty bank.
        assertEquals(0.0, BankMath.starterInterestForPeriod(0.0), 0.0001);
        assertEquals(0.0, interest(1_000_000.0, 0), 0.0001);
    }

    @Test
    public void testMultiplePeriodsCompoundSeasonBySeason() {
        // Each season's payout is added before calculating the next season.
        assertEquals(61_208.0, interest(1_000_000.0, 3), 0.0001);
        assertEquals(306_040.0, interest(5_000_000.0, 3), 0.0001);
        // The 250,000 per-season cap still applies at high balances.
        assertEquals(750_000.0, interest(20_000_000.0, 3), 0.0001);
    }

    @Test
    public void testStarterBalanceCapAppliesToDepositsAndInterest() {
        assertEquals(10_000_000.0, BankMath.remainingBankCapacity(40_000_000.0), 0.0001);
        assertEquals(0.0, BankMath.remainingBankCapacity(50_000_000.0), 0.0001);
        assertEquals(0.0, BankMath.remainingBankCapacity(Double.NaN), 0.0001);
        // Only the 100,000 coins that fit under the 50M account cap are credited.
        assertEquals(100_000.0, interest(49_900_000.0, 1), 0.0001);
        assertEquals(0.0, interest(50_000_000.0, 1), 0.0001);
    }

    @Test
    public void testPendingInterestCombinesCapAndPeriods() {
        // Two missed seasons compound: 100,000 first, then 102,000.
        double pending = BankMath.pendingInterest(5_000_000.0, T0, T0 + 2 * PERIOD, PERIOD,
                FIRST_PERCENT, FIRST_LIMIT, SECOND_PERCENT, SECOND_TRANCHE, MAX_PER_PERIOD, 0);
        assertEquals(202_000.0, pending, 0.0001);
        // Half a season pending earns nothing yet.
        double none = BankMath.pendingInterest(5_000_000.0, T0, T0 + PERIOD / 2, PERIOD,
                FIRST_PERCENT, FIRST_LIMIT, SECOND_PERCENT, SECOND_TRANCHE, MAX_PER_PERIOD, 0);
        assertEquals(0.0, none, 0.0001);
    }

    @Test
    public void testAdvanceTimestampKeepsRemainderButDiscardsBeyondCap() {
        // 2 whole periods + 5 minutes: remainder (5 min) is preserved.
        long after = BankMath.advanceInterestTimestamp(T0, T0 + 2 * PERIOD + 5L * 60L * 1000L, PERIOD, 0);
        assertEquals(T0 + 2 * PERIOD, after);
        // Beyond an admin-set 48h cap the excess is discarded.
        long farFuture = T0 + 10L * 24L * 3600L * 1000L;
        assertEquals(farFuture, BankMath.advanceInterestTimestamp(T0, farFuture, PERIOD, 48));
        // With no cap the far-future remainder is kept instead of discarded.
        assertEquals(T0 + 7 * PERIOD, BankMath.advanceInterestTimestamp(T0, farFuture, PERIOD, 0));
        // Unknown start settles at now (no retroactive interest).
        assertEquals(T0, BankMath.advanceInterestTimestamp(0, T0, PERIOD, 0));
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
        assertEquals(1_500.0, BankMath.parseAmountToken("1.5k", 10_000.0), 0.0001);
        assertEquals(1_000_000.0, BankMath.parseAmountToken("2m", 1_000_000.0), 0.0001);
        // Plain numbers clamp to the source balance (cannot overdraw purse/bank).
        assertEquals(1_000.0, BankMath.parseAmountToken("99999", 1_000.0), 0.0001);
        // Invalid tokens are rejected, never silently treated as 0.
        assertEquals(-1.0, BankMath.parseAmountToken("-5", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("banana", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("NaN%", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("Infinity%", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("NaN", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("Infinity", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("-Infinity%", 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken(null, 1_000.0), 0.0001);
        assertEquals(-1.0, BankMath.parseAmountToken("", 1_000.0), 0.0001);
    }
}
