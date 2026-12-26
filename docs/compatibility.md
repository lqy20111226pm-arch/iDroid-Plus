# Compatibility layer notes — iDroid Plus 333

This fork keeps the upstream app running on older Android versions and older Linux
kernels than the upstream build targets. Every compatibility piece below has a
portable fallback that degrades gracefully; nothing in this layer requires a newer
device to keep working.

Current fork target: version 1.66.026.12.26.066, versionCode 66 (code66). The
packaged APK passed the static release checks listed below. Runtime mode
persistence, SwiftShader device enumeration, home-ready polling, hardware-driver
fallback and missing-library fallback still require a device-side check; this
document does not claim those runtime behaviours have already been verified. A
host-side Home-ready timeout fallback is recorded separately from the guest's
real `home-ready` file signal. The P0/P1 compatibility and diagnostics mapping
for the second-round improvement proposal lives in
[compatibility-roadmap.md](compatibility-roadmap.md).

The EGL/GLES probe initializes and terminates the default EGL display only. It
does not create a GL surface, context or framebuffer, an alternate render context,
translate Metal commands to OpenGL, or replace the existing Vulkan host. The
Android panel uses `AHardwareBuffer` and `ASurfaceControl`; EGL attributes are
diagnostic only. code39 additionally reports renderable type, surface type,
native visual id, texture binding and alpha mask attributes, and infers GLES
version support from the renderable-type bit mask; code40 adds config id and
config caveat attributes. code40 also records front/back buffer slot state,
per-plane stride/offset/length audit results, layer tags, and fence-timeout
frame retention without implementing runtime buffer swapping or fence objects.
code42 pre-creates the audio socket listener at startup, filters unlisted Vulkan
instance extensions before `vkCreateInstance`, and rebuilds the `reims-vgpu` and
`metal2vulkan` Rust runtime; Mali-G52 Vulkan feature gaps and SwiftShader missing
extensions on the device are not resolved by recompilation, and no real framebuffer
evidence shows guest Metal/Vulkan compositing fixed.
code43 merges upstream/main while retaining the fork diagnostics and fallbacks; the
kernel checks the biplanar chroma plane at half resolution and rejects zero-dimension
planes, the display path rejects invalid `AHardwareBuffer` descriptors and keeps the
previous valid frame, and trim-memory pressure is logged by level. Pixel format and
color-space conversion remain host-runtime work; the kernel does not read pixels.
code44 merges the upstream GPU commits while retaining the fork guards; the display path also rejects a zero/unknown buffer format and audits the accepted descriptor, the audio header accepts 16-bit PCM and 32-bit Float with matching `AudioTrack` encoding, and the Rust runtime, compile helper, gpu-host and Vulkan shim are rebuilt. Optional instance extensions are filtered against the driver list; a missing mandatory floor extension remains a driver-support gap.
code45 merges the upstream vm/mig memory-mapping change and the GPU scalar fragment-color commit while retaining the fork guards; the host audio link rejects out-of-range sample rate, channel count and bit width and treats a short format record as a disconnect, and retained-frame, Alpha-gate and CPU-fallback protections are rechecked. No alternate GL surface, context or framebuffer is added, and no Metal-to-OpenGL translation is introduced.
code41 records the texture-import channel order, premultiplied-alpha flag,
color-space tag and explicit stride, classifies a black or purple frame under a
diagnostic issue category, and retains the prior valid frame on any import,
render or Present failure without importing or converting pixels itself.

License: the upstream GPL-3.0-or-later main LICENSE and the upstream GPL/LGPL
and third-party MIT/BSD/Apache components keep their original terms. This fork's
added changes are documented in `NOTICE.md` as noncommercial evaluation use; the
fork does not relicense upstream GPL/LGPL code.

## Scope

The fork keeps three compatibility layers plus a graphics-mode fallback path:

1. Android runtime libc symbols missing on API 29, supplied by a preloaded shim.
2. Native build targets: the GPU host C++ binary compiles against API 29 so it does
   not reference the Android 11 clockwait calls.
