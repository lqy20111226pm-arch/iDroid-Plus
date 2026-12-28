<p align="center">
  <img src="assets/idroid-logo.svg" alt="iDroid" width="96" height="96">
</p>

<h1 align="center">iDroid Plus 333</h1>

<p align="center">
  基于上游 tiann/iDroid 的个人分叉版。在普通 Android 应用内运行未修改的 iOS，无需 root，无需刷写，无 CPU 指令翻译。
</p>

<p align="center">
  <a href="https://github.com/lqy20111226pm-arch/iDroid-Plus/releases/latest">Download APK</a> ·
  <a href="https://github.com/lqy20111226pm-arch/iDroid-Plus/issues/new/choose">Issues</a> ·
  <a href="KNOWN-ISSUES.md">Known Issues</a> ·
  <a href="https://github.com/tiann/iDroid">Upstream</a>
</p>

---

## 分叉版特色

### 三档图形模式

首启动配置和设置页都可以选择图形模式：

- **硬件 GPU**：使用设备自带 Vulkan GPU。驱动能为 iOS 绘制时速度最快，现有系统驱动、Turnip 和 PanVK 驱动尝试顺序保持在原有逻辑中。
- **软件 GPU**：打包 SwiftShader 软件 Vulkan 驱动，由处理器执行光栅化。它不依赖厂商 Vulkan 实现，为不兼容硬件 GPU 的设备保留图形命令链路，速度低于硬件 GPU，不承诺达到硬件帧率。
- **CPU 兜底**：沿用上游现有 CPU 窗口合成路径。速度最慢，部分界面和应用可能绘制异常。

旧版本 `cpu_rendering` 开关会自动迁移到新的 `gpu_render_mode` 偏好。旧值开启映射为 CPU 兜底，旧值关闭映射为软件 GPU；缺少 SwiftShader 库时才回退硬件驱动列表，不会伪装成已经成功进入软件渲染。

### 边缘手势盾

设置控制页可开启透明边缘条，在面板位于前台时拦截 Android 侧滑返回；音量上键与下键同时按下切换边缘条锁定。该功能只使用本地 SharedPreferences 和应用悬浮窗，不依赖 Root、Xposed 或第三方锁屏框架。

### 旧设备兼容回退

本分叉版继续保留上游兼容层和补充回退：

- Android 10 缺少的 `memfd_create`、`pthread_cond_clockwait`、`sem_clockwait` 由 `libhost-compat.so` 预加载补齐。
- GPU 宿主 C++ 二进制按 API 29 构建，避免直接引用 Android 11 的 clockwait 调用。
- 无指针认证的非 PAC 内核最低支持到 Linux 4.14，较早内核缺少 `MAP_FIXED_NOREPLACE` 和 pidfd 时走普通回退路径。
- 旧 NDK 头文件缺少的 arm64 系统调用号在 `kernel/syscall_compat.h` 中补齐，运行时仍会检查 `errno` 并降级。

### 个人仓库更新渠道

应用包名为 `dev.idroid.plus333`，应用名为 iDroid Plus 333。应用内更新检查、Release 页面、源码链接和 Issues 链接都指向本仓库：

- **`ikernel` plays XNU.** Every system call iOS makes is intercepted via `seccomp` and
  answered by `ikernel` (BSD calls, Mach IPC, IOKit, and more).
- **Real processes.** Each iOS process runs as a Linux process inside the app's sandbox,
  sharing kernel state through shared memory.
