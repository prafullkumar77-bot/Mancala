package com.offline.mancala;

import android.content.Intent;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import java.util.concurrent.TimeUnit;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.*;

final class FamilyPrompt {
    private static final String PLAY = "https://play.google.com/store/apps/details?id=";

    static void onReturn(MainActivity a) {
        if (a.isFinishing() || a.isDestroyed() || !a.hasWindowFocus()) return;
        SharedPreferences prefs = a.getPreferences(0);
        long now = System.currentTimeMillis();
        SharedPreferences updates = a.getSharedPreferences("play_updates", 0);
        if (now - updates.getLong("shown", 0) < TimeUnit.DAYS.toMillis(1)) return;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = format.format(new Date(now));
        if (now - updates.getLong("optionalPrompt", 0) < TimeUnit.DAYS.toMillis(7)) return;
        try {
            if (prefs.contains("family_day_v1") &&
                now - format.parse(prefs.getString("family_day_v1", "")).getTime() < TimeUnit.DAYS.toMillis(7)) return;
        } catch (java.text.ParseException ignored) { /* Invalid legacy date. */ }
        int turn = prefs.getInt("family_turn_v1", 0);
        int kind = turn % 3;
        if (kind == 2 && !a.game.over) return;
        prefs.edit().putString("family_day_v1", today).putInt("family_turn_v1", turn + 1).apply();
        if (kind == 2) {
            if (now - prefs.getLong("reviewAttempt", 0) < TimeUnit.DAYS.toMillis(90)) return;
            prefs.edit().putLong("reviewAttempt", now).apply();
            updates.edit().putLong("optionalPrompt", now).apply();
            try {
                ReviewManager manager = ReviewManagerFactory.create(a);
                manager.requestReviewFlow().addOnSuccessListener(a, info -> {
                    if (!a.foreground || a.inGame || a.openDialogs != 0 || !a.hasWindowFocus()
                            || a.isFinishing() || a.isDestroyed()) return;
                    try { manager.launchReviewFlow(a, info); }
                    catch (RuntimeException ignored) { /* No fallback dialog. */ }
                });
            } catch (RuntimeException ignored) { /* Play unavailable. */ }
            return;
        }
        updates.edit().putLong("optionalPrompt", now).apply();
        String country = Locale.getDefault().getCountry();
        // Mancala is the only Africa-specific app and never promotes itself.
        List<String[]> apps = new ArrayList<>();
        if ("IN".equals(country)) {
            apps.add(new String[]{"JEE Practice", "jee.planner.iit"});
            apps.add(new String[]{"SSC Mock Test", "ssc.practice.test"});
        }
        if ("VN".equals(country)) apps.add(new String[]{"Lịch Vạn Niên", "vn.lichviet.lich_viet"});
        apps.add(new String[]{"Daily English", "idioms.mock.test"});
        apps.add(new String[]{"SAT Mock Test", "com.satmocktest.app"});
        apps.add(new String[]{"CFA Mock Exams", "cfa.mock.test"});
        String[] next = apps.get((turn / 3) % apps.size());
        String title = kind == 0 ? "Try " + next[0] : "Share Mancala Offline";
        GameDialog d = new GameDialog(a, title, kind == 0 ? "Explore another app from our team."
            : "Invite a friend to play.");
        if (kind == 0) d.appIcon(next[1]);
        d.message(kind == 0 ? "Find " + next[0] + " on Google Play." : "Send a download link using your favorite messaging app.");
        d.action("Not now", false, null);
        d.action(kind == 0 ? "View app" : "Share", true, () -> {
            Intent action = kind == 1 ? Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain").putExtra(Intent.EXTRA_TEXT, "Try Mancala Offline " + PLAY + a.getPackageName()), null)
                : new Intent(Intent.ACTION_VIEW, Uri.parse(PLAY + next[1]));
            try { a.startActivity(action); }
            catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(a, "No app available to open this link.", Toast.LENGTH_SHORT).show();
            }
        });
        d.show();
    }
}