3. Kernel and syscall number fallbacks for older kernels and older NDK headers.
4. Render modes: hardware Vulkan, bundled SwiftShader software Vulkan, and the
   existing CPU window-compositing fallback. A read-only EGL/GLES probe records
   whether the host system can initialize EGL; it does not add a GL rendering
   backend for the guest Metal runtime.

Java SDK_INT branches elsewhere in the app already have a legacy default path beside
each high-version call: the branch skips the call, returns a default value, or uses
a ternary `else`. No extra `else` was added for those, because duplicating the
fallback would risk changing behaviour on newer devices.

## Runtime compat shim — `app/jni/host-compat.c`

The GPU host and its vgpu library were linked against an NDK targeting Android 11.
On API 29 the system libc does not provide the symbols the dynamic linker expects:

| Symbol | Needed by | API 29 fallback in the shim |
| --- | --- | --- |
| `memfd_create` | `libreims_vgpu.so` | Direct `syscall(SYS_memfd_create, ...)`. The kernel syscall exists since Linux 3.17; only the bionic wrapper is missing on Android 10. |
| `pthread_cond_clockwait` | `libgpuhost.so` | `pthread_cond_timedwait` on the same absolute timespec; `pthread_cond_wait` when `abstime` is `NULL`. The clock argument is ignored, matching the monotonic deadline the host waits on. |
| `sem_clockwait` | Defensive, for a future rebuild linked against Android 11 | `sem_timedwait` on the same absolute timespec; `sem_wait` when `abstime` is `NULL`. |

The shim exports each call with default visibility and is compiled to
`libhost-compat.so` by `scripts/build-apk.sh`.

### When the shim loads

`Gpu.needsCompatShim()` returns true only when `Build.VERSION.SDK_INT < 30`. On
those devices `Gpu.launch()` sets `LD_PRELOAD` to `libhost-compat.so` for the GPU
host child process. On Android 11 and newer the system libc provides the symbols
directly, so the shim is not preloaded.

`Gpu.supportsHost()` returns true from API 29 upward. Upstream gated the host on
Android 11; the fork lowers that gate to API 29 because the shim covers the missing
libc calls.

## Software Vulkan — SwiftShader

`Gpu.RenderMode` stores the selected mode in `gpu_render_mode`:

- `HARDWARE`: use the device Vulkan driver, with the existing Turnip and PanVK
  fallback list when those bundled drivers are present.
- `SOFTWARE`: load `libvk_swiftshader.so` through the GPU host driver path. The
  shim opens SwiftShader directly by absolute path instead of the adrenotools
  custom-driver hook. SwiftShader rasterizes on the processor, so it is slower
  than a working hardware GPU and must not be described as hardware-speed rendering.
- `CPU`: use the existing CPU window-compositing fallback. This remains the slowest
  mode and the most likely to have partial drawing issues.

The old boolean preference `cpu_rendering` migrates on read: `true` becomes `CPU`,
`false` becomes `SOFTWARE` when the packaged library exists, otherwise
`HARDWARE`. An unknown saved mode uses the same fallback. In a non-CPU attempt,
`Gpu.drivers()` puts `libvk_swiftshader.so` first when it exists; system,
Turnip and PanVK remain below it. If the software library is absent,
`Gpu.drivers()` returns to the ordinary hardware driver list instead of
pretending the software driver loaded.

The SwiftShader source commit is pinned in `gpu/sources.lock`. Local Android
compatibility changes are archived in `gpu/patches/swiftshader/`, because the
SwiftShader checkout under `work/` is ignored by Git.

## GPU host build target — `gpu/env.sh`, `scripts/build-gpu.sh`

The Rust vgpu library keeps its original NDK C target (`android33-clang`). The host
C++ binary uses a separate `HOST_CXX` set to `aarch64-linux-android29-clang++` on
Linux and `aarch64-linux-android29-clang++.cmd` on Windows. `build-gpu.sh`
`build_host()` calls `$HOST_CXX` instead of the shared C++ target.

