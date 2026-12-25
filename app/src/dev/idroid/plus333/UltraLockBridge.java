package dev.idroid.plus333;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicBoolean;

/** Guest lock and 2D face request watcher. It does not replace the existing host LockScreen or PIN. */
final class UltraLockBridge {
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private UltraLockBridge() { }

    static void start(Context context) {
        final Context app = context.getApplicationContext();
        if (!STARTED.compareAndSet(false, true)) return;
        Thread t = new Thread(() -> loop(app), "plus333-ultra-lock");
        t.setDaemon(true);
        t.start();
    }

    private static void loop(Context app) {
        while (true) {
            try {
                File root = UltraLockStore.guestRoot(app);
                UltraLockStore.ensureConfig(app, root);
                handleFace(app, root);
                handleEnroll(app, root);
                handleClearFace(app, root);
                handleHostRequest(app, root);
                handleRefresh(app, root);
                Thread.sleep(300);
            } catch (InterruptedException e) {
                return;
            } catch (Throwable e) {
                try { Thread.sleep(1000); } catch (InterruptedException ie) { return; }
            }
        }
    }

    private static String read(File f) {
        try {
            if (!f.isFile()) return null;
            return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
        } catch (Throwable e) {
            return null;
        }
    }

    private static void handleFace(Context app, File root) {
        File req = UltraLockStore.file(root, UltraLockStore.FACE_REQ);
        if (req == null || !req.isFile()) return;
        req.delete();
        if (app.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            UltraLockStore.writeText(UltraLockStore.file(root, UltraLockStore.FACE_RES), "no-permission\n");
            return;
        }
        FaceLite.verify(app, (ok, message, score) -> MAIN.post(() -> {
            UltraLockStore.setFaceReady(root, ok);
            UltraLockStore.writeText(UltraLockStore.file(root, UltraLockStore.FACE_RES),
                    (ok ? "ok" : "fail") + " " + message + "\n");
        }));
    }

    private static void handleEnroll(Context app, File root) {
        File req = UltraLockStore.file(root, UltraLockStore.ENROLL_REQ);
        if (req == null || !req.isFile()) return;
        req.delete();
        if (app.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            UltraLockStore.writeText(UltraLockStore.file(root, UltraLockStore.ENROLL_RES), "no-permission\n");
            return;
        }
        FaceLite.enroll(app, (ok, message, score) -> MAIN.post(() -> {
            UltraLockStore.setFaceReady(root, ok);
            UltraPrefs.setFaceEnabled(app, ok);
            UltraLockStore.writeText(UltraLockStore.file(root, UltraLockStore.ENROLL_RES),
                    (ok ? "ok" : "fail") + " " + message + "\n");
        }));
    }

    private static void handleClearFace(Context app, File root) {
        File req = UltraLockStore.file(root, UltraLockStore.FACE_CLEAR_REQ);
        if (req == null || !req.isFile()) return;
        req.delete();
        FaceLite.clearTemplate(app);
        UltraLockStore.setFaceReady(root, false);
        UltraPrefs.setFaceEnabled(app, false);
        UltraLockStore.writeText(UltraLockStore.file(root, UltraLockStore.FACE_CLEAR_RES), "cleared\n");
    }

    private static void handleHostRequest(Context app, File root) {
        File req = UltraLockStore.file(root, UltraLockStore.HOST_LOCK_REQ);
        if (req == null || !req.isFile()) return;
        String action = read(req);
        req.delete();
        if ("unlock".equals(action) || "clear".equals(action)) {
            UltraLockStore.clearHostLockActive(root);
            return;
        }
        if (UltraPrefs.hostLockSync(app)) UltraLockStore.requestHostLock(root);
    }

    private static void handleRefresh(Context app, File root) {
        File req = UltraLockStore.file(root, UltraLockStore.REFRESH_REQ);
        if (req == null || !req.isFile()) return;
        req.delete();
        File res = UltraLockStore.file(root, UltraLockStore.STATE);
        UltraLockStore.writeText(res, UltraLockStore.isGuestLocked(root) ? "locked\n" : "unlocked\n");
    }
}
