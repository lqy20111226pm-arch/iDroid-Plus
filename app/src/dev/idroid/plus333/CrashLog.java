// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.plus333;

import android.content.Context;
import android.os.Process;
import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Records an uncaught exception of the Android app process to a timestamped file under
 * the app's private files directory, then hands off to the previously installed handler.
 *
 * This layer only preserves evidence: it does not diagnose a root cause, and it never
 * replaces the previous handler, so the system's default crash dialog still runs after
 * the record is written. Every step here is defensive: a failure inside the recorder
 * must not mask the original exception.
 */
final class CrashLog {
    private static final String TAG = "iDroid";
    private static final AtomicBoolean installed = new AtomicBoolean(false);

    private CrashLog() { }

    static void install(Context context) {
        if (!installed.compareAndSet(false, true)) return;
        final Context app = context.getApplicationContext();
        final File dir = new File(app.getFilesDir(), "crashes");
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            FileWriter writer = null;
            try {
                if (!dir.exists() && !dir.mkdirs()) {
                    Log.e(TAG, "CrashLog: cannot create " + dir.getAbsolutePath());
                    handOff(previous, thread, throwable);
                    return;
                }
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.US).format(new Date());
                File out = new File(dir, "crash-" + Process.myPid() + "-" + stamp + ".txt");
                StringWriter body = new StringWriter();
                PrintWriter printer = new PrintWriter(body);
                printer.println("iDroid Plus 333 uncaught exception");
                printer.println("thread=" + thread.getName() + " pid=" + Process.myPid()
                        + " time=" + new Date().toString());
                printer.println("package=" + app.getPackageName());
                throwable.printStackTrace(printer);
                printer.flush();
                writer = new FileWriter(out);
                writer.write(body.toString());
                writer.flush();
                Log.e(TAG, "uncaught exception recorded at " + out.getAbsolutePath(), throwable);
            } catch (Throwable recorderFailure) {
                Log.e(TAG, "CrashLog failed to record the exception", recorderFailure);
            } finally {
                handOff(previous, thread, throwable);
            }
        });
    }

    private static void handOff(Thread.UncaughtExceptionHandler previous, Thread thread, Throwable throwable) {
        if (previous != null) previous.uncaughtException(thread, throwable);
    }
}
