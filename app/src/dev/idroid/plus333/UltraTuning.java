package dev.idroid.plus333;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/** Guarded Root-side performance tuning. Without su it records the unavailable state instead of changing system files. */
final class UltraTuning {
    private static final String TAG = "iDroidPlusTuning";
    private static final Object LOCK = new Object();

    private UltraTuning() { }

    static void applyAsync(Context c, Runnable done) {
        final Context app = c.getApplicationContext();
        Thread t = new Thread(() -> {
            try { applyAll(app); } catch (Throwable e) { Log.w(TAG, "applyAll failed", e); }
            if (done != null) new Handler(Looper.getMainLooper()).post(done);
        }, "plus333-tuning");
        t.setDaemon(true);
        t.start();
    }

    static void applyAll(Context c) {
        synchronized (LOCK) {
            String status;
            if (!RootShell.available()) {
                status = "未获取到 Root，CPU GPU governor 和进程优先级未修改。su 返回：" + RootShell.suOutput();
                saveStatus(c, status);
                return;
            }
            StringBuilder note = new StringBuilder();
            RootShell.Result r = RootShell.run(buildScript(c), 12000);
            note.append(r.ok() ? "Root 设置已应用" : "部分命令失败 exit " + r.code);
            if (!r.out.isEmpty()) note.append(" · ").append(firstLine(r.out));
            saveStatus(c, note.toString());
            Log.i(TAG, note.toString());
        }
    }

    static String status(Context c) {
        return UltraPrefs.prefs(c).getString("tuning_status", "尚未应用 Root 调优");
    }

    private static void saveStatus(Context c, String status) {
        UltraPrefs.prefs(c).edit().putString("tuning_status", status)
                .putLong("tuning_time", System.currentTimeMillis()).apply();
    }

    private static String firstLine(String s) {
        int n = s.indexOf('\n');
        String line = n < 0 ? s : s.substring(0, n);
        return line.length() > 120 ? line.substring(0, 120) + "…" : line;
    }

