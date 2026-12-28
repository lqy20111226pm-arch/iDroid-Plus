// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.plus333;

import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Each device has its own firmware. tools/fwprep/install.go lists the downloadable ones.
 * The iPhone uses files/ itself. Apple Watch, iPad, Mac, Apple TV and HomeView use
 * files/watch/, files/pad/, files/mac/, files/tv/ and files/homeview/. The welcome screen or
 * Settings selects one device at a time and records its model in files/device, absent for the
 * phone.
 */
enum Device {
    PHONE("iPhone14,7", "iPhone 14", "iPhone", "iOS", "27.2.1", "24B156", null,
            "https://updates.cdn-apple.com/2026FallFCS/c88fcdd7-5c0b-4f57-81f3-42fc081327fc/"
                    + "iPhone14,7_27.2.1_24B156_Restore.ipsw",
            11435790353L,
            new String[] {
                    "Firmware/all_flash/DeviceTree.d27ap.im4p",
                    "141-08824-252.dmg",
                    "141-09773-235.dmg.aea",
                    "141-10327-223.dmg.aea"
            },
            // The App cryptex (141-08824-252.dmg) inflates to 16777216 bytes.
            new long[] {51588L, 8965061L, 2415919104L, 8388608000L},
            new long[] {14_487_942_246L, 6_388_701_698L, 10_000_000L, 10_000_000L, 300_000_000L},
            50_000_000_000L, 1170f / 2532f, 1170),
    /** Apple Watch Series 9, 41 mm. Its firmware has no OS cryptex: the shared cache is on the System volume. */
    WATCH("Watch7,1", "Apple Watch Series 9", "Apple Watch", "watchOS", "27.2", "24S118", "watch",
            "https://updates.cdn-apple.com/2026FallFCS/fullrestores/142-48899/8300757E-0764-4393-ACB8-F3B486BF7D19/"
                    + "Watch7,1_27.2_24S118_Restore.ipsw",
            5578255034L,
            new String[] {"Firmware/all_flash/DeviceTree.n207sap.im4p", "141-08453-168.dmg.aea"},
            new long[] {39628L, 5033164800L},
            new long[] {11_201_016_522L, 0L, 10_000_000L, 10_000_000L, 300_000_000L},
            24_000_000_000L, 352f / 430f, 352),
    /**
     * iPad mini (6th generation), Wi-Fi: the phone's chip (A15) and the phone's build of the
     * system, as iPadOS. Its firmware is laid out as the phone's is, OS cryptex and all.
     */
    PAD("iPad14,1", "iPad mini (6th generation)", "iPad", "iPadOS", "27.2.1", "24B156", "pad",
            "https://updates.cdn-apple.com/2026FallFCS/3817acb0-03ca-45b0-9e74-e37622c5d7a6/"
                    + "iPad_Fall_2021_27.2.1_24B156_Restore.ipsw",
            11076975641L,
            new String[] {
                    "Firmware/all_flash/DeviceTree.j310ap.im4p",
                    "141-08824-252.dmg",
                    "141-09336-234.dmg.aea",
                    "141-10472-224.dmg.aea"
            },
            // The ZIP stores 40094 bytes for the tree. fwprep checks its 40079 bytes after inflation.
            // The App cryptex is the phone's image, stored in 8965061 bytes here too.
            new long[] {40094L, 8965061L, 2415919104L, 8053063680L},
            new long[] {14_487_942_246L, 6_388_701_698L, 10_000_000L, 10_000_000L, 300_000_000L},
            50_000_000_000L, 1488f / 2266f, 1488),
    /** MacBook Air (M1, J313AP). Universal macOS 27.2.1 (26B131) IPSW with OS and App cryptexes. */
    MAC("MacBookAir10,1", "MacBook Air", "Mac", "macOS", "27.2.1", "26B131", "mac",
            "https://updates.cdn-apple.com/2026FallFCS/c202a724-db7e-4d56-917b-110aa0226507/"
                    + "UniversalMac_27.2.1_26B131_Restore.ipsw",
            25595954706L,
            new String[] {
                    "Firmware/all_flash/DeviceTree.j313ap.im4p",
                    "141-12233-179.dmg",
                    "141-12293-176.dmg.aea",
                    "141-12228-174.dmg.aea"
            },
            // The tree inflates to 43208 bytes and the App cryptex (141-12233-179.dmg) to 54525952 bytes.
            new long[] {43125L, 32865328L, 2415919104L, 11274289152L},
            new long[] {18_000_000_000L, 6_440_000_000L, 10_000_000L, 10_000_000L, 300_000_000L},
            65_000_000_000L, 16f / 9f, 1920),
    /**
     * Apple HomeView, the square tabletop touchscreen. It runs tvOS with BreadBoard for its
     * home. Its IPSW is laid out as the watch's: the shared cache is on the System volume.
     */
    HOMEVIEW("HomeAccessory17,1", "Apple HomeView", "HomeView", "HomeView Software", "27.3", "24V669", "homeview",
            "https://updates.cdn-apple.com/2026FallFCS/3f1c29a3-3ef4-4b35-b4fd-c3db59a4fe11/"
                    + "HomeAccessory17,1,HomeAccessory17,2_27.3_24V669_Restore.ipsw",
            8534079936L,
            new String[] {"Firmware/all_flash/DeviceTree.j490ap.im4p", "141-74088-081.dmg.aea"},
            new long[] {48783L, 7449083904L},
            new long[] {13_322_605_482L, 0L, 10_000_000L, 10_000_000L, 300_000_000L},
            29_000_000_000L, 1f, 1088),
    /**
     * Apple TV 4K (3rd generation), Wi-Fi. Apple publishes no IPSW of it, only the full OTA
     * update, which is downloaded whole (ota): fwprep takes the device tree out of it too.
     */
    TV("AppleTV14,1", "Apple TV 4K", "Apple TV", "tvOS", "27.3", "24K312", "tv",
            "https://updates.cdn-apple.com/2026FallFCS/a93d10cd-4d00-446a-9de2-b795e2d4c68e/"
                    + "com_apple_MobileAsset_SoftwareUpdate/"
                    + "e5684ea174d0f327dbd3b8ecb297520eb0aa24f6d6d0a79facce1273800e80b3.aea",
            4966055936L,
            new String[] {"e5684ea174d0f327dbd3b8ecb297520eb0aa24f6d6d0a79facce1273800e80b3.aea"},
            new long[] {4966055936L},
            new long[] {11_990_000_000L, 0L, 10_000_000L, 10_000_000L, 300_000_000L},
            26_000_000_000L, 16f / 9f, 3840);

