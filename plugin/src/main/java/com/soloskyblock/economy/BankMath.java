package com.soloskyblock.economy;

/**
 * Pure-Java math for the Personal Bank (unit-testable without Bukkit).
 *
 * <p>Interest model (Hypixel-inspired, simplified for a solo island):
 * every whole period (default 20 real minutes) the bank earns
 * {@code ratePercent} of its current balance, up to a per-payout cap.
 * Interest accrues while online and offline, but elapsed time is capped
 * at {@code maxHours} per payout, mirroring the minion offline cap.</p>
 */
public final class BankMath {

    private BankMath() {
    }

    /**
     * Whole interest periods elapsed between {@code lastMillis} and {@code nowMillis},
     * with the elapsed span clamped to {@code maxHours}. Returns 0 for missing,
     * future or backwards timestamps and for non-positive periods.
     */
    public static long periodsElapsed(long lastMillis, long nowMillis, long periodMillis, int maxHours) {
        if (periodMillis <= 0 || lastMillis <= 0 || nowMillis <= lastMillis) {
            return 0;
        }
        long elapsed = nowMillis - lastMillis;
        long capMillis = Math.max(0, maxHours) * 3600L * 1000L;
        if (capMillis > 0) {
            elapsed = Math.min(elapsed, capMillis);
        }
        return elapsed / periodMillis;
    }

    /**
     * Interest earned on {@code balance} over {@code periods} whole periods:
     * {@code balance * ratePercent% * periods}, never above {@code capCoins}.
     */
    public static double interestFor(double balance, long periods, double ratePercent, double capCoins) {
        if (balance <= 0 || periods <= 0 || ratePercent <= 0 || capCoins <= 0) {
            return 0.0;
        }
        double raw = balance * (ratePercent / 100.0) * periods;
        return Math.min(raw, capCoins);
    }

    /**
     * Interest pending right now for a bank balance. Convenience combine of
     * {@link #periodsElapsed} and {@link #interestFor}.
     */
    public static double pendingInterest(double balance, long lastMillis, long nowMillis,
                                       long periodMillis, double ratePercent, double capCoins, int maxHours) {
        return interestFor(balance, periodsElapsed(lastMillis, nowMillis, periodMillis, maxHours),
                ratePercent, capCoins);
    }

    /**
     * Advances the interest timestamp after a payout. Whole elapsed periods are
     * consumed but the sub-period remainder is kept, so no fractional progress is
     * lost; spans beyond the offline cap are discarded (timestamp jumps to now).
     */
    public static long advanceInterestTimestamp(long lastMillis, long nowMillis,
                                                long periodMillis, int maxHours) {
        if (lastMillis <= 0 || nowMillis <= lastMillis || periodMillis <= 0) {
            return nowMillis;
        }
        long elapsed = nowMillis - lastMillis;
        long capMillis = Math.max(0, maxHours) * 3600L * 1000L;
        if (capMillis > 0 && elapsed > capMillis) {
            return nowMillis;
        }
        long periods = elapsed / periodMillis;
        return lastMillis + periods * periodMillis;
    }

    /**
     * Milliseconds remaining until the next whole interest period completes.
     * Returns the full period when no progress has been made yet.
     */
    public static long millisUntilNextPeriod(long lastMillis, long nowMillis, long periodMillis) {
        if (periodMillis <= 0 || lastMillis <= 0 || nowMillis <= lastMillis) {
            return Math.max(0L, periodMillis);
        }
        long into = (nowMillis - lastMillis) % periodMillis;
        return into == 0 ? periodMillis : periodMillis - into;
    }

    /**
     * Resolves a fraction (0-100 percent) of a source balance, clamped to
     * {@code [0, source]}. Non-positive sources yield 0.
     */
    public static double fractionAmount(double source, double percent) {
        if (source <= 0 || percent <= 0) {
            return 0.0;
        }
        double clamped = Math.min(100.0, percent);
        return Math.min(source, source * (clamped / 100.0));
    }

    /**
     * Parses a bank amount token against a source balance:
     * {@code "all"} (case-insensitive) takes everything, a trailing {@code %}
     * takes that fraction of the source, anything else is a plain number.
     * Returns {@code -1} when the token is not a valid non-negative amount.
     */
    public static double parseAmountToken(String token, double source) {
        if (token == null) {
            return -1;
        }
        String t = token.trim();
        if (t.isEmpty()) {
            return -1;
        }
        if (t.equalsIgnoreCase("all")) {
            return Math.max(0.0, source);
        }
        try {
            if (t.endsWith("%")) {
                double percent = Double.parseDouble(t.substring(0, t.length() - 1));
                if (percent < 0) {
                    return -1;
                }
                return fractionAmount(source, percent);
            }
            double amount = Double.parseDouble(t);
            if (amount < 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
                return -1;
            }
            return Math.min(amount, Math.max(0.0, source));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