    private static String buildScript(Context c) {
        StringBuilder s = new StringBuilder();
        s.append("set +e\n");
        String pkg = c.getPackageName();
        if (UltraPrefs.forceFps(c)) {
            int hz = UltraPrefs.forcedHz(c);
            s.append("settings put system peak_refresh_rate ").append(hz).append(".0\n");
            s.append("settings put system min_refresh_rate ").append(hz).append(".0\n");
        }
        s.append("appops set ").append(pkg).append(" SYSTEM_ALERT_WINDOW allow >/dev/null 2>&1\n");

        if (UltraPrefs.rootBoost(c)) {
            String p = UltraPrefs.perfProfile(c);
            s.append("GOV_BAK=/data/local/tmp/idroid_plus_governors.bak\n");
            s.append("MIN_BAK=/data/local/tmp/idroid_plus_minfreq.bak\n");
            s.append("if [ ! -s \"$MIN_BAK\" ]; then : > \"$MIN_BAK\"; ")
                    .append("for f in /sys/devices/system/cpu/cpufreq/policy*/scaling_min_freq ")
                    .append("/sys/class/kgsl/kgsl-3d0/devfreq/min_freq /sys/class/devfreq/*/min_freq; do ")
                    .append("[ -f \"$f\" ] && echo \"$f $(cat \"$f\" 2>/dev/null)\" >> \"$MIN_BAK\"; done; fi\n");
            s.append("floor_cpu() { for f in /sys/devices/system/cpu/cpufreq/policy*/scaling_min_freq; do ")
                    .append("[ -f \"$f\" ] || continue; m=$(cat \"${f%scaling_min_freq}scaling_max_freq\" 2>/dev/null); ")
                    .append("[ -n \"$m\" ] && echo \"$m\" > \"$f\" 2>/dev/null; done; }\n");
            s.append("floor_gpu() { for f in /sys/class/kgsl/kgsl-3d0/devfreq/min_freq /sys/class/devfreq/*/min_freq; do ")
                    .append("[ -f \"$f\" ] || continue; m=$(cat \"${f%min_freq}max_freq\" 2>/dev/null); ")
                    .append("[ -n \"$m\" ] && echo \"$m\" > \"$f\" 2>/dev/null; done; }\n");
            s.append("unfloor() { while read f m; do [ -n \"$f\" ] && [ -n \"$m\" ] && echo \"$m\" > \"$f\" 2>/dev/null; done < \"$MIN_BAK\" 2>/dev/null; }\n");
            s.append("if [ ! -s \"$GOV_BAK\" ]; then : > \"$GOV_BAK\"; ")
                    .append("for f in /sys/devices/system/cpu/cpufreq/policy*/scaling_governor ")
                    .append("/sys/class/kgsl/kgsl-3d0/devfreq/governor /sys/class/devfreq/*/governor; do ")
                    .append("[ -f \"$f\" ] && echo \"$f $(cat \"$f\" 2>/dev/null)\" >> \"$GOV_BAK\"; done; fi\n");
            s.append("set_cpu() { for f in /sys/devices/system/cpu/cpufreq/policy*/scaling_governor; do ")
                    .append("[ -f \"$f\" ] || continue; for g in \"$@\"; do ")
                    .append("if grep -qw \"$g\" \"${f%scaling_governor}available_governors\" 2>/dev/null; then echo \"$g\" > \"$f\" 2>/dev/null; break; fi; done; done; }\n");
            s.append("set_gpu() { for f in /sys/class/kgsl/kgsl-3d0/devfreq/governor /sys/class/devfreq/*/governor; do ")
                    .append("[ -f \"$f\" ] || continue; for g in \"$@\"; do ")
                    .append("if grep -qw \"$g\" \"${f%governor}available_governors\" 2>/dev/null; then echo \"$g\" > \"$f\" 2>/dev/null; break; fi; done; done; }\n");
            if (UltraPrefs.PERF_EXTREME.equals(p)) {
                s.append("set_cpu performance schedutil walt\n");
                s.append("set_gpu performance msm-adreno-tz simple_ondemand\n");
                s.append("floor_cpu\nfloor_gpu\n");
                s.append("echo 1 > /proc/sys/kernel/sched_boost 2>/dev/null\n");
                s.append("echo 1024 > /proc/sys/kernel/sched_util_clamp_min 2>/dev/null\n");
                s.append("echo 0 > /proc/sys/kernel/sched_energy_aware 2>/dev/null\n");
            } else if (UltraPrefs.PERF_BALANCED.equals(p)) {
                s.append("set_cpu schedutil walt sched_pixel\n");
                s.append("set_gpu msm-adreno-tz simple_ondemand performance\n");
                s.append("unfloor\n");
                s.append("echo 0 > /proc/sys/kernel/sched_boost 2>/dev/null\n");
                s.append("echo 1 > /proc/sys/kernel/sched_energy_aware 2>/dev/null\n");
            } else if (UltraPrefs.PERF_POWER.equals(p)) {
                s.append("set_cpu powersave conservative schedutil\n");
                s.append("set_gpu powersave simple_ondemand msm-adreno-tz\n");
                s.append("unfloor\n");
            } else {
                s.append("while read f g; do [ -n \"$f\" ] && [ -n \"$g\" ] && echo \"$g\" > \"$f\" 2>/dev/null; done < \"$GOV_BAK\" 2>/dev/null\n");
                s.append("unfloor\n");
            }
        }
        if (UltraPrefs.processPriority(c)) {
            s.append("for pid in $(pidof ").append(pkg).append(" 2>/dev/null); do ")
                    .append("renice -n -8 -p \"$pid\" >/dev/null 2>&1; ")
                    .append("echo -1000 > \"/proc/$pid/oom_score_adj\" 2>/dev/null; done\n");
        }
        s.append("echo PLUS_TUNING_OK\n");
        return s.toString();
    }
}
