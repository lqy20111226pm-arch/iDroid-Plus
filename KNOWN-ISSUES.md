# Known issues

This file preserves upstream historical issue notes. The fork's issue tracker and APK
download are in the personal iDroid-Plus repository; old upstream release and issue
links below are attribution to the upstream history, not download entries for this fork.

Read this before reporting. Please don't open a new issue for what is listed here; if you have
something new about one, add it with your logs to the issue named.
## Bluetooth stays off in macOS

iDroid does not start its Bluetooth bridge for macOS. Granting Nearby devices access on
Android won't turn on Bluetooth in macOS ([#1453](https://github.com/tiann/iDroid/issues/1453#issuecomment-7873171247)).

The Bluetooth bridge is available to iPhone guests outside Safe Mode on Android 12
or later with Bluetooth LE. To pair headphones, put them in pairing mode. In iOS,
open **Settings → Bluetooth** and turn Bluetooth on. Allow Nearby devices access
when Android asks.

## Wi-Fi shows “Android Wi-Fi” or nearby networks are missing

iDroid shares Android's Wi-Fi state with iOS ([#235](https://github.com/tiann/iDroid/pull/235)).
If you see “Android Wi-Fi” instead of the network name, check that iDroid has precise
location access in Android Settings. With only approximate location access, Android
can hide the network name and scan results.
If macOS shows only the connected network even with permission granted, see
[#3806](https://github.com/tiann/iDroid/issues/3806).

## Camera closes on v0.10

If `ikernel.previous.log` shows `cameracaptured` stopping on
`-[RgfxRenderCommandEncoder setAlphaTestReferenceValue:]: unrecognized selector`
([#3579](https://github.com/tiann/iDroid/issues/3579)), update to
[v0.11.0](https://github.com/tiann/iDroid/releases/tag/v0.11.0) or later.
The Metal driver now handles that call ([#2962](https://github.com/tiann/iDroid/pull/2962)).
If the whole screen freezes, share logs before restarting iDroid and say whether it
happened when opening Camera, switching lenses or changing modes.

## 1.51 code45 upstream vm/mig and GPU merge, audio format bounds guard, retained-frame and layer-alpha review

code45 merges the upstream/main vm/mig large `map_anon`/`mach_vm_remap_new` change and the GPU scalar fragment-color preservation commit into the fork baseline, keeping the fork IOSurface diagnostics, GPU state machine, CPU fallback, retained frame and Android layer protection. The host audio link now rejects a header outside the 8000–192000 Hz, one-to-two-channel, 16/32-bit bounds and treats a short format record as a disconnect instead of waiting on a partial header; the AudioTrack side keeps its 16-bit PCM and 32-bit Float encoding selection. Invalid or unsupported surfaces still retain the previous valid frame, and a failed panel layer reports Alpha zero rather than painting a grey or black background.

Pixel channel swap, BGRA8/RGBA8 conversion and color-matrix work belong to the host Rust runtime; the kernel has no pixel access. Optional Vulkan instance extensions are filtered against what the driver enumerates, but a missing mandatory floor extension still fails `vkCreateInstance` as a driver-support gap. Mali-G52 Vulkan feature gaps and SwiftShader missing extensions remain device-side; the probe stays read-only with no alternate render context, no Metal-to-OpenGL translation and no replacement Vulkan host. Without real framebuffer, texture, stride, premultiplied-alpha and compositing-chain evidence, the grey Control Center background, missing wallpaper texture and blur layer, placeholder dialog thumbnails, black/purple frames, block texture, moiré, dialog overlap and Home-indicator misplacement are not marked fixed. The IPA archive structure and preflight checks pass locally; appex processes recorded as host signal 9 are memory-pressure kills reported by the guest jetsam path, not install or unpack failures, and a process-load failure without a device crash or launch log cannot be localized to a code path.

## 1.50 code44 upstream GPU merge, descriptor format guard, audio PCM/float encoding and rebuilt Rust runtime

code44 merges upstream/main GPU commits into the fork baseline, keeping the fork IOSurface diagnostics, GPU state machine, CPU fallback, retained frame and Android layer protection. The display path already rejects invalid dimensions, layer count and BLOB handles; this round also rejects a zero/unknown buffer format and records the accepted descriptor dimensions, layer count and format while keeping the slot's previous valid frame. The audio wire header accepts 16-bit PCM and 32-bit Float; `AudioTrack` picks the matching encoding, and the host link keeps its rate/channel/bit-width validation. The `reims-vgpu`, `metal2vulkan` runtime, compile helper, `gpu-host` and Vulkan shim are rebuilt.

Pixel channel swap, BGRA8/RGBA8 conversion and color-matrix work belong to the host Rust runtime; the kernel has no pixel access. Optional Vulkan instance extensions are filtered against what the driver enumerates, but a missing mandatory floor extension still fails `vkCreateInstance` as a driver-support gap. Mali-G52 Vulkan feature gaps and SwiftShader missing extensions remain device-side; the probe stays read-only with no alternate render context, no Metal-to-OpenGL translation and no replacement Vulkan host. Without real framebuffer, texture, stride, premultiplied-alpha and compositing-chain evidence, guest black/purple frames, block texture, moiré, dialog overlap, Home-indicator misplacement and the black switcher panel are not marked fixed. The IPA archive structure and preflight checks pass locally; a process-load failure without a device crash or launch log cannot be localized to a code path, and the install/unpack flow is unchanged.

## 1.49 code43 upstream merge, YUV plane validation, buffer descriptor rejection and graded trim logging

code43 merges upstream/main into the fork baseline, keeping the fork IOSurface diagnostics, GPU state machine, CPU fallback, retained frame, Android layer protection and documentation wording. The kernel validates a biplanar YUV surface's chroma plane as half-resolution and rejects zero-dimension planes; the Android display path describes each incoming `AHardwareBuffer` and drops a handle with invalid dimensions, layer count or BLOB format while keeping the slot's previous valid buffer. `onTrimMemory` logs complete, moderate, background and running pressure levels.

Pixel channel swap, BGRA8/RGBA8 conversion and 420f color-matrix work belong to the host Rust runtime; the kernel has no pixel access, so this round adds plane-layout, descriptor and frame-retention guards only. Mali-G52 Vulkan feature gaps and SwiftShader missing extensions remain device-side; the probe stays read-only with no alternate render context, no Metal-to-OpenGL translation and no replacement Vulkan host. Without real framebuffer, texture, stride, premultiplied-alpha and compositing-chain evidence, guest black/purple frames, block texture, moiré, dialog overlap, Home-indicator misplacement and the black switcher panel are not marked fixed. Poster/Widget buffer-pool eviction under memory pressure remains host-runtime work; this release does not touch the IPA install path.

## 1.48 code42 audio socket listener, Vulkan instance extension filtering and rebuilt Rust runtime

code42 pre-creates the audio Unix listener at panel startup so `audio.sock` exists before the guest audio service opens the device, and `vkCreateInstance` keeps only instance extensions listed by `vkEnumerateInstanceExtensionProperties`; the `reims-vgpu` and `metal2vulkan` patch series are realigned and the Rust runtime, `reims-vgpu-compile` and `gpu-host` are rebuilt.

code41 records the BGRA8/RGBA8 channel-order check, premultiplied-alpha flag, color-space tag and
explicit stride for a texture import. A black or purple frame is logged under a diagnostic
category: uninitialized texture, channel-order mismatch, missing alpha, sync race, or a
surface invalidated by memory reclaim; the kernel does not classify the root cause itself.

On any texture-import, render or Present failure the prior valid frame is retained and the
fallback reason is recorded; no empty or black frame is submitted and no forced black covering
layer is added. Layer records carry Surface ID, FourCC, dimensions, stride, plane offset, alpha,
channel order, premult flag, color space, sync state, slot and Present result.

The probe remains read-only and creates no GL surface, context or framebuffer, no alternate
render context, does not translate Metal to OpenGL and does not replace the Vulkan host. Guest
black/purple frames, block texture, moiré, dialog overlap, Home-indicator misplacement and the
black switcher panel are not marked fixed; the `AudioLink` socket error is a separate audio-link
issue.

## 1.46 code40 format conversion audit, buffer-slot state, plane stride checks and fence-timeout retention

code40 records the BGRA8/RGBA8 source-to-target format decision, channel order and Alpha
recheck result; pixel conversion itself stays with the host runtime, and unknown formats still
cannot enter the GPU sampling path. A front/back buffer slot is recorded per frame as diagnostic
state only; actual buffer swapping belongs to the host runtime.

Per-plane audit checks the explicit BytesPerRow against row element bytes, plane offset plus
size against the allocation, plane dimensions against the surface extent, and row alignment.
A failed check logs the surface id, plane index, stride, offset, length, allocation size and
refusal reason; a non-aligned stride is recorded as an audit warning and keeps the CPU copy
path. Layer tags can be recorded for wallpaper, blur, control-center UI and app-switcher
layers, each with format, dimensions, stride, plane offset, Alpha, sync state and slot.

When the swap wait fails before Present, the fence/SYNC_FD timeout state is recorded with the
timeout milliseconds, the prior valid frame is retained, and no empty or black frame reaches
the compositor. The switcher black screen is logged to distinguish an empty host PanelView
frame from a guest app-summary compositing failure; per-layer Surface ID, format, dimensions,
stride, offset, Alpha, sync state and Present result are recorded, and the prior frame is kept
instead of being forced to black.

The probe remains read-only and adds config id and caveat attributes. No alternate render
context is created, Metal is not translated to OpenGL, and the Vulkan host is not replaced.
Guest compositing issues — block texture, moiré, dialog overlap, Home-indicator misplacement
and the black switcher panel — are not marked fixed; the `AudioLink` socket error is a separate
audio-link issue.

## 1.45 code39 EGL capability probe, format/stride diagnostics and retained-frame fallback

code39 extends the read-only EGL probe with renderable type, surface type, native
visual id, bind-to-texture RGBA/RGB, alpha mask and inferred ES1/ES2/ES3 support
bits. The probe still initializes and terminates the default display only; it
creates no GL surface, context or framebuffer, no alternate render context, and
does not translate Metal to OpenGL or replace the Vulkan host.

Surface diagnostics record BGRA8, RGBA8 and YUV 420f formats, the Alpha flag and
the BGRA/RGBA channel-order note. Stride comes only from the surface's explicit
BytesPerRow; `stride = width * bytes_per_pixel` is not defaulted, and unknown
formats are refused before entering the GPU sampling path. Each plane logs its
Surface ID, format, dimensions, row stride, plane offset and size.

Sync state is recorded as unsynced, awaiting GPU completion, or observed after
write completion. A rejected Present or failed swap keeps the prior valid frame
and falls back to CPU compositing; per-frame sync objects, Fence/SYNC_FD
timeout handling and actual buffer swapping remain host-runtime responsibilities.
Because the local vgpu/metal2vulkan runtime sources were not rebuilt, this round
adds Android-side diagnostics, state recording and fallback protection only;
guest GPU compositing, control-center block texture, dialog button/text overlap,
Home-indicator misplacement, and the bottom liquid-glass swipe switcher that
fails to load and stays fully black are not marked fixed. The `AudioLink` socket
error is a separate audio-link issue and is not counted against graphics results.

## 1.44 code38 GPU diagnostic categories, surface state machine and thread reuse

code38 records GPU placement refusals in six stages — Device, Surface, Memory,
Pipeline, Present, Fallback — so a black-screen report shows which stage rejected
the surface instead of only the final frame failure. The surface moves through
`CPU_SURFACE` → `GPU_PENDING` → `GPU_ACTIVE` / `CPU_FALLBACK`; once a surface
is refused by the GPU host it is not reused as a GPU resource. Unknown and
compressed pixel formats keep an explicit FourCC and do not assume one byte per
element; planar formats record each plane's stride, offset and size separately.

The microphone link keeps one persistent worker thread that waits on the focus
flag when inactive instead of creating a new thread on every window focus change;
thread-start `OutOfMemoryError` is caught and the link degrades gracefully.

The EGL/GLES probe adds a read-only summary of the first EGL config's color,
depth and stencil sizes and surface type. It still initializes and terminates the
default EGL display only, creates no GL surface, context or framebuffer, does
not translate Metal to OpenGL, and does not replace the Vulkan host.

Stripes, moiré texture, missing liquid-glass blur and the control-center FIFO
path remain open: a real-device frame capture, texture check, FIFO reader process
and installd log are still required before claiming any of them works or is
fixed. The Rust `reims-vgpu` and `metal2vulkan` runtimes were not rebuilt this
round. License positioning for the fork's added changes and preservation of
upstream GPL/LGPL and third-party MIT/BSD/Apache terms are documented in
`NOTICE.md`; upstream GPL/LGPL code cannot be relicensed by this fork.

## 1.43 code37 home-ready fallback, UI corners and open rendering limits

code37 keeps the Home-ready poller alive when the `FileObserver` cannot start,
and records a panel-side timeout fallback separately from the guest's real
`home-ready` file. The fallback means the panel's own timeout brought the UI
forward; it does not prove the guest wrote the readiness file.

The remaining Android buttons and dialog ripple masks use explicit rounded
shapes. This changes only the app's own Android interface. It does not alter
the guest iOS framebuffer, Metal texture, shader, descriptor set or Vulkan
swapchain.

The EGL/GLES probe still initializes and terminates the default EGL display
only. It now also reports the EGL config count and extension string, but
creates no GL surface, context or framebuffer, does not translate Metal to
OpenGL, and does not replace the Vulkan host. The Android panel itself uses
`AHardwareBuffer` and `ASurfaceControl`; EGL is diagnostic only.

Stripes, moiré texture and missing liquid-glass blur were not reproduced in
this environment. The captured settings screen belongs to the guest iOS UI.
Android 10 API 29 cannot use `FLAG_BLUR_BEHIND` or `RenderEffect`, so guest
glass blur must not be attributed to an Android window-blur failure. The
control-center command reaches the guest through `quick-actions.fifo`; a real
device log of the FIFO, its reader and the guest daemon is still required
before claiming that path works.

## 1.34 code26 launch crash — fixed in 1.35 code27

The 1.34 code26 APK crashes on launch on HUAWEI BAH3-W09 (Android 10) with
`UnsatisfiedLinkError` for `DisplayLink.setDisplayRefreshRate`: the JNI export in
`app/jni/display.c` still used the old `dev.idroid.panel` package name after the
package rename to `dev.idroid.plus333`. 1.35 code27 renames the export to the
plus333 symbol and rebuilds `libidroidpanel.so`; see CHANGELOG.md for the full
root cause. This environment did not run a real-device launch test on the tablet.
Thread `OutOfMemoryError` entries in older log sessions are separate historical
records, not this launch blocker.

## 1.42 code36 graphics limits and open glass-layer symptom

code36 moves the Android panel holder to `RGBA_8888` and neutralizes the dark
and light glass baseline colors. These are app-level compatibility changes only.
They do not inspect or change the guest framebuffer, Metal texture, shader,
descriptor set or Vulkan swapchain.

The EGL/GLES probe remains diagnostic only: it initializes and terminates the
default EGL display, records vendor, renderer and version, and creates no GL
surface, context or framebuffer. It does not translate Metal to OpenGL and does
not bypass the existing Vulkan runtime feature checks.

The collected Mali-G52 device log shows the system Vulkan driver below the
runtime floor, SwiftShader failing at instance creation with a missing extension,
and the adapter still reporting missing Vulkan 1.2 and 1.3 features and
descriptor limits. The black, purple or failing liquid-glass layer was not
reproduced in this environment. A real-device logcat, captured frame and panel
texture inspection are still required before claiming that rendering issue is
closed.

## 1.41 code35 update-check and EGL probe limits

code35 replaces the per-check `new Thread` calls with shared daemon pools, so a
worker creation failure returns an update error on the main thread instead of
crashing the app. The GPU detail also probes EGL's default display and records
the EGL vendor, renderer and version when initialization succeeds.

The EGL probe is diagnostic only. It does not translate Metal to OpenGL, create
a GL surface or framebuffer, or bypass the existing Vulkan runtime feature
checks. Missing Vulkan 1.2 features, descriptor indexing, buffer device
address, 64-bit integer support and swapchain extension gaps remain enforced by
the existing runtime. The black or purple liquid-glass layer symptom was not
reproduced in this environment; a real-device logcat and frame capture are still
required before claiming that rendering issue is closed.

## 1.40 code34 GPU fallback and unverified rendering

code34 keeps bundled SwiftShader first, then continues to the system driver,
Turnip and PanVK, with CPU window compositing retained as the closing fallback.
The Vulkan shim logs instance creation and physical-device enumeration results.

The Rust `reims-vgpu` and `metal2vulkan` runtime were not rebuilt for this
release. Missing Vulkan 1.2 features, descriptor indexing, buffer device address,
64-bit integer support and swapchain extension gaps are still enforced by the
existing runtime. The black or purple liquid-glass layer symptom was not
reproduced in this environment; its framebuffer, shader and texture-format cause
remains open. A real-device logcat is required before claiming home-ready
delivery, SwiftShader enumeration, hardware fallback or frame rendering works.
## Apple Account sign-in fails

Signing in to an Apple Account can stop with a "Verification Failed" alert, before the password is
entered or after it. It is reported on several phones and has no fix yet:
[#2377](https://github.com/tiann/iDroid/issues/2377) holds what has been traced so far, and #4849
and #4851 report the same alert. `akd`, the daemon behind it, writes its reason to
iOS's unified log, which the shared logs do not carry; to capture that log, see
[Capturing a system daemon's unified log](docs/development.md#capturing-a-system-daemons-unified-log-akd-authkit).
Add findings to #2377 rather than opening a new issue, and remove your Apple Account's email,
tokens and serials from anything you post.

## First boot stuck (v0.1)

On v0.1, a boot that stays on the Apple logo or "Starting iOS for the first time" has three known
causes, all fixed in [v0.2](https://github.com/tiann/iDroid/releases/tag/v0.2):

- on Adreno GPUs, backboardd aborted with `Metal failed to build render pipeline` (`luma_boost_lph`,
  which needs `VK_EXT_attachment_feedback_loop_layout`): #2;
- the first boot of a new system waited for a daemon v0.1 had removed: #43;
- iconservicesagent crashed, so the Home Screen had no icons: #6.

**Uninstall v0.1 first**, then install the latest release and let it download and prepare the
firmware again: a system v0.1 prepared does not get the fixes.

## Fixed in v0.5

Seen on v0.4 and fixed in [v0.5](https://github.com/tiann/iDroid/releases/tag/v0.5), which installs
over it and keeps the iOS system; these need no new issue:

- **Safari's page stays black or white, or freezes after its first frame**, while Safari's own bar
  still answers: `com.apple.WebKit.GPU` aborted on a `TwoPlaneBlend` pipeline the GPU host refused
  (#113, #294). #152 draws those blends in the shader.
- **The boot stays on the Apple logo**, every Control widget trapping: #342, fixed by #356.
- **The screen freezes a second after the Home Screen shows** on the Adreno 740, with the phone
  getting hot: #367, fixed by #396.
- **No sound from music, videos or ringtones**: #491.
- **An IPA whose `Info.plist` is an XML property list is refused** as having no bundle identifier:
  #208, fixed by #336.
- **Flutter apps open to a black screen**: #341.

The rest of what v0.5 fixed and brought (haptics, the motion sensors, Home from Android's Back) is
in [its notes](https://github.com/tiann/iDroid/releases/tag/v0.5).

Still open in v0.5 and on `main`:

- **iOS shows Wi-Fi off and no cellular service.** iOS reaches the Internet through Android's
  connection whatever these show (#96): try a page in Safari. iOS has no cellular modem; showing
  Android's Wi-Fi in iOS is #235. **Mobile signal** in the app's Settings → Hardware and
  permissions (off at first) shows the phone's own signal in iOS's status bar, for display only.
- **No network in some apps, or in all of iOS**: #210.
- **Photos draws a photo black at full size** (its thumbnail draws): #193.
- **A large Unity game (星布谷地, `PetitPlanet`) opens, shows its notice and logs in, then cannot
  download its data.** Its download is libcurl's `getaddrinfo()`, which #210 breaks; the game's own
  `Player.log` says `error=No Internet Connection` for its first API call, and the JIGUANG SDK it
  ships repeats `DNS request failed`. Login itself works because it goes through Network.framework.
  While the game is up its UI runs at about 10 fps (the completion wait, #671), and `audiomxd`
  asserts `waveform is not loaded` when the game asks for its audio.
- **Android's navigation gestures get in the way of iOS's** swipe up from the bottom and its
  swipes down from the top: #87. For the Home Screen, v0.5 takes a Back gesture from the right
  edge of the screen, or the Back button. A swipe an iOS app takes from the right edge itself
  (Safari's forward) does not reach it for that; since v0.12, turning off **Settings → Navigation
  and input → Right-edge back gesture goes Home** gives those swipes to the iPhone.

## How long it takes

On the test phone (Adreno 840), preparing the firmware takes about two minutes after the download,
and the first boot reaches the Home Screen in about 40 seconds; later boots take under a minute. A
first boot still short of the Home Screen after several minutes is stuck, not loading: report it
with the logs.

## What a device needs

The first-run guide checks these; a device with a red item cannot run iDroid for now, and needs
no issue.

| Requirement | Notes |
| --- | --- |
| LSE atomics | Older cores such as Cortex-A73/A53 (the Snapdragon 685's) lack them and **will not be supported**: iOS has about a million of these instructions, and doing them in software would make it too slow (#17). |
| Linux 5.13 or later, or a 5.10 kernel with the PAC key-control prctl backported (e.g. Android 5.10 GKI). Linux 4.14+ where the processor has no PAuth | Only a system update from the maker can bring a newer kernel; an app cannot (#33). |
| 6 GB of memory for iOS, 8 GB recommended | The guide lets you continue with less. Support for 4 GB is experimental. Enable memory expansion if available. Android may stop iOS when memory runs low. |
| 50 GB of free storage | |

Processors without `paca`/`pacg` (such as the Dimensity 9500): #68 removed that requirement in
[v0.3](https://github.com/tiann/iDroid/releases/tag/v0.3) (#20).

## GPU

A device whose GPU cannot draw for iOS can choose software GPU or CPU fallback in this
fork. Software GPU loads the bundled SwiftShader Vulkan driver on the processor; it keeps
the graphics command path but remains slower than a working hardware GPU. CPU fallback is
the existing window-compositing path and is the slowest mode. Animations and scrolling may
stutter, and some screens and apps may draw incorrectly. That performance and compatibility
limit is expected, not a hardware-GPU bug. Earlier upstream versions drew on the CPU without
asking.

Android 10 devices load `libhost-compat.so` for the libc symbols missing below Android 11;
the GPU host targets API 29. System Vulkan availability still depends on the device driver.

| GPU | State |
| --- | --- |
| Adreno | Mostly supported: the test phone has an Adreno 840, and the first-boot problem on the 750, 825, 829 and 830 is fixed in v0.2. The Adreno 740 (Snapdragon 8 Gen 2), whose Qualcomm driver is below the floor, draws through Mesa's Turnip, which the package carries ([docs/gpu/adreno-740-turnip.md](docs/gpu/adreno-740-turnip.md)). Some models fail the GPU check (the Snapdragon 7 Gen 4's, #61). |
| Mali | GPU rendering has been tested on Mali-G715 (Pixel 9a and Pixel 9 Pro XL), Mali-G2 Ultra NX (Dimensity 9600 Pro), Mali-G925-Immortalis (Xiaomi 15S Pro), and Mali-G615 MC6 (motorola edge 60 pro, driver r44p1; with the main-branch floor and camera patches the GPU draws and runs without `ERROR_DEVICE_LOST`, #28). Drivers without `VK_EXT_robustness2::nullDescriptor` use guarded texture accesses (#103, #541). `logicOp` and `dualSrcBlend` are optional too: a driver without them is above the floor where it meets the rest of it, and only a pipeline that asks for another logic operation, or whose fragment function declares a second colour output (`[[color(0), index(1)]]`), whether or not a blend reads it, is refused (#28). On Mali-G615 the missing `dualSrcBlend` refuses backboardd's `fixed_frag_lph_cph` pipeline, which restarts iOS when an app is killed from the guest's multitasking view (#472). Mali GPUs whose vendor driver is below the floor can use Mesa's PanVK, which the package carries (`JimVulkan/mali-panvk` r11, [docs/gpu/mali-panvk.md](docs/gpu/mali-panvk.md)): choose PanVK in Settings → Display and graphics → GPU Driver, or let Auto fall back to it on Mali's kbase. Users report that Mali-G720 MC8 on MT6899 (POCO X8 Pro, Dimensity 8500 Ultra) draws on the GPU, with open reports of lag and low frame rates (#1479, #2451, #3672). |
| PowerVR | Supported on the C-Series (driver 26.1, tested on the Pixel 11 Pro XL) and the D-Series (DXT-48-1536 MC1, driver 26.1, tested on the Pixel 10 Pro, [docs/gpu/powervr.md](docs/gpu/powervr.md)): `shaderOutputViewportIndex` is optional (#21) and `BGRA8Unorm` storage goes through an RGBA8 view (#121). A screen opened for the first time can still stall while the driver compiles its pipelines; the pipeline cache (#22) spares the next time. Tracked in #16. |

One PowerVR D-Series limitation is known and accepted (#663): a shader that takes a derivative
(or an implicit texture LOD) of a color it fetched from the framebuffer can draw a wrong pixel
along a triangle's edge. Such a device reports `shaderTileImageReadFromHelperInvocation` false,
so the on-chip tile read (`VK_EXT_shader_tile_image`) returns Vulkan's *poison* in an edge's
helper lane, where the slower sampled path would read the correct texel. A plain
`[[color(n)]]` fetch that does not feed a derivative is unaffected; the fault needs that
narrow shader shape and a triangle edge in the same pixel.

That is the case when the guide's "Graphics" item says the GPU cannot draw for iOS. For this
fork, report the device in the personal repository's
[Issues](https://github.com/lqy20111226pm-arch/iDroid-Plus/issues/new/choose). The upstream
Discussions link in older notes belongs to tiann/iDroid history.

## The signing key

The project's signing key stays private: any APK signed with it installs as an update over the
official app. Sign your own builds with your own key and package name
([TRADEMARKS.md](TRADEMARKS.md)); the official app's logs need no rebuild (#57).

## How to report

Right after the problem, before reopening the app (each boot overwrites the log), long-press
iDroid's icon → **Settings** → **Feedback and diagnostics** → **Share logs**. Attach the ZIP to a
[personal repository bug report](https://github.com/lqy20111226pm-arch/iDroid-Plus/issues/new/choose).
A report without logs is closed at once; reply to it with them and it is reopened.
