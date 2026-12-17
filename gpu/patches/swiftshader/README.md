# SwiftShader Android compatibility patches

These files archive the local SwiftShader changes used to build the bundled
software Vulkan driver for iDroid Plus 333. The SwiftShader checkout lives under
the ignored `work/` directory, so this tracked directory preserves the changes
for source releases.

## Pinned upstream commit

The commit recorded in `gpu/sources.lock` is:

```text
f004bd69ef474cdfebe9a61ebffab4d1d906de93
https://github.com/google/swiftshader.git
```

## Contents

- `android-compat.patch` contains changes to files already tracked by upstream
  SwiftShader.
- `files/` contains new files added by this fork, preserving their upstream
  relative paths.

## Apply after cloning the pinned commit

```sh
git -C swiftshader apply ../gpu/patches/swiftshader/android-compat.patch
cp -R ../gpu/patches/swiftshader/files/. swiftshader/
```

## Build target

The Android build uses NDK 29 and produces `libvk_swiftshader.so` for
`arm64-v8a`. From the iDroid repository root:

```sh
export PATH=/home/user/jdk17/bin:$PATH
export ANDROID_HOME=/home/user/android-sdk
export ANDROID_NDK=/home/user/android-sdk/ndk/android-ndk-r29
scripts/build-gpu.sh soft
```

## Patch purpose

- Link the Android native window library so external Android buffer symbols
  resolve.
- Add API-level and AHB format compatibility definitions for older NDK headers.
- Guard pthread compatibility declarations from the assembler preprocessor.
- Provide small Android Vulkan compatibility helpers and headers.
- Disable the legacy private native-buffer swapchain path. This fork loads
  SwiftShader as an internal software Vulkan driver and does not expose that
  private NDK AHB handle entry point.

SwiftShader remains upstream Google SwiftShader; these changes do not replace
its upstream license or copyright notices.
