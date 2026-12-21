// Modified for OpenDroid, 2026-12 (see NOTICE.md).
package dev.idroid.plus333;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** assets/ipsw.txt: the firmwares each model can install — "model|version|build|bytes|url". */
final class Ipsw {

    private static volatile Map<String, List<Entry>> table;

    private Ipsw() {
    }

    static final class Entry {
        final String version, build, url;
        final long bytes;

        Entry(String version, String build, long bytes, String url) {
            this.version = version;
            this.build = build;
            this.bytes = bytes;
            this.url = url;
        }

        String label() {
            return version + " (" + build + ")" + (bytes > 0 ? " · " + Setup.bytes(bytes) : "");
        }
    }

    private static Map<String, List<Entry>> load(Context c) {
        Map<String, List<Entry>> t = table;
        if (t != null) return t;
        Map<String, List<Entry>> map = new LinkedHashMap<>();
        try (InputStream in = c.getAssets().open("ipsw.txt");
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] f = line.split("\\|");
                if (f.length < 5) continue;
                try {
                    map.computeIfAbsent(f[0].trim(), k -> new ArrayList<>())
                            .add(new Entry(f[1].trim(), f[2].trim(), Long.parseLong(f[3].trim()), f[4].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (IOException e) {
            Log.w("iDroid", "no assets/ipsw.txt: the model page takes an address", e);
        }
        table = map;
        return map;
    }

    static List<Entry> of(Context c, String model) {
        List<Entry> l = load(c).get(model);
        return l == null ? new ArrayList<>() : l;
    }

    static Entry find(Context c, String model, String version) {
        for (Entry e : of(c, model)) if (e.version.equals(version)) return e;
        return null;
    }

    static boolean has(Context c, String model) {
        return !of(c, model).isEmpty();
    }

    /** "27.2.1" -> {27, 2, 1}, so the newest is last. */
    static int[] version(String v) {
        String[] parts = v.toLowerCase(Locale.ROOT).split("\\.");
        int[] n = new int[3];
        for (int i = 0; i < n.length && i < parts.length; i++)
            try {
                n[i] = Integer.parseInt(parts[i].replaceAll("[^0-9].*", ""));
            } catch (NumberFormatException e) {
                n[i] = 0;
            }
        return n;
    }
}