    /** The model, as fwprep's `-device` takes it, and what the guide calls the device and its system. */
    String model, name, kind, system, version, build;
    private final String subdirectory;  // of files/, or null for files/ itself
    String ipswUrl;
    long ipswSize;
    /** The IPSW's members the app downloads, the device tree first, with their sizes in the archive. */
    String[] members;
    long[] sizes;
    /**
     * FirmwareInstall's weights in step order (system, cryptex, cache, registry, data).
     * The cryptex estimate uses the phone's bytes written, excluding dyld symbols and atlas.
     * Unpacking now includes rebasing. Only the final patches remain in the cache step.
     */
    long[] installWeights;
    /** Free storage the whole installation needs (Setup.storageNeededWhole). */
    long storageNeeded;
    /** The panel's shape until the first frame says. */
    float aspect;
    /** The panel's width in its own pixels, likewise. */
    int panelWidth;
    /** The panel's height and ppi in its own pixels (--panel), 0 where unknown. */
    int panelHeight, panelPpi;
    /** A phone the picker chose: its firmware is not one of the tables above (files/iphone.txt). */
    boolean custom;

    Device(String model, String name, String kind, String system, String version, String build, String subdirectory, String ipswUrl,
           long ipswSize, String[] members, long[] sizes, long[] installWeights, long storageNeeded, float aspect, int panelWidth) {
        this.model = model;
        this.name = name;
        this.kind = kind;
        this.system = system;
        this.version = version;
        this.build = build;
        this.subdirectory = subdirectory;
        this.ipswUrl = ipswUrl;
        this.ipswSize = ipswSize;
        this.members = members;
        this.sizes = sizes;
        this.installWeights = installWeights;
        this.storageNeeded = storageNeeded;
        this.aspect = aspect;
        this.panelWidth = panelWidth;
    }

    /** What is downloaded, in all. */
    long downloadTotal() {
        if (sizes == null) return ipswSize;
        long n = 0;
        for (long s : sizes) n += s;
        return n;
    }

