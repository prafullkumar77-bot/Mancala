package com.offline.mancala;

import android.content.Intent;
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
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (today.equals(prefs.getString("family_day_v1", ""))) return;
        int turn = prefs.getInt("family_turn_v1", 0);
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
        int kind = turn % 3;
        String title = kind == 0 ? "Try " + next[0] : kind == 1 ? "Share Mancala Offline" : "Rate Mancala Offline";
        GameDialog d = new GameDialog(a, title, kind == 0 ? "Explore another app from our team."
            : kind == 1 ? "Invite a friend to play." : "Tell us about your experience on Google Play.");
        if (kind == 0) d.appIcon(next[1]);
        d.message(kind == 0 ? "Find " + next[0] + " on Google Play." : kind == 1 ? "Send a download link using your favorite messaging app." : "Your feedback helps us improve the game.");
        d.action("Not now", false, null);
        d.action(kind == 0 ? "View app" : kind == 1 ? "Share" : "Rate", true, () -> {
            Intent action = kind == 1 ? Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain").putExtra(Intent.EXTRA_TEXT, "Try Mancala Offline " + PLAY + a.getPackageName()), null)
                : new Intent(Intent.ACTION_VIEW, Uri.parse(PLAY + (kind == 0 ? next[1] : a.getPackageName())));
            try { a.startActivity(action); }
            catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(a, "No app available to open this link.", Toast.LENGTH_SHORT).show();
            }
        });
        d.show();
        prefs.edit().putString("family_day_v1", today).putInt("family_turn_v1", turn + 1).apply();
    }
}
