package com.offline.mancala;

import android.app.Activity;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;

import java.util.concurrent.TimeUnit;

/** Runs on the UI thread. Wait for startup permission dialogs to give focus back. */
final class PlayUpdatePrompt {
    private final Activity activity;
    private final Runnable check;
    private boolean pending;

    PlayUpdatePrompt(Activity activity) {
        this.activity = activity;
        check = () -> request(AppUpdateManagerFactory.create(activity));
    }

    void onFocusChanged(boolean focused) {
        activity.getWindow().getDecorView().removeCallbacks(check);
        if (focused) activity.getWindow().getDecorView().postDelayed(check, 1800);
    }

    void request(AppUpdateManager manager) {
        if (pending || !ready()) return;
        pending = true;
        manager.getAppUpdateInfo().addOnCompleteListener(task -> {
            pending = false;
            if (!task.isSuccessful() || !ready()) return;
            com.google.android.play.core.appupdate.AppUpdateInfo info = task.getResult();
            int state = info.updateAvailability();
            boolean interrupted = state == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS;
            if (!interrupted && state != UpdateAvailability.UPDATE_AVAILABLE) return;
            AppUpdateOptions options = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build();
            if (!interrupted && !info.isUpdateTypeAllowed(options)) return;

            SharedPreferences prefs = activity.getSharedPreferences("play_updates", Activity.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            long elapsed = now - prefs.getLong("shown", 0);
            int version = info.availableVersionCode();
            if (!interrupted && now - prefs.getLong("optionalPrompt", 0) < TimeUnit.DAYS.toMillis(1)) return;
            if (!interrupted && prefs.getInt("version", -1) == version
                    && elapsed >= 0 && elapsed < TimeUnit.DAYS.toMillis(1)) return;
            try {
                if (manager.startUpdateFlowForResult(info, activity, options, 47182)) {
                    prefs.edit().putInt("version", version).putLong("shown", now).apply();
                }
            } catch (IntentSender.SendIntentException | RuntimeException e) {
                Log.w("PlayUpdate", "Unable to open Play update", e);
            }
        });
    }

    private boolean ready() {
        return !activity.isFinishing() && !activity.isDestroyed() && activity.hasWindowFocus();
    }
}