Why this matters: compiling `condition_variable` against API 33 references
`pthread_cond_clockwait`; against API 29 it links `pthread_cond_timedwait` only.
Targeting the host C++ binary at API 29 removes the clockwait reference at compile
time, so the host does not depend on the shim for that symbol. The prebuilt
`libreims_vgpu.so` still depends on `memfd_create`, which the shim covers at
runtime.

## Kernel and syscall fallbacks

### Minimum kernel

Without pointer authentication, the minimum non-PAC kernel is Linux 4.14, lowered
from upstream 4.19. `Setup.kernelMinVersion()` returns `4.14` when PAuth is absent
and `5.13` otherwise. On the older kernel, `ikernel` falls back from
`MAP_FIXED_NOREPLACE` to `MAP_FIXED`, and pidfds degrade to plain process reaping.

### Syscall numbers — `kernel/syscall_compat.h`

The header fills in an arm64 generic Linux syscall number only when
`<sys/syscall.h>` left the macro undefined. Runtime paths still check `errno` and
degrade where the host kernel lacks the call.

| Macro | arm64 number |
| --- | --- |
| `SYS_memfd_create` | 279 |
| `SYS_pidfd_open` | 434 |
| `SYS_pidfd_getfd` | 438 |
| `SYS_copy_file_range` | 285 |
| `SYS_getdents64` | 61 |
| `SYS_renameat2` | 276 |

### pidfd fallback — `kernel/pidfd.h`

`pidfd_open` and `pidfd_getfd` go through the syscall directly. Where the kernel
does not implement them, the call sets `errno = ENOSYS` and the caller falls back
to the plain process-handling path.

## Build and verification

Build environment: NDK 29, SDK platform, JDK 17.

```sh
export PATH=/home/user/jdk17/bin:$PATH
export ANDROID_HOME=/home/user/android-sdk
export ANDROID_NDK=/home/user/android-sdk/ndk/android-ndk-r29
scripts/build-gpu.sh soft
VERSION_NAME=1.38 VERSION_CODE=30 bash scripts/build-apk.sh
```

Previous shipped build, version 1.1.3 / versionCode 7, passed these checks:

- `aapt2 dump badging`: package `dev.idroid.plus333`, versionCode 7,
  versionName 1.1.3, launchable `MainActivity`.
- `apksigner verify --print-certs`: debug signature, CN `iDroid debug`.
- `llvm-nm -D` on `libhost-compat.so`: exports `memfd_create`,
  `pthread_cond_clockwait`, `sem_clockwait`.
- `llvm-readelf -S`: `.debug_info` kept in the packaged native libraries; the APK
  is built with debug symbols retained, not stripped for size.

The 1.1.4 / versionCode 8 APK passed these static checks:

- `aapt2 dump badging` reports package `dev.idroid.plus333`, versionCode 8,
  versionName 1.1.4, label `iDroid Plus 333`, and native code `arm64-v8a`.
- The APK contains `lib/arm64-v8a/libvk_swiftshader.so`, 48,895,784 bytes.
- The packaged library SHA-256 matches the driver directory library:
  `fa9ef0976b763ff7b307d010d26dbce8b7cf3953eb97d7a44c4bede4410dc118`.
- `apksigner verify` passes with signer DN `CN=iDroid debug`.
- The driver is an ELF64 AArch64 shared object and depends only on `liblog.so`,
  `libnativewindow.so`, `libm.so`, `libdl.so`, and `libc.so`.
- APK size is 67,783,917 bytes.

The 1.1.5 / versionCode 9 APK passed these static checks:

- `aapt2 dump badging` reports package `dev.idroid.plus333`, versionCode 9,
  versionName 1.1.5, label `iDroid Plus 333`, and native code `arm64-v8a`.
- `apksigner verify` passes with signer DN `CN=iDroid debug`; v2 and v3 schemes
  are valid.
- The packaged `libvk_swiftshader.so` keeps the 1.1.4 SHA-256
  `fa9ef0976b763ff7b307d010d26dbce8b7cf3953eb97d7a44c4bede4410dc118` and the
  same five system dependencies.