    /**
     * Whether the phone's screen has a home button under it: the 16:9 screens have (the SEs,
     * the 8s), the full-screen ones do not. The aspect is the panel's, so a phone the picker
     * chose answers by its own panel too.
     */
    boolean homeButton() {
        float a = panelWidth > 0 && panelHeight > 0 ? panelWidth / (float) panelHeight : aspect;
        return ios() && Math.abs(a - 9f / 16f) < 0.02f;
    }

    /**
     * Whether the device's system is iOS, a phone's or an iPad's: with SpringBoard, the apps
     * of the App Store's kind, and room for iDroid's own daemons, which are built for it.
     */
    boolean ios() {
        return this == PHONE || this == PAD;
    }

    /** Whether the device is an iPhone: the phone's own controls (quick actions, picture in picture). */
    boolean iphone() {
        return this == PHONE;
    }

    /** Whether the device runs tvOS, as an Apple TV and a HomeView do. */
    boolean tvos() {
        return this == TV || this == HOMEVIEW;
    }

    /** Whether the device accepts IPA app installs through idroid-installd. */
    boolean supportsIpa() {
        return ios() || this == TV;
    }

    /** Whether Android's Wi-Fi state feeds this guest's Wi-Fi UI (iOS wifid, macOS airportd). */
    boolean wifiBridge() {
        return ios() || this == MAC;
    }

    /** Whether the firmware is an OTA update, the one member being all of it, and not an IPSW. */
    boolean ota() {
        return this == TV;
    }

    /** The device tree's file name (the download keeps the base name). */
    String deviceTree() {
        if (ota()) return "DeviceTree.j255ap.im4p";
        return members[0].substring(members[0].lastIndexOf('/') + 1);
    }

    /** The App cryptex member name in the IPSW, or null when the firmware has none. */
    String appCryptex() {
        for (String m : members) if (m.endsWith(".dmg")) return m;
        return null;
    }

    /** Where this device's root, firmware and logs are. */
    File home(Context c) {
        if (subdirectory == null) return c.getFilesDir();
        File d = new File(c.getFilesDir(), subdirectory);
        d.mkdirs();
        return d;
    }

    /**
     * The devices in the order the guide and Settings list them: the phone, then the others
     * from the nearest to it to the furthest.
     */
    static Device[] listed() {
        return new Device[] {PHONE, PAD, MAC, WATCH, TV, HOMEVIEW};
    }

    /** Whether this device's firmware is installed (Kernel.hasFirmware, for any device; makes no directory). */
    boolean installed(Context c) {
        File home = subdirectory == null ? c.getFilesDir() : new File(c.getFilesDir(), subdirectory);
        return new File(home, "root/sbin/launchd").exists();
    }

    /**
     * The build the installed root says it is (ProductBuildVersion in its SystemVersion.plist),
     * which an imported or older root can have apart from {@link #build}; null when unknown.
     */
    String installedBuild(Context c) {
        File home = subdirectory == null ? c.getFilesDir() : new File(c.getFilesDir(), subdirectory);
        File plist = new File(home, "root/System/Library/CoreServices/SystemVersion.plist");
        try {
            String xml = new String(java.nio.file.Files.readAllBytes(plist.toPath()), java.nio.charset.StandardCharsets.UTF_8);
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("<key>ProductBuildVersion</key>\\s*<string>([^<]+)</string>").matcher(xml);
            return m.find() ? m.group(1).trim() : null;
        } catch (java.io.IOException | RuntimeException e) {
            return null;
        }
    }

    /** Resolve the same physical panel for the settings preview and both guest renderers. */
    static PhoneDisplay phoneDisplay(Context c, int points, int quality) {
        android.hardware.display.DisplayManager dm = c.getSystemService(android.hardware.display.DisplayManager.class);
        android.view.Display d = dm.getDisplay(android.view.Display.DEFAULT_DISPLAY);
        android.view.Display.Mode mode = d == null ? null : d.getMode();
        int w = mode == null ? 0 : mode.getPhysicalWidth();
        int h = mode == null ? 0 : mode.getPhysicalHeight();
        android.os.PowerManager power = c.getSystemService(android.os.PowerManager.class);
        int longSide = Math.max(w, h);
        int navigation = 0;
        if (mode != null && android.os.Build.VERSION.SDK_INT >= 30
                && c.getSharedPreferences("panel", Context.MODE_PRIVATE).getBoolean(MainActivity.NAV_BAR, false)) {
            navigation = navigationHeight(c, d, longSide);
        }
        return new PhoneDisplay(points, quality, power != null && power.isPowerSaveMode(),
                Math.min(w, h), longSide, navigation);
    }

