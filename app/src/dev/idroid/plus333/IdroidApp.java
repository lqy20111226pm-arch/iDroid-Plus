// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.plus333;

import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

/**
 * Gives the application context the language chosen in Settings (AppLanguage) and starts the
 * optional privilege backend listener without blocking startup.
 */
public final class IdroidApp extends Application {
    private volatile String localizedTag = "";
    private volatile Context localized;

    @Override
    public void onCreate() {
        super.onCreate();
        CrashLog.install(this);
        HostPrivilege.init(this);
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        // Non-essential Android-side caches are trimmed first under pressure; guest Poster and
        // Widget textures live in their own processes and are reclaimed by the guest jetsam.
        String reason;
        if (level >= TRIM_MEMORY_COMPLETE) reason = "complete";
        else if (level >= TRIM_MEMORY_MODERATE) reason = "moderate";
        else if (level >= TRIM_MEMORY_BACKGROUND) reason = "background";
        else reason = "running";
        Log.i("iDroid", "trim memory level=" + level + " (" + reason + ")");
    }

    @Override
    public Resources getResources() {
        String tag = AppLanguage.saved(this);
        if (tag.isEmpty()) return super.getResources();
        Context c = localized;
        if (c == null || !tag.equals(localizedTag)) {
            synchronized (this) {
                if (localized == null || !tag.equals(localizedTag)) {
                    localized = AppLanguage.wrap(getBaseContext(), tag);
                    localizedTag = tag;
                }
                c = localized;
            }
        }
        return c.getResources();
    }
}
