package softm.hannun.review;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

/**
 * Lifecycle-aware Google Play in-app review flow shared by Hannun Android apps.
 *
 * <p>The hosting Activity forwards onResume, onPause, and onDestroy. The manager
 * records distinct foreground sessions, waits until the user has had enough time
 * with the app, and then asks Play to show its unmodified review card. It never
 * presents a pre-rating question and never assumes that Play displayed a card or
 * that the user submitted a review.</p>
 */
public final class HannunInAppReviewManager {
    private static final String TAG = "HannunInAppReview";
    private static final String PREFS = "hannun_in_app_review";
    private static final String KEY_FIRST_USE = "first_use_at";
    private static final String KEY_SESSION_COUNT = "session_count";
    private static final String KEY_LAST_SESSION = "last_session_at";
    private static final String KEY_LAST_ATTEMPT = "last_attempt_at";
    private static final String KEY_LAST_FAILURE = "last_failure_at";

    private final Activity activity;
    private final SharedPreferences preferences;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ReviewManager reviewManager;
    private final Runnable attemptRunnable = this::attemptIfEligible;

    private boolean resumed;
    private boolean requestInFlight;
    private boolean destroyed;

    public HannunInAppReviewManager(Activity activity) {
        this.activity = activity;
        this.preferences = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        ReviewManager created = null;
        try {
            created = ReviewManagerFactory.create(activity.getApplicationContext());
        } catch (RuntimeException error) {
            Log.w(TAG, "Play review initialization failed", error);
        }
        this.reviewManager = created;
    }

    public void onResume() {
        if (destroyed) return;
        resumed = true;
        recordSession(System.currentTimeMillis());
        scheduleAttempt();
    }

    public void onPause() {
        resumed = false;
        main.removeCallbacks(attemptRunnable);
    }

    public void destroy() {
        destroyed = true;
        resumed = false;
        main.removeCallbacks(attemptRunnable);
    }

    private void recordSession(long now) {
        long firstUseAt = preferences.getLong(KEY_FIRST_USE, 0L);
        long lastSessionAt = preferences.getLong(KEY_LAST_SESSION, 0L);
        SharedPreferences.Editor editor = preferences.edit();
        if (firstUseAt <= 0 || now < firstUseAt) editor.putLong(KEY_FIRST_USE, now);
        if (HannunReviewPolicy.shouldCountSession(lastSessionAt, now)) {
            int sessions = preferences.getInt(KEY_SESSION_COUNT, 0);
            editor.putInt(KEY_SESSION_COUNT, sessions < Integer.MAX_VALUE ? sessions + 1 : Integer.MAX_VALUE);
            editor.putLong(KEY_LAST_SESSION, now);
        }
        editor.apply();
    }

    private void scheduleAttempt() {
        main.removeCallbacks(attemptRunnable);
        if (isEligible(System.currentTimeMillis())) {
            main.postDelayed(attemptRunnable, HannunReviewPolicy.FOREGROUND_DELAY_MS);
        }
    }

    private boolean isEligible(long now) {
        if (!resumed || destroyed || requestInFlight || reviewManager == null) return false;
        if (activity.isFinishing() || activity.isDestroyed() || isDebuggable() || !isPlayInstalled()) return false;
        return HannunReviewPolicy.isEligible(
            preferences.getLong(KEY_FIRST_USE, 0L),
            preferences.getInt(KEY_SESSION_COUNT, 0),
            preferences.getLong(KEY_LAST_ATTEMPT, 0L),
            preferences.getLong(KEY_LAST_FAILURE, 0L),
            now
        );
    }

    private void attemptIfEligible() {
        long now = System.currentTimeMillis();
        if (!isEligible(now)) return;
        requestInFlight = true;
        try {
            reviewManager.requestReviewFlow().addOnCompleteListener(request -> main.post(() -> {
                requestInFlight = false;
                if (!request.isSuccessful()) {
                    preferences.edit().putLong(KEY_LAST_FAILURE, System.currentTimeMillis()).apply();
                    Log.w(TAG, "Play review information request failed", request.getException());
                    return;
                }
                launch(request.getResult());
            }));
        } catch (RuntimeException error) {
            requestInFlight = false;
            preferences.edit().putLong(KEY_LAST_FAILURE, now).apply();
            Log.w(TAG, "Play review information request failed", error);
        }
    }

    private void launch(ReviewInfo reviewInfo) {
        if (!resumed || destroyed || activity.isFinishing() || activity.isDestroyed()) {
            preferences.edit().putLong(KEY_LAST_FAILURE, System.currentTimeMillis()).apply();
            return;
        }
        long now = System.currentTimeMillis();
        preferences.edit()
            .putLong(KEY_LAST_ATTEMPT, now)
            .remove(KEY_LAST_FAILURE)
            .apply();
        try {
            reviewManager.launchReviewFlow(activity, reviewInfo)
                .addOnFailureListener(error -> Log.w(TAG, "Play review flow failed", error));
        } catch (RuntimeException error) {
            Log.w(TAG, "Play review flow failed", error);
        }
    }

    private boolean isDebuggable() {
        return (activity.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    @SuppressWarnings("deprecation")
    private boolean isPlayInstalled() {
        try {
            PackageManager packages = activity.getPackageManager();
            String installer = Build.VERSION.SDK_INT >= 30
                ? packages.getInstallSourceInfo(activity.getPackageName()).getInstallingPackageName()
                : packages.getInstallerPackageName(activity.getPackageName());
            return "com.android.vending".equals(installer);
        } catch (Exception error) {
            return false;
        }
    }
}

