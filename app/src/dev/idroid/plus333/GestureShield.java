// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.plus333;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

/**
 * Edge gesture shield borrowed from the iDroidUltra/FruitFrame project. The two transparent
 * strips swallow Android's left and right back swipes while the panel is in front; the volume
 * up and volume down chord toggles the locked strips. This fork keeps the preference in the
 * panel store and does not require Xposed, Root, or a guest-side injection.
 */
final class GestureShield {
    private static final String TAG = "iDroidGestureShield";
    private static final String ENABLED = "gesture_shield";
    private static final String LOCKED = "gesture_locked";

    private static View leftView;
    private static View rightView;
    private static WindowManager wm;
    private static boolean attached;
    private static volatile boolean locked;
    private static boolean upDown;
    private static boolean downDown;
    private static boolean chord;

    private GestureShield() {
    }

    static boolean enabled(Context context) {
        return prefs(context).getBoolean(ENABLED, false);
    }

    static boolean isLocked() {
        return locked;
    }

    static void sync(Activity activity) {
        Context context = activity.getApplicationContext();
        if (!enabled(context)) {
            detach();
            return;
        }
        locked = prefs(context).getBoolean(LOCKED, false);
        if (!locked) {
            detach();
            return;
        }
        attach(activity);
    }

    static void onPause() {
        detach();
    }

    static void setEnabled(Activity activity, boolean want) {
        Context context = activity.getApplicationContext();
        prefs(context).edit().putBoolean(ENABLED, want).putBoolean(LOCKED, want).apply();
        locked = want;
        if (want) attach(activity);
        else detach();
        Toast.makeText(activity, want ? R.string.settings_gesture_shield_on : R.string.settings_gesture_shield_off,
                Toast.LENGTH_SHORT).show();
    }

    static void setLocked(Activity activity, boolean want) {
        locked = want;
        prefs(activity.getApplicationContext()).edit().putBoolean(LOCKED, want).apply();
        if (want) attach(activity);
        else detach();
        Toast.makeText(activity, want ? R.string.settings_gesture_shield_on : R.string.settings_gesture_shield_off,
                Toast.LENGTH_SHORT).show();
    }

    static void toggle(Activity activity) {
        setLocked(activity, !locked);
    }

    /**
     * Returns true when the volume chord was consumed before MainActivity forwards the volume
     * key to the guest.
     */
    static boolean handleKey(Activity activity, KeyEvent event) {
        if (!enabled(activity) || Device.current(activity) == Device.MAC) return false;
        int keyCode = event.getKeyCode();
        if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        boolean up = keyCode == KeyEvent.KEYCODE_VOLUME_UP;
        int action = event.getAction();
        if (action == KeyEvent.ACTION_DOWN) {
            if (chord) return true;
            if (up) upDown = true;
            else downDown = true;
            if (upDown && downDown) {
                chord = true;
                toggle(activity);
                return true;
            }
            return false;
        }
        if (action == KeyEvent.ACTION_UP) {
            if (up) upDown = false;
            else downDown = false;
            if (chord) {
                if (!upDown && !downDown) chord = false;
                return true;
            }
        }
        return false;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("panel", Context.MODE_PRIVATE);
    }

    private static void attach(Activity activity) {
        if (attached) return;
        Context context = activity.getApplicationContext();
        if (!Settings.canDrawOverlays(context)) return;
        attachNow(context);
    }

    private static void attachNow(Context context) {
        if (attached) return;
        try {
            wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return;
            int width = Math.max(8, Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 22f,
                    context.getResources().getDisplayMetrics())));
            leftView = makeStrip(context);
            rightView = makeStrip(context);
            WindowManager.LayoutParams left = new WindowManager.LayoutParams(
                    width, WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                            | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT);
            left.gravity = Gravity.TOP | Gravity.START;
            if (Build.VERSION.SDK_INT >= 28) left.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            WindowManager.LayoutParams right = new WindowManager.LayoutParams(
                    width, WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                            | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT);
            right.gravity = Gravity.TOP | Gravity.END;
            if (Build.VERSION.SDK_INT >= 28) right.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            wm.addView(leftView, left);
            wm.addView(rightView, right);
            attached = true;
        } catch (Throwable e) {
            Log.w(TAG, "cannot attach edge shield", e);
            detach();
        }
    }

    private static View makeStrip(Context context) {
        View view = new View(context);
        view.setBackgroundColor(Color.TRANSPARENT);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        view.setOnTouchListener((strip, event) -> true);
        return view;
    }

    private static void detach() {
        if (!attached) return;
        try {
            if (wm != null && leftView != null) wm.removeViewImmediate(leftView);
        } catch (Throwable ignored) {
        }
        try {
            if (wm != null && rightView != null) wm.removeViewImmediate(rightView);
        } catch (Throwable ignored) {
        }
        leftView = null;
        rightView = null;
        attached = false;
    }
}
