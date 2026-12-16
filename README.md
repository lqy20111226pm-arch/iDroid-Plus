<p align="center">
  <img src="assets/idroid-logo.svg" alt="iDroid" width="96" height="96">
</p>

<h1 align="center">iDroid Plus 333</h1>

<p align="center">
  Run unmodified iOS natively on Android, inside an ordinary app.<br>
  No flashing. No root. No CPU emulation.
</p>

---

iDroid runs an unmodified iOS system on Android — up to the Home Screen and apps — natively
on your phone's arm64 CPU, inside an ordinary app, without root or flashing. There is no CPU
emulation and no hypervisor: a small program, `ikernel`, stands in for Apple's XNU kernel.

> **Work in progress.** Expect rough edges and missing features. iDroid contains no Apple
> software: the app downloads the firmware directly from Apple's servers onto your device.

## Upstream and dependencies

This fork is based on the upstream project:

- Upstream: [tiann/iDroid](https://github.com/tiann/iDroid)

The GPU path is built from the pinned sources listed in `gpu/sources.lock`:

- [steelbrain/reims-vgpu](https://github.com/steelbrain/reims-vgpu)
- [steelbrain/metal2vulkan](https://github.com/steelbrain/metal2vulkan)
- [bylaws/libadrenotools](https://github.com/bylaws/libadrenotools)
- [mesa/mesa](https://gitlab.freedesktop.org/mesa/mesa.git)

Fork changes: application package and display name changed to iDroid Plus 333; launcher icon
unchanged; minimum non-PAC kernel lowered from 4.19 to 4.14 with compatibility fallbacks added.
An Android 10 compat shim preloads `pthread_cond_clockwait` and `memfd_create` so the GPU host
runs on API 29. No upstream component was removed.

Version: 1.1.0, versionCode 4.
