# 更新日志

## 1.1.4 code 8 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.1.4`
- versionCode：`8`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.1.4-code8.apk`
- 源码归档：`iDroid-Plus-source-1.1.4-code8.zip`

### 图形模式

- 首启动配置页和设置页提供三档图形模式：硬件 GPU、软件 GPU、CPU 兜底。
- 软件 GPU 打包 SwiftShader 软件 Vulkan 驱动 `libvk_swiftshader.so`，由处理器执行光栅化。
- 软件 GPU 只保证保留图形命令链路，速度低于正常硬件 GPU，不承诺硬件帧率。
- CPU 兜底沿用上游现有窗口合成路径，仍是最慢的一档，部分界面可能绘制异常。
- 旧版 `cpu_rendering` 布尔偏好会自动迁移到新的 `gpu_render_mode` 字符串偏好：旧值开启映射为 CPU 兜底，旧值关闭映射为硬件 GPU。
- 选择软件 GPU 但本机缺少 SwiftShader 库时，应用回退到现有硬件驱动列表，不会伪装成软件驱动已经加载。

### 兼容性与行为

- 保留上游已有触摸、返回、边缘滑动和音量键逻辑，本轮不新增手势映射。
- 保留现有系统驱动、Turnip 和 PanVK 驱动尝试顺序。
- SwiftShader 的 Android 构建补丁归档在 `gpu/patches/swiftshader/`，上游锁定提交记录在 `gpu/sources.lock`。
- 应用内更新检查、源码入口、Issues 和 APK 下载入口均指向本个人仓库；上游仓库仅用于归属和依赖说明。

### 本版已完成的本地校验

- `aapt2 dump badging` 显示包名 `dev.idroid.plus333`、versionCode `8`、versionName `1.1.4`，应用名 `iDroid Plus 333`。
- APK 原生代码为 `arm64-v8a`。
- APK 内包含 `lib/arm64-v8a/libvk_swiftshader.so`，大小 `48,895,784` 字节。
- 打包库 SHA-256 与驱动目录库一致：`fa9ef0976b763ff7b307d010d26dbce8b7cf3953eb97d7a44c4bede4410dc118`。
- `apksigner verify` 通过，调试证书 DN 为 `CN=iDroid debug`。
- SwiftShader 驱动为 ELF64 AArch64 共享库，仅依赖 `liblog.so`、`libnativewindow.so`、`libm.so`、`libdl.so` 和 `libc.so`。
- APK 大小 `67,783,917` 字节。
- 源码归档 SHA-256：`b4229edbe0af0cc0b9a6a50cb71b55404bc97e00bd8cca89fd46b09498c10f13`。

### 尚未完成的设备侧复核

- 硬件 GPU、软件 GPU、CPU 兜底三条路径的真机启动和界面绘制。
- 图形模式选择持久化、首启动图形步骤、旧偏好迁移和软件库缺失时的回退行为。
- Linux 环境无法构建的 iOS guest 守护进程、Metal/watch/macOS Mach-O bundle、音频驱动和相机 ISP，仍属于上游工具链兼容边界，不代表本分叉删除了这些源码。

### 上游归属

本分叉基于 [tiann/iDroid](https://github.com/tiann/iDroid)。SwiftShader 来自 [google/SwiftShader](https://github.com/google/swiftshader.git)，锁定提交为 `f004bd69ef474cdfebe9a61ebffab4d1d906de93`。分叉改动不替换上游版权、许可证或许可条款。