    /** {@link PhoneDisplay#cameraHole} of this phone, for a picture that begins at the panel's top. */
    @SuppressWarnings("deprecation")
    static String cameraHole(Context c, PhoneDisplay display) {
        android.content.SharedPreferences panel = c.getSharedPreferences("panel", Context.MODE_PRIVATE);
        if (android.os.Build.VERSION.SDK_INT < 29 || panel.getBoolean(MainActivity.STATUS_ROOM, false)) return null;
        android.view.Display d = c.getSystemService(android.hardware.display.DisplayManager.class)
                .getDisplay(android.view.Display.DEFAULT_DISPLAY);
        android.view.DisplayCutout cutout = d == null ? null : d.getCutout();
        if (cutout == null) return null;
        java.util.List<android.graphics.Rect> rects = cutout.getBoundingRects();
        if (rects.size() != 1) return null;
        android.graphics.Point real = new android.graphics.Point();
        d.getRealSize(real);
        if (real.x <= 0 || real.y <= 0) return null;
        android.graphics.RectF hole = new android.graphics.RectF();
        // The rectangles go up to the edge; only the path has the hole's own outline.
        // Rasterize through Region so standalone leading move-to anchors (e.g. "M 0,0 M ..."
        // in OEM cutoutSpec strings) do not pull hole.top down to 0 in Path.computeBounds().
        android.graphics.Path outline = android.os.Build.VERSION.SDK_INT >= 31 ? cutout.getCutoutPath() : null;
        if (outline != null) {
            android.graphics.Region region = new android.graphics.Region();
            if (region.setPath(outline, new android.graphics.Region(0, 0, real.x, real.y))) {
                hole.set(region.getBounds());
            } else {
                hole.set(rects.get(0));
            }
        } else {
            hole.set(rects.get(0));
        }
        // Without a --phone-display option iOS has the iPhone 14's screen.
        int width = display == null ? 1170 : display.width, height = display == null ? 2532 : display.height;
        // Pixel-perfect, a smaller picture has a margin all around it.
        if (width < Math.min(real.x, real.y) && c.getSharedPreferences(PhoneDisplay.PREFS, Context.MODE_PRIVATE)
                .getBoolean(PhoneDisplay.PIXEL_PERFECT, false)) return null;
        return PhoneDisplay.cameraHole(width, height, display == null ? 3 : display.scale,
                navigationRoom(c, d, Math.max(real.x, real.y)), d.getRotation(), real.x, real.y,
                hole.left, hole.top, hole.right, hole.bottom);
    }

    /** What a navigation bar that stays shown takes of `longSide` pixels, or 0. */
    private static int navigationRoom(Context c, android.view.Display display, int longSide) {
        return android.os.Build.VERSION.SDK_INT >= 30
                && c.getSharedPreferences("panel", Context.MODE_PRIVATE).getBoolean(MainActivity.NAV_BAR, false)
                ? navigationHeight(c, display, longSide) : 0;
    }

