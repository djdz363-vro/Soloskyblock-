package com.soloskyblock.economy;

/**
 * Pure-Java math for the Personal Bank (unit-testable without Bukkit).
 *
 * <p>Interest model (Hypixel Skyblock Starter bank tier, simplified for a
 * solo island): one payout per in-game season. A Hypixel season is
 * 3 months x 31 days = 93 Minecraft days, and a Minecraft day is
 * 20 real minutes on a continuously running server, so one season is
 * 93 x 20 = 1860 real minutes = 31 real hours. Starter rates: 2% on the
 * first 10,000,000 bank coins, 1% on the next 5,000,000, and nothing above
 * that, with a maximum of 250,000 coins per payout (the tranches reach
 * exactly 200,000 + 50,000 = 250,000 at 15,000,000 banked).</p>
 *
 * <p>Known simplifications versus Hypixel (also documented in README/docs):
 * the 31-hour clock is anchored per island at its first interest stamp
 * instead of a single server-wide season end; interest for several elapsed
 * periods is paid lumped on the balance at check time as simple interest,
 * so it does not compound between periods inside one lump; and payout
 * happens lazily on join / Bank open / {@code /coins}, not at the exact
 * season-end instant. There is no bank-upgrade tier progression — every
 * island uses the Starter rates above unless an admin retunes config.</p>
 */
public final class BankMath {

    /** Hypixel Starter interest period: end of a 3-month season, in real minutes. */
    public static final long PERIOD_MINUTES = 1860L;

    /** Hypixel Starter interest period in milliseconds (31 hours). */
    public static final long PERIOD_MILLIS = PERIOD_MINUTES * 60L * 1000L;

    /** First Starter tranche: this many bank coins earn the first rate. */
    public static final double FIRST_TRANCHE_LIMIT_COINS = 10_000_000.0;

    /** Starter percent earned on the first tranche per payout. */
    public static final double FIRST_TRANCHE_PERCENT = 2.0;

    /** Size of the second Starter tranche (the bank coins after the first tranche). */
    public static final double SECOND_TRANCHE_COINS = 5_000_000.0;

    /** Starter percent earned on the second tranche per payout. */
    public static final double SECOND_TRANCHE_PERCENT = 1.0;

    /** Maximum Starter interest paid per payout (per period). */
    public static final double MAX_INTEREST_PER_PERIOD = 250_000.0;

    private BankMath() {
    }

    /**
     * Whole interest periods elapsed between {@code lastMillis} and
     * {@code nowMillis}, with the elapsed span clamped to {@code maxHours}
     * when positive. {@code maxHours <= 0} means no cap: seasons keep
     * counting while offline. Returns 0 for missing, future or backwards
     * timestamps and for non-positive periods.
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
     * Starter interest earned on {@code balance} in a single period:
     * {@code firstPercent}% of the first {@code firstLimitCoins}, plus
     * {@code secondPercent}% of the next {@code secondTrancheCoins},
     * never above {@code maxCoinsPerPeriod}. Coins above the two tranches
     * earn nothing. A non-positive cap disables interest.
     */
    public static double interestForPeriod(double balance, double firstPercent, double firstLimitCoins,
                                           double secondPercent, double secondTrancheCoins,
                                           double maxCoinsPerPeriod) {
        if (balance <= 0 || maxCoinsPerPeriod <= 0) {
            return 0.0;
        }
        double first = Math.min(balance, Math.max(0.0, firstLimitCoins));
        double second = Math.min(Math.max(0.0, balance - first), Math.max(0.0, secondTrancheCoins));
        double raw = first * (Math.max(0.0, firstPercent) / 100.0)
                + second * (Math.max(0.0, secondPercent) / 100.0);
        if (!(raw > 0)) {
            return 0.0;
        }
        return Math.min(raw, maxCoinsPerPeriod);
    }

    /** Interest for one period at the default Hypixel Starter rates. */
    public static double starterInterestForPeriod(double balance) {
        return interestForPeriod(balance, FIRST_TRANCHE_PERCENT, FIRST_TRANCHE_LIMIT_COINS,
                SECOND_TRANCHE_PERCENT, SECOND_TRANCHE_COINS, MAX_INTEREST_PER_PERIOD);
    }

    /**
     * Interest earned on {@code balance} over {@code periods} whole periods.
     * The per-payout cap applies per period, so several missed seasons pay
     * up to {@code maxCoinsPerPeriod} each. This is simple interest on the
     * given balance: unpaid interest inside a lump does not compound.
     */
    public static double interestFor(double balance, long periods, double firstPercent, double firstLimitCoins,
                                     double secondPercent, double secondTrancheCoins,
                                     double maxCoinsPerPeriod) {
        if (periods <= 0) {
            return 0.0;
        }
        return interestForPeriod(balance, firstPercent, firstLimitCoins,
                secondPercent, secondTrancheCoins, maxCoinsPerPeriod) * periods;
    }

    /**
     * Interest pending right now for a bank balance. Convenience combine of
     * {@link #periodsElapsed} and {@link #interestFor}.
     */
    public static double pendingInterest(double balance, long lastMillis, long nowMillis,
                                         long periodMillis, double firstPercent, double firstLimitCoins,
                                         double secondPercent, double secondTrancheCoins,
                                         double maxCoinsPerPeriod, int maxHours) {
        return interestFor(balance, periodsElapsed(lastMillis, nowMillis, periodMillis, maxHours),
                firstPercent, firstLimitCoins, secondPercent, secondTrancheCoins, maxCoinsPerPeriod);
    }

    /**
     * Advances the interest timestamp after a payout. Whole elapsed periods
     * are consumed but the sub-period remainder is kept, so no fractional
     * progress is lost; spans beyond a positive offline cap are discarded
     * (timestamp jumps to now).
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
