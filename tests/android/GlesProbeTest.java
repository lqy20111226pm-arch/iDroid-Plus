// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.plus333;

import java.io.File;
import java.nio.file.Files;

public class GlesProbeTest {
    public static void main(String[] args) throws Exception {
        File home = Files.createTempDirectory("gles-probe").toFile();
        File a = new File(home, "libEGL.so");
        File b = new File(home, "libGLESv2.so");
        if (GlesProbe.filesPresent(a, b)) throw new AssertionError("missing files accepted");
        Files.createFile(a.toPath());
        if (GlesProbe.filesPresent(a, b)) throw new AssertionError("partial files accepted");
        Files.createFile(b.toPath());
        if (!GlesProbe.filesPresent(a, b)) throw new AssertionError("present files rejected");
        if (GlesProbe.filesPresent((File[]) null)) throw new AssertionError("null array accepted");
        Files.delete(a.toPath());
        Files.delete(b.toPath());
        Files.delete(home.toPath());
        System.out.println("GlesProbe OK");
    }
}