- DEX strings include `CrashLog`, `Android Cellular`, `gpu_render_mode`,
  `libvk_swiftshader.so`, and `CA_DISABLE_COMPUTE_DOWNSAMPLE_BLUR`.
- APK SHA-256: `b46040bb5cf912e4dd262e2c4880f6b3ca4972e5e0638dbfc0b01614f50bb001`;
  size 67,783,917 bytes.

The 1.1.6 / versionCode 10 APK passed these static checks:

- `aapt2 dump badging` reports package `dev.idroid.plus333`, versionCode 10,
  versionName 1.1.6, label `iDroid Plus 333`, and native code `arm64-v8a`.
- `apksigner verify` passes with signer DN `CN=iDroid debug`; v2 and v3 schemes
  are valid.
- Native libraries remain ELF64 AArch64; SwiftShader depends only on `liblog.so`,
  `libnativewindow.so`, `libm.so`, `libdl.so`, and `libc.so`.
- DEX strings include `gpu_force_software`, `hardwareVendor`, `Android Cellular`,
  `gpu_render_mode`, `libvk_swiftshader.so`, and the blur-disable environment
  variable.
- APK SHA-256: `85f20fe5257efb1386ba9d96448e17e4f58727145f092948b638fa3ab5fa60e0`;
  size 67,783,917 bytes.

The 1.1.7 / versionCode 11 APK passed these static checks:

- `aapt2 dump badging` reports package `dev.idroid.plus333`, versionCode 11,
  versionName 1.1.7, label `iDroid Plus 333`, and native code `arm64-v8a`.
- `apksigner verify` passes with signer DN `CN=iDroid debug`; v2 and v3 schemes
  are valid.
- Native libraries remain ELF64 AArch64; SwiftShader depends only on `liblog.so`,
  `libnativewindow.so`, `libm.so`, `libdl.so`, and `libc.so`.
- DEX strings include `gpu_software_compat`, `hardwareVendor`, `Android Cellular`,
  `gpu_render_mode`, and `libvk_swiftshader.so`.
- APK SHA-256: `aa58ae6997c9add0d3942e74e0b810169f8eda686c5ff6effa06c472a45f3359`;
  size 67,783,917 bytes.

The 1.1.8 / versionCode 12 APK passed these static checks:

- `aapt2 dump badging` reports package `dev.idroid.plus333`, versionCode 12,
  versionName 1.1.8, label `iDroid Plus 333`, and native code `arm64-v8a`.
- `apksigner verify` passes with signer DN `CN=iDroid debug`; v2 and v3 schemes
  are valid; zipalign verification passes.
- Native libraries remain ELF64 AArch64; SwiftShader depends only on `liblog.so`,
  `libnativewindow.so`, `libm.so`, `libdl.so`, and `libc.so`.
- DEX strings include `gpu_software_compat`, `hardwareVendor`, `Android Cellular`,
  `gpu_render_mode`, and `libvk_swiftshader.so`.
- APK SHA-256: `bbb2414261d803e882f42c9fcc9b8d55d91f03959202367997bb04bc1eb519b9`;
  size 67,783,917 bytes.

Device-side checks still required before treating code 12 as fully release-verified:

- Confirm hardware, software, and CPU mode selection persists across app restarts.
- Confirm the old `cpu_rendering` preference migrates to the new mode preference.
- Confirm missing SwiftShader storage falls back to the hardware driver list.
- Confirm the guest network link keeps working on cellular when no Wi-Fi network is active.
- Confirm the software GPU fallback switch persists across app restarts.

## Known boundaries

These items cannot be built on Linux and are not part of the APK:

- The five iOS guest daemons and the Metal, watch, and macOS bundles are
  Objective-C / Mach-O; Linux has no iphoneos SDK, Mach-O linker, or codesign
  toolchain for them.
- The audio driver and camera ISP are guest-side components built outside this
  Linux host.
- The Mesa Turnip pinned commit referenced by upstream is unreachable in this
  environment.

The fork does not remove any upstream component; the missing items above are
toolchain limitations of the Linux build machine, not deleted source.
