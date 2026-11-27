package softm.hannun.review;

/** Shared, deliberately conservative prompt policy for Hannun Android apps. */
public final class HannunReviewPolicy {
    public static final int MIN_SESSIONS = 5;
    public static final long MIN_FIRST_USE_AGE_MS = 7L * 24 * 60 * 60 * 1000;
    public static final long SESSION_COUNT_INTERVAL_MS = 12L * 60 * 60 * 1000;
    public static final long FOREGROUND_DELAY_MS = 45L * 1000;
    public static final long ATTEMPT_INTERVAL_MS = 120L * 24 * 60 * 60 * 1000;
    public static final long FAILURE_RETRY_INTERVAL_MS = 14L * 24 * 60 * 60 * 1000;

    private HannunReviewPolicy() {}

    public static boolean shouldCountSession(long lastSessionAt, long now) {
        return lastSessionAt <= 0 || now < lastSessionAt
            || now - lastSessionAt >= SESSION_COUNT_INTERVAL_MS;
    }

    public static boolean isEligible(
        long firstUseAt,
        int sessions,
        long lastAttemptAt,
        long lastFailureAt,
        long now
    ) {
        if (firstUseAt <= 0 || now < firstUseAt || sessions < MIN_SESSIONS) return false;
        if (now - firstUseAt < MIN_FIRST_USE_AGE_MS) return false;
        if (!intervalElapsed(lastAttemptAt, now, ATTEMPT_INTERVAL_MS)) return false;
        return intervalElapsed(lastFailureAt, now, FAILURE_RETRY_INTERVAL_MS);
    }

    static boolean intervalElapsed(long previousAt, long now, long interval) {
        return previousAt <= 0 || (now >= previousAt && now - previousAt >= interval);
    }
}