    /** The persistent navigation bar in physical pixels, independent of transient visibility. */
    @android.annotation.TargetApi(30)
    private static int navigationHeight(Context c, android.view.Display display, int longSide) {
        try {
            // Kernel boots with an application context. Window metrics need a visual
            // context for the phone display even if Settings is on another display.
            Context window = c instanceof android.app.Activity && c.getDisplay() != null
                    && c.getDisplay().getDisplayId() == display.getDisplayId() ? c
                    : c.createDisplayContext(display).createWindowContext(
                            android.view.WindowManager.LayoutParams.TYPE_APPLICATION, null);
            android.view.WindowMetrics metrics = window.getSystemService(android.view.WindowManager.class)
                    .getMaximumWindowMetrics();
            android.graphics.Rect bounds = metrics.getBounds();
            android.graphics.Insets nav = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                    android.view.WindowInsets.Type.navigationBars());
            int extent = Math.max(bounds.width(), bounds.height());
            int bar = Math.max(nav.bottom, Math.max(nav.left, nav.right));
            return extent > 0 ? Math.round((float) bar * longSide / extent) : 0;
        } catch (IllegalArgumentException | IllegalStateException unavailable) {
            return 0;
        }
    }

    /** Display metrics {widthPixels, heightPixels, densityDpi} for a specific display (or resources fallback). */
    @SuppressWarnings("deprecation")
    private static int[] displayMetrics(Context c, android.view.Display disp) {
        android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
        int rawW, rawH;
        if (disp != null) {
            disp.getRealMetrics(dm);
            android.view.Display.Mode mode = disp.getMode();
            if (mode != null && mode.getPhysicalWidth() > 0 && mode.getPhysicalHeight() > 0) {
                rawW = mode.getPhysicalWidth();
                rawH = mode.getPhysicalHeight();
            } else {
                rawW = dm.widthPixels;
                rawH = dm.heightPixels;
            }
        } else {
            dm = c.getResources().getDisplayMetrics();
            rawW = dm.widthPixels;
            rawH = dm.heightPixels;
        }
        return new int[] {rawW, rawH, dm.densityDpi};
    }

    /** Target display metrics {widthPixels, heightPixels, densityDpi} for macOS. */
    static int[] macTargetDisplayMetrics(Context c) {
        android.hardware.display.DisplayManager dman = c.getSystemService(android.hardware.display.DisplayManager.class);
        android.view.Display disp = MacExternalDisplay.pickBootDisplay(c);
        if (disp == null && dman != null) disp = dman.getDisplay(android.view.Display.DEFAULT_DISPLAY);
        return displayMetrics(c, disp);
    }

    /** Built-in display metrics {widthPixels, heightPixels, densityDpi} for local macOS Settings. */
    static int[] macLocalDisplayMetrics(Context c) {
        android.hardware.display.DisplayManager dman = c.getSystemService(android.hardware.display.DisplayManager.class);
        android.view.Display disp = dman != null ? dman.getDisplay(android.view.Display.DEFAULT_DISPLAY) : null;
        return displayMetrics(c, disp);
    }

    /** Optional max width cap for the local macOS display (0 = Auto / up to 2560 px). */
    enum MacResolutionCap {
        AUTO(0),
        W1920(1920),
        W1600(1600),
        W1440(1440),
        W1280(1280);

        private static final String PREF = "mac_local_max_width";
        final int maxWidth;

        MacResolutionCap(int maxWidth) {
            this.maxWidth = maxWidth;
        }

        static MacResolutionCap fromMaxWidth(int maxWidth) {
            for (MacResolutionCap cap : values()) if (cap.maxWidth == maxWidth) return cap;
            return AUTO;
        }

        static MacResolutionCap current(Context c) {
            String saved = c.getSharedPreferences("panel", Context.MODE_PRIVATE).getString(PREF, AUTO.name());
            try { return valueOf(saved); }
            catch (IllegalArgumentException e) { return AUTO; }
        }

        void save(Context c) {
            c.getSharedPreferences("panel", Context.MODE_PRIVATE).edit().putString(PREF, name()).apply();
        }
    }

    /** Preferred orientation for the local macOS display. */
    enum MacOrientation {
        LANDSCAPE(R.string.settings_mac_orientation_landscape),
        PORTRAIT(R.string.settings_mac_orientation_portrait);

        private static final String PREF = "mac_local_orientation";
        final int label;

        MacOrientation(int label) {
            this.label = label;
        }

        static MacOrientation current(Context c) {
            String saved = c.getSharedPreferences("panel", Context.MODE_PRIVATE).getString(PREF, LANDSCAPE.name());
            try { return valueOf(saved); }
            catch (IllegalArgumentException e) { return LANDSCAPE; }
        }

        void save(Context c) {
            c.getSharedPreferences("panel", Context.MODE_PRIVATE).edit().putString(PREF, name()).apply();
        }
    }

    /** Display geometry (w, h, ppi) for macOS matching this Android screen's aspect ratio. */
    static int[] macPanelGeometry(Context c) {
        android.view.Display external = MacExternalDisplay.pickBootDisplay(c);
        int[] dm = external != null ? displayMetrics(c, external) : macLocalDisplayMetrics(c);
        boolean portrait = external == null && MacOrientation.current(c) == MacOrientation.PORTRAIT;
        return MacDesktop.resolvePanelGeometry(
                MacDesktopPrefs.load(c), external != null, MacResolutionCap.current(c).maxWidth,
                dm[0], dm[1], dm[2], portrait);
    }

    /**
     * The guide's words are about iOS on an iPhone; for another device they name its system
     * and it instead (styles kept), and an OTA update where that is what its firmware is.
     */
    CharSequence words(CharSequence text) {
        if (this == PHONE || text == null) return text;
        android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder(text);
        String[][] swaps = {{PHONE.name, name}, {PHONE.kind, kind}, {PHONE.system, system}, {"IPSW", ota() ? "OTA" : "IPSW"}};
        for (String[] swap : swaps)
            for (int at = 0; (at = b.toString().indexOf(swap[0], at)) >= 0; at += swap[1].length())
                b.replace(at, at + swap[0].length(), swap[1]);
        return b;
    }

    private static volatile Device current;

    private static File choice(Context c) {
        return new File(c.getFilesDir(), "device");
    }

    /** The device the app is now. */
    static Device current(Context c) {
        if (WatchActivity.companion) return WATCH;
        Device d = current;
        if (d != null) return d;
        current = selected(c);
        return current;
    }

    static Device selected(Context c) {
        Device d = PHONE;
        try {
            String name = new String(Files.readAllBytes(choice(c).toPath()), StandardCharsets.UTF_8).trim();
            for (Device x : values()) if (x.model.equals(name)) d = x;
        } catch (IOException e) {
            // no choice made: the phone
        }
        return d;
    }

    /** Makes the app this device from now on; through Kernel.switchTo, which ends the one that runs. */
    static void select(Context c, Device d) {
        try {
            if (d == PHONE) Files.deleteIfExists(choice(c).toPath());
            else Files.write(choice(c).toPath(), d.model.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            android.util.Log.w("iDroid", "cannot keep the choice of device", e);
            return;
        }
        current = d;
    }

    // ---- the phone the picker chooses (Device.MODELS, assets/ipsw.txt) ----

    static final String[][] MODELS = {
            {"iPhone14,3", "iPhone 13 Pro Max", "1284x2778@458", "a15"},
            {"iPhone14,6", "iPhone SE (3rd generation)", "1125x2001@489", "a15"},
            {"iPhone14,7", "iPhone 14", "1170x2532@460", "a15"},
            {"iPhone14,8", "iPhone 14 Plus", "1284x2778@458", "a15"},
            {"iPhone15,2", "iPhone 14 Pro", "1179x2556@460", "a16"},
            {"iPhone15,3", "iPhone 14 Pro Max", "1290x2796@460", "a16"},
    };

    /** The chip each model id names, for the kernel's --chip. */
    static String[] modelRow(String model) {
        for (String[] row : MODELS) if (row[0].equals(model)) return row;
        return null;
    }

    static String chipOf(String model) {
        String[] row = modelRow(model);
        return row == null ? "" : row[3];
    }

    /** {width, height, ppi} of the model's own screen, or null when it has none. */
    int[] panelSize() {
        if (panelWidth <= 0) return null;
        int h = panelHeight > 0 ? panelHeight : Math.round(panelWidth / aspect);
        int ppi = panelPpi > 0 ? panelPpi : this == PAD ? 326 : panelWidth >= 1000 ? 460 : 326;
        return new int[] {panelWidth, h, ppi};
    }

    /** The pixels drawn per point on the model's own screen: 2 on an SE's 750-wide panel. */
    int panelScale() {
        return panelWidth >= 1000 ? 3 : 2;
    }

    /** "750x1334@326" -> {750, 1334, 326}. */
    static int[] parsePanel(String spec) {
        if (spec == null) return null;
        int x = spec.indexOf('x'), at = spec.indexOf('@');
        if (x < 0 || at < 0) return null;
        try {
            return new int[] {Integer.parseInt(spec.substring(0, x).trim()),
                    Integer.parseInt(spec.substring(x + 1, at).trim()),
                    Integer.parseInt(spec.substring(at + 1).trim())};
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** files/iphone.txt: the phone the picker chose, in place of the built-in one. */
    static File customFile(Context c) {
        return new File(c.getFilesDir(), "iphone.txt");
    }

    private static volatile boolean customRead;

    /** Applies files/iphone.txt to PHONE once: model, version, build, firmware, panel. */
    private static void readCustom(Context c) {
        if (customRead) return;
        customRead = true;
        File f = customFile(c);
        if (!f.isFile()) return;
        String model = null, version = null, build = null, url = null, panel = null;
        String[] members = null;
        long[] sizes = null;
        long bytes = 0;
        try {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String k = line.substring(0, eq).trim(), v = line.substring(eq + 1).trim();
                switch (k) {
                    case "model": model = v; break;
                    case "version": version = v; break;
                    case "build": build = v; break;
                    case "url": url = v; break;
                    case "panel": panel = v; break;
                    case "bytes": try { bytes = Long.parseLong(v); } catch (NumberFormatException ignored) { } break;
                    case "members": if (!v.isEmpty()) members = v.split(";"); break;
                    case "sizes": {
                        if (!v.isEmpty()) {
                            String[] parts = v.split(",");
                            long[] ss = new long[parts.length];
                            try { for (int i = 0; i < parts.length; i++) ss[i] = Long.parseLong(parts[i].trim()); }
                            catch (NumberFormatException e) { ss = null; }
                            sizes = ss;
                        }
                        break;
                    }
                    default: break;
                }
            }
        } catch (IOException e) {
            android.util.Log.w("iDroid", "cannot read files/iphone.txt", e);
            return;
        }
        if (model == null || model.isEmpty() || url == null || url.isEmpty()) return;
        String[] row = modelRow(model);
        PHONE.model = model;
        PHONE.name = row != null ? row[1] : model;
        PHONE.version = version == null || version.isEmpty() ? "?" : version;
        PHONE.build = build == null ? "" : build;
        PHONE.ipswUrl = url;
        PHONE.ipswSize = bytes;
        // Until the archive is read (FirmwareDownload.plan()) nothing here has the members:
        // the file keeps them once that ran, so a later boot has them without the network.
        PHONE.members = members;
        PHONE.sizes = sizes;
        PHONE.installWeights = null;   // FirmwareInstall.weightsOf estimates them from ipswSize
        PHONE.storageNeeded = 50_000_000_000L;
        PHONE.custom = true;
        // A model in the table draws at the table's size: what an older install recorded for it
        // (the SE's 750 x 1334 before 730) is not a choice the user made.
        String spec = row != null ? row[2] : panel != null ? panel : "";
        int[] geom = parsePanel(spec);
        if (geom != null) {
            PHONE.panelWidth = geom[0];
            PHONE.panelHeight = geom[1];
            PHONE.panelPpi = geom[2];
            PHONE.aspect = geom[0] / (float) geom[1];
        }
    }

    /** Keeps the members the download's archive gave into files/iphone.txt, for the next boot. */
    static void saveMembers(Context c) {
        if (!PHONE.custom || PHONE.members == null || PHONE.sizes == null) return;
        StringBuilder ms = new StringBuilder();
        for (int i = 0; i < PHONE.members.length; i++) {
            if (i > 0) ms.append(';');
            ms.append(PHONE.members[i]);
        }
        StringBuilder ss = new StringBuilder();
        for (int i = 0; i < PHONE.sizes.length; i++) {
            if (i > 0) ss.append(',');
            ss.append(PHONE.sizes[i]);
        }
        String spec = PHONE.panelWidth + "x" + PHONE.panelHeight + "@" + PHONE.panelPpi;
        String text = "model=" + PHONE.model + "\nversion=" + PHONE.version + "\nbuild=" + PHONE.build
                + "\nbytes=" + PHONE.ipswSize + "\nurl=" + PHONE.ipswUrl + "\npanel=" + spec
                + "\nmembers=" + ms + "\nsizes=" + ss + "\n";
        try {
            Files.write(customFile(c).toPath(), text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            android.util.Log.w("iDroid", "cannot write files/iphone.txt", e);
        }
    }

    /** Chooses another phone: written to files/iphone.txt, read on the next start (and here). */
    static void selectPhone(Context c, String model, String version, String build, long bytes, String url) {
        String[] row = modelRow(model);
        String panel = row != null ? row[2] : "";
        String text = "model=" + model + "\nversion=" + version + "\nbuild=" + build
                + "\nbytes=" + bytes + "\nurl=" + url + "\npanel=" + panel + "\n";
        try {
            Files.write(customFile(c).toPath(), text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            android.util.Log.w("iDroid", "cannot write files/iphone.txt", e);
            return;
        }
        customRead = false;
        readCustom(c);
        current = PHONE;
    }
}
