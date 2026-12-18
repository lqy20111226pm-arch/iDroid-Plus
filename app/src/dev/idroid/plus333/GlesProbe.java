// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.plus333;

import android.content.Context;

import java.io.File;

/**
 * Read-only EGL/GLES diagnostic for hosts where Vulkan cannot expose a usable device. This probe
 * records whether the system EGL implementation can initialize a default display; it does not
 * replace the Vulkan host or translate Metal commands to OpenGL.
 */
final class GlesProbe {
    private static final boolean LOADED = DisplayLink.LOADED || loadPanel();

    private static boolean loadPanel() {
        try {
            System.loadLibrary("idroidpanel");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private GlesProbe() {}

    static String summary(Context c) {
        if (c == null) return "context unavailable";
        if (!LOADED) return "panel library unavailable";
        boolean native64 = filesPresent(new File("/system/lib64/libEGL.so"), new File("/system/lib64/libGLESv2.so"));
        boolean native32 = filesPresent(new File("/system/lib/libEGL.so"), new File("/system/lib/libGLESv2.so"));
        if (!native64 && !native32) return "EGL/GLES libraries missing";
        try {
            String probe = nativeProbe();
            return probe == null || probe.isEmpty() ? "EGL/GLES libraries present; context probe unavailable" : probe;
        } catch (Throwable t) {
            return "EGL/GLES libraries present; native probe unavailable";
        }
    }

    static boolean filesPresent(File... files) {
        if (files == null) return false;
        for (File f : files) {
            if (f == null || !f.isFile()) return false;
        }
        return true;
    }

    private static native String nativeProbe();
}
