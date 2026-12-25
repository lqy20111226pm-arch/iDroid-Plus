package dev.idroid.plus333;

import android.content.Context;
import android.content.SharedPreferences;

/** Persisted choices carried over from the Ultra fork. Existing Plus 333 preferences remain separate. */
final class UltraPrefs {
    static final String PREFS = "ultra";
    static final String VERSION = "1.0.0-plus333";

    static final String PERF_EXTREME = "extreme";
    static final String PERF_BALANCED = "balanced";
    static final String PERF_POWER = "powersave";
    static final String PERF_OFF = "off";

    static final String ORIENT_FIX = "fix";
    static final String ORIENT_PORTRAIT = "portrait";
    static final String ORIENT_SYSTEM = "system";
    static final String ORIENT_OFF = "off";

    private UltraPrefs() { }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean forceFps(Context c) {
        return prefs(c).getBoolean("force_fps_on", false);
    }

    static int forcedHz(Context c) {
        int hz = prefs(c).getInt("force_fps_hz", 120);
        if (hz < 30) hz = 30;
        if (hz > 240) hz = 240;
        return hz;
    }

    static boolean refreshGuard(Context c) {
        return prefs(c).getBoolean("refresh_guard", false);
    }

    static String perfProfile(Context c) {
        String p = prefs(c).getString("perf_profile", PERF_OFF);
        if (PERF_EXTREME.equals(p) || PERF_BALANCED.equals(p) || PERF_POWER.equals(p) || PERF_OFF.equals(p)) return p;
        return PERF_OFF;
    }

    static boolean rootBoost(Context c) {
        return prefs(c).getBoolean("root_boost", false);
    }

    static boolean processPriority(Context c) {
        return prefs(c).getBoolean("process_priority", false);
    }

    static boolean disableAnim(Context c) {
        return prefs(c).getBoolean("disable_anim", false);
    }

    static boolean hidePrivacyDot(Context c) {
        return prefs(c).getBoolean("hide_privacy_dot", false);
    }

    static String orientationMode(Context c) {
        String m = prefs(c).getString("orientation_mode", ORIENT_FIX);
        if (ORIENT_PORTRAIT.equals(m) || ORIENT_SYSTEM.equals(m) || ORIENT_OFF.equals(m) || ORIENT_FIX.equals(m)) return m;
        return ORIENT_FIX;
    }

    static boolean gestureShield(Context c) {
        return prefs(c).getBoolean("gesture_shield", false);
    }

    static boolean gestureDefaultLock(Context c) {
        return prefs(c).getBoolean("gesture_default_lock", true);
    }

    static boolean gestureLocked(Context c) {
        return prefs(c).getBoolean("gesture_locked", gestureDefaultLock(c));
    }

    static void setGestureLocked(Context c, boolean locked) {
        prefs(c).edit().putBoolean("gesture_locked", locked).apply();
    }

    static boolean hostLockSync(Context c) {
        return prefs(c).getBoolean("host_lock_sync", false);
    }

    static void setHostLockSync(Context c, boolean on) {
        prefs(c).edit().putBoolean("host_lock_sync", on).apply();
    }

    static boolean faceEnabled(Context c) {
        return prefs(c).getBoolean("face_enabled", false);
    }

    static void setFaceEnabled(Context c, boolean on) {
        prefs(c).edit().putBoolean("face_enabled", on).apply();
    }

    static String perfLabel(String p) {
        if (PERF_BALANCED.equals(p)) return "均衡";
        if (PERF_POWER.equals(p)) return "省电";
        if (PERF_OFF.equals(p)) return "关闭 不调整 CPU GPU";
        return "极致性能";
    }

    static String orientLabel(String m) {
        if (ORIENT_PORTRAIT.equals(m)) return "强制竖屏";
        if (ORIENT_SYSTEM.equals(m)) return "仅跟随安卓方向锁";
        if (ORIENT_OFF.equals(m)) return "关闭 恢复 iDroid 原始行为";
        return "修复方向锁 推荐";
    }
}