- **Metal on your GPU.** On supported GPUs, Metal is translated to Vulkan through
  [reims-vgpu](https://github.com/steelbrain/reims-vgpu) and `metal2vulkan`, with CPU
  rendering as fallback.
- **Hardware described, not emulated.** The display, touch, volume keys, speaker, and motion
  sensors (accelerometer, gyroscope, magnetometer, with device motion and which way up the
  phone is held, so the screen turns with it), and the ambient light sensor (for True Tone)
  are exposed directly to iOS as its own devices.

- 源码仓库：`lqy20111226pm-arch/iDroid-Plus`
- APK 下载：本仓库 Releases 页面
- 上游归属：tiann/iDroid

不再把 APK 下载入口指向原版上游仓库。

### 保持上游手势和基础行为

本版保留上游已有触摸、返回、边缘滑动和音量键逻辑，不新增手势映射。IPA 安装、网络连接、Android 文件夹共享、后台运行和固件准备流程沿用上游实现；网络链路在 Wi-Fi 之外补充蜂窝网络兜底。

## 工作原理

Android 手机和 iPhone 同为 arm64 架构，项目只替换内核层，不做 CPU 模拟：

- **`ikernel` 承接 XNU**：iOS 发出的系统调用通过 `seccomp` 拦截，由 `ikernel` 回答 BSD 调用、Mach IPC、IOKit 等请求。
- **真实进程**：每个 iOS 进程作为应用沙箱内的 Linux 进程运行，通过共享内存共享内核状态。
- **Metal 到 Vulkan**：受支持的 GPU 上，Metal 通过 reims-vgpu 和 metal2vulkan 转到 Vulkan；软件模式使用 SwiftShader，最后兜底为 CPU 窗口合成。
- **硬件描述而非模拟**、显示、触摸、音量键、扬声器和运动传感器直接暴露给 iOS。

技术细节见 [docs/architecture.md](docs/architecture.md) 和 [gpu/README.md](gpu/README.md)。

## 设备要求

首启动引导会自动检查设备。本版 APK 为 versionName `1.68.026.12.28.068`、versionCode `68`，包名 `dev.idroid.plus333`，原生 ABI 为 `arm64-v8a`；本轮合并上游 tiann/iDroid main 123 个提交，冲突解析保留 fork 的启动池、看门狗、外部显示与全部既有兼容路线，包名仍为 plus333。通用 GPU 楼层保留 bufferDeviceAddress 与 shaderInt64 作为地址相关硬前提；描述符堆数组、部分绑定、更新后绑定与 Bresenham 线光栅化改为按设备能力可选，管线绑定标志按设备资料条件设置。兼容判断只基于运行时枚举到的 Vulkan 能力、格式、内存与队列信息，不按 GPU 品牌、型号或设备名写特判。code53 至 code67 的锁屏 PIN、手势盾、文件桥、设备选择、三档图形模式、软件兼容开关、SIM/运营商/短信、拨号、2D 面容、锁屏桥接、Root 守卫调优、图标和自定义设备选择等功能继续保留；文件/剪贴板/音频/相机/传感器等桥接完善项与独立 OpenGL ES 后端仅列为后续路线，本轮未实现，详见 [docs/compatibility-roadmap.md](docs/compatibility-roadmap.md)。Vulkan 1.0 硬件核心路径、双 32 位地址拆分、固定槽位描述符 Shader 翻译降级仍未闭环；低于运行时楼层后的 SwiftShader 软件兜底 status 5 根因尚未区分，本版不声称软件兜底已可用，GPU host 全部失败后落到 CPU 合成。APK 编译、badging、签名、classpath、dexdump、版本、翻译、gpu/perf 与站点静态校验通过；主机 Python 生命周期桩测试和 GPU C++ 合成主机测试仍有未解决失败，arm64 主机 C++ 与真机 GPU 测试在本机 x86_64 无 adb 环境下未运行。设置界面沿用原有 Java 自定义页面，未做整页替换。访客黑屏、紫屏、切换面板全黑、控制中心灰底、壁纸与模糊层缺失、弹窗占位、Home 指示条错位仍需真机日志、帧画面与合成链路复核，详见 [CHANGELOG.md](CHANGELOG.md)。

| 要求 | 说明 |
| --- | --- |
| **处理器** | arm64，支持 LSE 原子指令 |
| **内核** | 无指针认证时支持 Linux 4.14 及以上；有 PAC 时需要 Linux 5.13 及以上，或厂商内核回填 PAC 密钥控制 |
| **内存** | iOS 建议 8 GB，最低 6 GB；4 GB 支持属于实验性。可用内存不足时 Android 可能终止 iOS |
| **存储** | 约 50 GB 可用空间；使用本地 IPSW 文件时需求可能降低 |
| **GPU** | 受支持 Vulkan GPU 使用硬件模式。不兼容设备可选择软件 GPU 或 CPU 兜底，两者都由处理器承担绘制工作，速度和显示兼容性弱于硬件 GPU |
| **固件** | 设置过程中从 Apple 服务器下载 iOS 固件。Apple 软件受 Apple 许可约束，合规使用由使用者负责 |

## 开始使用

1. 从本仓库 [Releases](https://github.com/lqy20111226pm-arch/iDroid-Plus/releases/latest) 下载 APK，安装后打开。上游 beta 预发布链接不属于本分叉版的下载渠道。
2. 按首启动引导完成设备检查、进程权限、固件下载或本地 IPSW 选择、固件准备。
3. 首次启动 iOS 需要几分钟，类似刚恢复的 iPhone。后续启动通常可进入主屏幕。
4. 如果硬件 GPU 不可用，在图形模式中选择软件 GPU 或 CPU 兜底。软件模式仍可能卡顿，CPU 兜底最慢。

### External keyboards

Connect a physical keyboard to Android before boot or while iOS is running. The phone
accepts up to eight keyboards independently, including standalone keypads that
Android identifies by their ten numeric keypad keys. To select a layout in iOS, open
**Settings → General → Keyboard → Hardware Keyboard**. Android forwards key presses.
iOS handles input methods and key repeat. Leaving the panel releases held keys.
Unplugging the last keyboard removes it from iOS and restores software input.
Android can reserve system shortcuts and some keyboards handle Fn internally. Lock lights
can follow iOS only when Android exposes them as individually controllable lights.

### External mice

Connect a mouse to Android before or while iOS is running. iOS receives up to eight
independent mice with relative movement, horizontal and vertical scrolling and up to
eight buttons when Android delivers the extra buttons as distinct keys. Apps can
use `GCMouse` directly. iDroid does not draw a cursor or turn clicks into touches.
If a typing keyboard also advertises a mouse, its pointer appears only after actual
movement, a mouse button press or scrolling. Typing alone does not capture the pointer.

For the iPhone system pointer, enable **Settings → Accessibility → Touch → AssistiveTouch**
in iOS. **Pointer Style** controls automatic hiding. **Always Show Menu** controls the
floating menu button.

### Stylus

An Android stylus such as the S Pen is an Apple Pencil on the iPad, with pressure, tilt,
hovering and the eraser. A click of the pen's button is the Pencil's double-tap (in Notes,
for example, it switches to the eraser and back). The iPhone and the Mac take no Apple Pencil,
so there the pen is a mouse: hovering moves the pointer, the tip taps (the Mac's left
button), and a click of the pen's button, or the tip with the button held, is a right click. The iPhone shows its
pointer only with AssistiveTouch on, as for a mouse.

### Game controllers

Connect up to four controllers to Android before boot or while iOS is running.
Each has its own sticks, triggers, buttons, player indicator and vibration output.
Disconnecting one releases its controls without resetting the others. Games use the
system Game Controller framework. Controller-specific features depend on what Android
exposes. Player lights and independent motors require support from the controller and
Android. Nintendo player assignment stays in iOS because Android's Switch LED driver can
block input across the entire phone. iDroid never opens a light session on these
controllers or drives raw brightness LEDs as player indicators. Rumble needs Android
to expose a controller vibrator. For instance, a Switch-compatible controller can
provide motion but not vibration on a kernel built without Nintendo force feedback.

A left and right Joy-Con automatically share one slot. Existing pairs stay together.
Disconnect either half to use the other separately. With several unmatched
halves, Android device order decides the pairs.

On Android 12 or later, controllers can supply their own accelerometer and gyroscope
and receive RGB light commands. DualShock 4 and DualSense touchpads need absolute
Android touchpad events. Elite paddles and M1–M4 need distinct key codes. Buttons
that firmware maps to the same codes as face buttons remain indistinguishable.
An unambiguously matched USB controller headset can play the guest's audio. Other
audio routes stay with Android. There is no controller microphone input, programmable
DualSense trigger resistance, HD audio haptics or vendor configuration editor.

For local builds, run `scripts/build-gamepad.sh` before `scripts/build-apk.sh` to include
the feedback plug-in. No USB takeover or root is needed.

### Running in Docker

You can also run iOS with iDroid on an `arm64` Linux host (Linux 5.13+) or an Apple Silicon Mac
(via OrbStack, Docker Desktop, or Colima) with at least 8 GB of RAM available to Docker
(on macOS, allocate at least 8 GB to the Docker VM) and ~40 GB free disk:

```sh
docker run --rm -it \
  --platform linux/arm64 \
  --security-opt seccomp=unconfined \
  -p 127.0.0.1:8080:8080 \
  -v idroid-data:/data \
  ghcr.io/tiann/idroid:latest
```

The image contains no Apple firmware: on first start, it downloads the required iOS
firmware (~11 GB) from Apple's servers into the `idroid-data` volume and prepares the
rootfs; subsequent runs reuse that volume. Once booted, open http://127.0.0.1:8080 for the
interactive web viewer. See [Dockerfile](Dockerfile) and
[docker-compose.yml](docker-compose.yml) to build locally or mount optional guest
components.

### Troubleshooting & bug reports

Read [KNOWN-ISSUES.md](KNOWN-ISSUES.md) before opening an issue. Right after the problem,
before reopening the app (each boot overwrites the log), long-press iDroid's icon →
**Settings** → **Feedback and diagnostics** → **Share logs**. Attach the ZIP to a
[bug report](https://github.com/lqy20111226pm-arch/iDroid-Plus/issues/new/choose).

## Documentation

| Document | Contents |
| --- | --- |
| [docs/building.md](docs/building.md) | 源码构建、APK 打包、SwiftShader 软件 Vulkan 构建和设备侧部署 |
| [docs/development.md](docs/development.md) | 测试、`ikernel` 参数、远程面板、音频工具和调试方法 |
| [docs/architecture.md](docs/architecture.md) | 系统内部结构、Android 应用细节、宿主链接和仓库布局 |
| [docs/compatibility.md](docs/compatibility.md) | Android 10 兼容层、API 29 构建目标、内核和系统调用回退、三档图形说明 |
| [gpu/README.md](gpu/README.md) | 硬件渲染、GPU 构建、测试和帧率基准 |
| [docs/gpu/README.md](docs/gpu/README.md) | GPU 工程笔记和驱动兼容性 workaround |
| [KNOWN-ISSUES.md](KNOWN-ISSUES.md) | 已知问题、设备要求和 GPU 支持状态 |
| [CHANGELOG.md](CHANGELOG.md) | 版本更新记录，包含上游合并、崩溃根因与修复、GPU 兜底、重复实现清理和日志反馈通道说明 |
| [CONTRIBUTING.md](CONTRIBUTING.md) | 许可规则、DCO 签名和 clean-room 策略 |

## 兼容边界

以下项目无法在当前 Linux 构建环境生成，不属于本 APK 的完整功能：

- 五个 iOS 守护进程，以及 Metal、watch、macOS bundle 属于 Objective-C 或 Mach-O 组件；Linux 缺少 iphoneos SDK、Mach-O 链接器和签名工具链。
- 音频驱动和相机 ISP 是 guest 侧组件，需要在该组件对应的宿主环境构建。
- 上游锁定的 Mesa Turnip 提交在当前环境不可达。

这些缺失项是 Linux 工具链限制，不代表分叉版删除了上游源码。

## Legal

iDroid Plus 333 是独立分叉项目，不隶属于 Apple 或 Google，也未获得二者背书。iOS 和 iPhone 是 Apple Inc. 的商标，Android 是 Google LLC 的商标。

仓库不含 Apple 固件和 Apple 代码。`kernel/gen/` 中的系统调用和 MIG 名称来自 Apple 开源 XNU 表格；`gpu/bundle/compat/` 只声明少量调用、记录类型和 IOGPU 框架类名用于链接。

应用图标和启动画面中的 Android 机器人基于 Google 以 Creative Commons 3.0 Attribution License 发布的作品复制或修改。苹果图形为本项目自绘。

## License

Copyright (C) 2026 the iDroid authors，每个提交的作者以 Git 历史为准。

iDroid 是自由软件：你可以按照 GNU General Public License 第三版或更新版本再发布和修改它，见 [LICENSE](LICENSE)。软件按现状提供，不附带任何明示或默示担保，包括适销性和特定用途适用性。每个源文件首行标注自身许可证，使用 SPDX-License-Identifier。

按 GPL 第 7(e) 条，许可证不授予 “iDroid” 名称或项目图片的商标权利。修改版本需要使用自己的名称和图标，见 [TRADEMARKS.md](TRADEMARKS.md)。

仓库和应用中使用的他人作品仍保留原许可证：

- `gpu/patches/` 修改 reims-vgpu 和 metal2vulkan，上游作者保留各自 GPL 2.0 或更高版本、LGPL 3.0 或更高版本许可。
- `tools/fwprep/aea/` 来自 blacktop，使用 MIT 许可证，见其 LICENSE 文件。
- SwiftShader 作为软件 Vulkan 依赖，源码提交记录在 `gpu/sources.lock`。

分叉新增改动的非商用评估定位，以及上游 GPL/LGPL、MIT、BSD、Apache 组件原许可的保留说明，见 [NOTICE.md](NOTICE.md)；上游 GPL/LGPL 代码不能由本分叉单方面更改许可。

贡献代码时按所修改文件的许可证授权，并按 [CONTRIBUTING.md](CONTRIBUTING.md) 签署 DCO。

## Upstream and dependencies

本分叉版基于上游项目：

- 原作者：tiann 和上游 iDroid 贡献者；每个源文件保留原始 SPDX 许可证头。
- 上游仓库：[tiann/iDroid](https://github.com/tiann/iDroid)
- 多 iOS 版本功能参考自第二上游：[Awdndczs/OpenDroid](https://github.com/Awdndczs/OpenDroid)（基于 tiann/iDroid v0.11.0，GPL-3.0-or-later），其内核、固件准备与 App 侧改动的逐项声明见 [NOTICE.md](NOTICE.md)。

分叉改动不替换上游版权或许可条款。GPU 链路按 `gpu/sources.lock` 锁定的源码构建：

- [steelbrain/reims-vgpu](https://github.com/steelbrain/reims-vgpu)
- [steelbrain/metal2vulkan](https://github.com/steelbrain/metal2vulkan)
- [bylaws/libadrenotools](https://github.com/bylaws/libadrenotools)
- [mesa/mesa](https://gitlab.freedesktop.org/mesa/mesa.git)
- [google/SwiftShader](https://github.com/google/swiftshader.git)

分叉改动包括：应用包名和显示名改为 iDroid Plus 333；首启动和设置页提供硬件 GPU、软件 GPU、CPU 兜底三档；旧 CPU 渲染偏好自动迁移；非 PAC 最低内核从上游 4.19 降到 4.14，并补充兼容回退；应用内更新和下载入口指向个人仓库。
