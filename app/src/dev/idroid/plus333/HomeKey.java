// SPDX-License-Identifier: GPL-3.0-or-later
// Modified for OpenDroid, 2026-12 (see NOTICE.md).

package dev.idroid.plus333;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.function.Supplier;

/**
 * The Home button an iPhone SE has under its screen, drawn at the bottom of this one: a ring
 * that holds Home pressed in iOS for as long as the finger is on it, and releases it after.
 *
 * The timing is the button's own, not this app's judgement: iOS counts the clicks. One tap is
 * one press, two taps two presses — the switcher — and a hold past half a second is Siri, which
 * iOS opens by itself while the press is still down. Nothing here sends a press iOS did not get
 * from a finger, which is what made the old double tap open the switcher and close it again.
 */
final class HomeKey extends View {
    static final String PREFS = "home-key", SIZE = "size";  // percent of the button's own size
    static final int[] SIZES = {100, 125, 150, 175, 200};
    private static final int DEFAULT_SIZE = 200;  // twice the drawn one, unless the settings say
    private static final int RISE_DP = 10;        // lifted off the screen's bottom edge
    private static final float DIAMETER_OF_WIDTH = 0.21f;  // of the panel's width
    /** A real button never clicks faster than this; iOS drops a press shorter than it. */
    private static final long MIN_PRESS_MS = 70;
    /** Held this long, the phone answers with Siri (its own press-and-hold). */
    private static final long LONG_PRESS_MS = 550;

    private final Supplier<PanelLink> link;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable release = this::sendUp;
    private final Runnable siriHint = this::siriHeld;
    private final float density;
    private final float factor;  // 1.0 at the size Apple's is; the setting takes it to 2.0
    private boolean held;
    private boolean downSent;
    private long downAt;

    private HomeKey(Context context, Supplier<PanelLink> link) {
        super(context);
        this.link = link;
        density = getResources().getDisplayMetrics().density;
        factor = size(getContext()) / 100f;
        setContentDescription(context.getString(R.string.home_key));
        setClickable(true);
        setFocusable(false);
    }

    /** The button's size in percent of the drawn one: 100 unless the settings say otherwise. */
    static int size(Context c) {
        int size = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(SIZE, DEFAULT_SIZE);
        for (int s : SIZES) if (s == size) return s;
        return DEFAULT_SIZE;
    }

    /** The panel with the button at the bottom of the screen, over it. */
    static View wrap(PanelView panel, Supplier<PanelLink> link) {
        FrameLayout all = new FrameLayout(panel.getContext());
        // The view that got the first finger keeps the whole gesture, even over the button.
        all.setMotionEventSplittingEnabled(false);
        all.addView(panel);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        float density = panel.getResources().getDisplayMetrics().density;
        int rise = Math.round(RISE_DP * density);
        place.bottomMargin = rise;
        View key = new HomeKey(panel.getContext(), link);
        all.addView(key, place);
        // The screen keeps the whole window, so that the panel is centered in it and its
        // letterbox is the same at both ends: the room the system's bar takes goes to the
        // button's own margin instead of to padding around the panel.
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            all.setOnApplyWindowInsetsListener((v, insets) -> {
                int nav = insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) key.getLayoutParams();
                params.bottomMargin = rise + nav;
                key.setLayoutParams(params);
                return insets;
            });
        }
        return all;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        if (width <= 0) width = getResources().getDisplayMetrics().widthPixels;
        int size = Math.round(Math.min(width * DIAMETER_OF_WIDTH, 30 * density) * factor);
        int room = Math.round(size + 12 * density);  // the ring, and the screen's very bottom
        setMeasuredDimension(room, room);
    }

    @Override
    protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float r = Math.min(getWidth(), getHeight()) / 2f - 6 * density;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x40000000);
        c.drawCircle(cx, cy, r, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth((held ? 2.5f : 1.5f) * density);
        paint.setColor(held ? 0xCCFFFFFF : 0x80FFFFFF);
        c.drawCircle(cx, cy, r - 0.75f * density, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // A release still queued from a tap that was too short goes first, so the phone
                // never sees two presses without a release between them.
                if (downSent) sendUp();
                held = true;
                downAt = SystemClock.uptimeMillis();
                sendDown();
                handler.postDelayed(siriHint, LONG_PRESS_MS);
                invalidate();
                return true;
            case MotionEvent.ACTION_CANCEL:
                held = false;
                handler.removeCallbacks(siriHint);
                releaseNow();
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                held = false;
                handler.removeCallbacks(siriHint);
                long press = SystemClock.uptimeMillis() - downAt;
                invalidate();
                if (press >= LONG_PRESS_MS) {
                    // Siri is already up: the phone opened it while the press was held.
                    releaseNow();
                } else {
                    // Keep the press down to the shortest length a real button has, then let go.
                    handler.removeCallbacks(release);
                    long wait = MIN_PRESS_MS - press;
                    if (wait > 0) handler.postDelayed(release, wait);
                    else sendUp();
                }
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                performClick();
                return true;
        }
        return super.onTouchEvent(e);
    }

    @Override
    public boolean performClick() {
        super.performClick();  // what accessibility asks for: the same press
        return true;
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null);
        if (downSent) sendUp();
        super.onDetachedFromWindow();
    }

    /** The finger has stayed past the phone's hold: a click of the motor, as the button does. */
    private void siriHeld() {
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    private void sendDown() {
        PanelLink l = link.get();
        downSent = true;
        if (l != null) l.key(PanelLink.USAGE_HOME, true);
    }

    private void sendUp() {
        handler.removeCallbacks(release);
        if (!downSent) return;
        downSent = false;
        PanelLink l = link.get();
        if (l != null) l.key(PanelLink.USAGE_HOME, false);
    }

    private void releaseNow() {
        handler.removeCallbacks(release);
        sendUp();
    }
}