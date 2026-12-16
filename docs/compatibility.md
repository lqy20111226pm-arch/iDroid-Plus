# Compatibility layer notes — iDroid Plus 333

This fork keeps the upstream app running on older Android versions and older Linux
kernels than the upstream build targets. Every compatibility piece below has a
portable fallback that degrades gracefully; nothing in this layer requires a newer
device to keep working.

Current fork build: version 1.1.3, versionCode 7.

## Scope

The compatibility work covers three layers:

1. Android runtime libc symbols missing on API 29, supplied by a preloaded shim.
2. Native build targets: the GPU host C++ binary compiles against API 29 so it does
   not reference the Android 11 clockwait calls.
3. Kernel and syscall number fallbacks for older kernels and older NDK headers.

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
VERSION_NAME=1.1.3 VERSION_CODE=7 bash scripts/build-apk.sh
```

Verification used for the shipped build:

- `aapt2 dump badging`: package `dev.idroid.plus333`, versionCode 7,
  versionName 1.1.3, launchable `MainActivity`.
- `apksigner verify --print-certs`: debug signature, CN `iDroid debug`.
- `llvm-nm -D` on `libhost-compat.so`: exports `memfd_create`,
  `pthread_cond_clockwait`, `sem_clockwait`.
- `llvm-readelf -S`: `.debug_info` kept in the packaged native libraries; the APK
  is built with debug symbols retained, not stripped for size.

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
