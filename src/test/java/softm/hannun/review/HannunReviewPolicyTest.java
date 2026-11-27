package softm.hannun.review;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HannunReviewPolicyTest {
    private static final long DAY = 24L * 60 * 60 * 1000;

    @Test public void waitsForEnoughExperience() {
        long first = 1000L;
        assertFalse(HannunReviewPolicy.isEligible(first, 4, 0, 0, first + 30 * DAY));
        assertFalse(HannunReviewPolicy.isEligible(first, 5, 0, 0, first + 6 * DAY));
        assertTrue(HannunReviewPolicy.isEligible(first, 5, 0, 0, first + 7 * DAY));
    }

    @Test public void throttlesSuccessfulAttemptsAndFailures() {
        long first = 1000L;
        long now = first + 200 * DAY;
        assertFalse(HannunReviewPolicy.isEligible(first, 20, now - 119 * DAY, 0, now));
        assertTrue(HannunReviewPolicy.isEligible(first, 20, now - 120 * DAY, 0, now));
        assertFalse(HannunReviewPolicy.isEligible(first, 20, 0, now - 13 * DAY, now));
        assertTrue(HannunReviewPolicy.isEligible(first, 20, 0, now - 14 * DAY, now));
    }

    @Test public void clockRollbackDoesNotTriggerPrompt() {
        assertFalse(HannunReviewPolicy.isEligible(2000L, 10, 0, 0, 1000L));
        assertFalse(HannunReviewPolicy.intervalElapsed(2000L, 1000L, DAY));
    }

    @Test public void countsOnlyDistinctSessions() {
        long now = 10 * DAY;
        assertTrue(HannunReviewPolicy.shouldCountSession(0, now));
        assertFalse(HannunReviewPolicy.shouldCountSession(now - 11 * 60 * 60 * 1000L, now));
        assertTrue(HannunReviewPolicy.shouldCountSession(now - 12 * 60 * 60 * 1000L, now));
    }
}

