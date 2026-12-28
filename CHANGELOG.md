# 更新日志

## 1.68.026.12.28.068 code 68 — 2026-12-28

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`（保持不变）
- versionName：`1.68.026.12.28.068`
- versionCode：`68`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 合并上游 `tiann/iDroid` `main` 123 个提交（upstream 头 `1d3faa58`，merge-base 为本轮 code67 提交 `6a2482d9`）。冲突解析保留 fork 的 `dev.idroid.plus333` 包名、启动池、看门狗、外部显示、文件桥、锁屏 PIN、手势盾、设备选择、图形模式、软件兼容开关、SIM/运营商/短信、拨号、2D 面容、锁屏桥接、Root 守卫调优、图标与自定义设备选择等既有功能。
- 上游搬迁后的 `ColorTransformState.java`、`DaemonClient.java`、`FolderStream.java` 等新类统一落在 `app/src/dev/idroid/plus333/`；工作流、Android 测试与主机测试中的真实源码目录同步到 plus333。合成测试桩内部仍使用旧桩包名，不影响 APK 包名。
- 通用 GPU 楼层调整：`bufferDeviceAddress` 与 `shaderInt64` 继续保留为地址相关必需前提；描述符堆数组、部分绑定、更新后绑定、采样/存储图像动态索引、texel buffer 绑定更新与 Bresenham 线光栅化移入可选能力链。管线 descriptor binding 与 layout flags 按 `DeviceProfile` 的对应布尔能力条件设置，缺少能力时由固定槽位管线或编码器自行拒绝，不在设备创建阶段误拒。
- 楼层与管线改动位于 `work/src/metal2vulkan/crates/metal2vulkan-runtime/src/floor.rs` 和 `work/src/metal2vulkan/crates/metal2vulkan/src/pipeline/link.rs`；对应补丁安装到 `gpu/patches/metal2vulkan/Descriptor-heap-arrays-and-line-rasterization-capability-optional.patch`，并追加到 `gpu/patches/metal2vulkan/series`。兼容判断只使用运行时枚举到的 API 版本、队列族、交换链扩展、内存类型、外部内存、格式、Feature 与核心限制，未新增 GPU 品牌、型号或设备名特判。
- `kernel/gpu.cpp` 合并上游 present pace hidden 参数路径，同时保留 fork 的 `gpu_status_active`、`gpu_sync_recorded`、`gpu_import_audit`、`gpu_status_retained` 诊断分支；`kernel/iosurface.h` 同时保留 fork 格式/Alpha 字段与上游 CICP Y'CbCr 矩阵字段。
- `scripts/build-apk.sh` 继续保留 fork 口径：不 strip 调试符号，直接复制 ikernel/ikernel18，GPU host 程序存在即打包；未采纳上游裁剪调试符号或额外存在性门禁。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，NDK r29，Go `/opt/go/bin`，Cargo `/home/user/.cargo/bin`；ikernel 与 ikernel18 经 NDK r29 重新编译，98 个目标完成，仅保留既有 unused variable 警告。
- Rust：`cargo check -p metal2vulkan-runtime -p metal2vulkan` 退出码 0；Android GPU 库与 Vulkan shim 重建成功，`build/gpu/driver/libidroid_vulkan.so` 与 `build/gpu/host/lib/libreims_vgpu.so` 已更新。当前工作副本缺少上游 pool/AHB 主机符号，本轮复用 code67 的 `gpu-host` 可执行文件；主机头文件与 Rust 工作副本 ABI 缺口仍未闭环。
- APK：`build/apk/idroid.apk` 编译成功；badging 为 `package=dev.idroid.plus333 versionCode=68 versionName=1.68.026.12.28.068`，原生 `arm64-v8a`，应用名 `iDroid Plus 333`；签名证书 SHA-256 `d46812030c5baff037d6885dd68bbf92937106e892f921f1247de7af58696f95`。
- APK 静态校验：classpath 2 个用例、dexdump 5 个用例、版本 5 个用例全部通过；翻译测试 18 个用例通过，`scripts/check-translations.py` 退出码 0；`gpu/perf` 29 个用例通过；站点静态测试 29 个用例通过。
- 未标记通过的校验：`tests/host` Python 套件仍有生命周期 Java 桩测试与 GPU C++ 合成主机测试失败；失败集中在测试桩缺少同包依赖、恢复后的主机头文件与上游合成测试接口不一致。`tools/fwprep` 主包因 vendored apfs API 字段不匹配编译失败，`aea` 与 `lzraven` 子包通过。本机为 x86_64 Linux，无法执行 arm64 C++ 主机测试；本机无 adb 与连接真机，GPU 真机行为不计为通过。
- APK：`release/idroid-1.68.026.12.28.068-code68.apk`，大小 83,331,026 字节，SHA-256 `986de046bea8a8f72035647df49b3afc132897494485b6e761d0a30deb29db8b`。
- 源码归档：`release/iDroid-Plus-source-1.68.026.12.28.068-code68.zip`，大小 9,659,279 字节，SHA-256 `529176bfc4dc9f584f896a94f60bde18e1ad0f3275fc51f1d8f8dda196aaa348`；归档排除 `build/`、`work/`、`.git/`、`release/`、`__pycache__/` 与 `.pyc`，产物不进入 Git 提交。

### 未闭环

- `bufferDeviceAddress`、`shaderInt64` 仍是必需前提；双 32 位地址拆分、固定槽位描述符 Shader 翻译降级与 Vulkan 1.0 硬件核心路径本轮未安全落地，CPU 合成兜底保留。
- SwiftShader `no graphics device (status 5)` 根因尚未区分：运行时楼层缺项、软件驱动初始化失败或扩展枚举过滤三者未在真机日志前闭环；本版不声称软件兜底已修复。
- P2 桥接（文件授权目录、剪贴板冲突、音频焦点与中断恢复、相机枚举切换、传感器单位坐标系、通知与网络状态）、独立 OpenGL ES 后端、新合成器与调度功耗策略仍未实现，仅见 `docs/compatibility-roadmap.md` 路线记录。
- 本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等固件侧二进制未构建，APK 不含这些组件，与历史版本口径一致。访客黑屏、紫屏、面板全黑、控制中心灰底、壁纸模糊层、弹窗占位、Home 指示条错位等画面问题仍待真机日志与帧画面复核，本版未断言修复。

## 1.67.026.12.27.067 code 67 — 2026-12-27

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`（保持不变）
- versionName：`1.67.026.12.27.067`
- versionCode：`67`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 合并上游 `tiann/iDroid` `main` 73 个提交（upstream 头 `fb7fa163`，merge-base `3b16fdf4`），基线为本轮 code66 提交 `2ea4972f`；合并提交 `f5965a46` 仅落在本地，未 push、未打发布标签、未创建 Release。
- 冲突解析全部保留 fork 既有改动：`kernel/bsd_fd.cpp`、`kernel/path.cpp` 保留 fork `syscall_compat.h` 并并入上游新系统头；`kernel/proc.cpp` 保留上游 `is_ui_shell`、`interactive_main_thread`、`frame_thread_sent` 并去除重复 `ending()`；`kernel/gpu.cpp` 采用上游队列跟踪与共享池块映射，fork 的 OpenContext 失败诊断分支并入上游失败分支；`MainActivity.java` 保留 fork 启动池 `BOOT_POOL`/`executeBoot`、五分钟看门狗 `watchBoot` 与 `MacExternalDisplay` 启动显示 ID，并入上游电池弹窗 dismiss。
- 跟随上游 Sileo → Irisin 重命名：`SileoBootstrap`/`SileoDownload` 改为 `PackageBootstrap`/`PackageDownload`，旧名文件移除；上游五个新类（`AirDropProvider`、`BatteryPrompt`、`CameraFlash`、`GuestAirDrop`、`WifiScanGate`）与两个 Package 类包声明统一为 `dev.idroid.plus333`；外部 URI authority `dev.idroid.panel.airdrop` 属清单声明的外部命名空间，按上游口径保留不改。
- `tools/fwprep/main.go` 命令名跟随重命名为 `bootstrap`，fork 的 `reopen-setup` case 与缓存条目保留；`.github/workflows/test.yml` 路径清单与测试类名统一到 plus333。
- 合并后修复编译与测试归属：`MainActivity.java` 清除 restart 分支残留的重复代码块，恢复 `bootWatch`/`bootWatched` 字段与 `Kernel.report(int, Runnable)`；主机 Java 测试类、AirDrop 桩包声明与导入、Python 主机测试（`test_guest_end.py`、`test_wifi_link.py`）中的包名路径统一到 plus333；`scripts/build-apk.sh` 无 Git 历史时的回退版本名对齐上游 `0.0-unknown`。
- code53 至 code66 全部 fork 功能保留：锁屏 PIN、手势盾、文件桥、设备选择、三档图形模式、软件兼容开关、SIM/运营商/短信、拨号、2D 面容、锁屏桥接、Root 守卫调优、图标、自定义设备选择，以及 `CommBridge`、`CrashLog`、`FaceLite`、`GestureShield`、`GlesProbe`、`HomeKey`、`Ipsw`、`MacExternalDisplay`、`PhoneBridge`、`TelecomBridge`、`UltraCenterActivity`、`UltraLockBridge`、`UltraLockStore`、`UltraPrefs`、`UltraTuning`、`UpdateApkProvider` 等 fork 独有类。通用兼容路线不变，未按 Mali-G52、Kirin810 或设备名添加特判。
- 通用 GPU 降级分桶（`gpu/host/vulkan_adapt.c`）：枚举 `shaderInt64`、`bufferDeviceAddress`、11 项 bindless 描述符能力和线光栅化扩展，按地址模型、bindless 描述符、线光栅化三类记录缺失数量。本层只记录降级桶，不启用缺失特性、不替代其翻译实现、不在主机层拒绝设备；地址拆分与固定槽位描述符翻译降级仍为后续路线，运行时门槛保持最终判定。

### 构建与校验

- 工具链：JDK 17（`/home/user/tooling/jdk17`），Android SDK Platform 37.0，NDK r29，Go 在 `/opt/go/bin`，Python 3.12.11；ikernel 经 NDK r29 重新构建为 `build/android/ikernel` 与 `ikernel18`。
- 主机 Python 单元测试（`tests/host`）：161 个用例通过，15 个按环境跳过；`gpu/perf` 28 个用例通过；`scripts/check-translations.py` 退出码 0；Java 主机单元测试 70 个测试类全部通过（含 `HostPrivilegeTest`、AirDrop 桩块）；站点静态测试 29 个通过；APK classpath、dexdump、版本三个构建校验脚本全部通过。
- APK badging：`package=dev.idroid.plus333 versionCode=67 versionName=1.67.026.12.27.067`，原生 `arm64-v8a`，应用名 `iDroid Plus 333`；签名校验通过 APK Signature Scheme v2 与 v3，v1、v3.1、v4 未启用。
- APK：`release/idroid-1.67.026.12.27.067-code67.apk`，大小 82,720,722 字节，SHA-256 `142ec2be1392d04d99bb37264f85be0869ca70066c6eb8d80624141963a1ba97`。
- 源码归档：`release/iDroid-Plus-source-1.67.026.12.27.067-code67.zip`；归档排除 `build/`、`work/`、`.git/`、`release/`、`__pycache__/` 与 `.pyc`，产物不进入 Git 提交；归档字节数与 SHA-256 以发布交付记录为准。
- `vulkanadapttest` 随通用缺口探测改动经 NDK r29 clang 交叉编译为 arm64 静态产物；主机 C++ 测试二进制为 arm64 交叉构建产物，本机为 x86_64 Linux，无法直接执行；`scripts/test-gpu.sh` 需要 adb 设备，本机无 adb 与连接设备，GPU 真机测试未运行，不计为通过。

### 未闭环

- 低端 Mali-G52 被运行时楼层拒绝后，SwiftShader 软件兜底仍报 `no graphics device (status 5)`：根因位于预编译 Rust 运行时的物理设备楼层判定，本机无设备可复现，运行时源码由 `gpu/sources.lock` 在构建期拉取、未纳入 Git 跟踪；本轮未放宽楼层，也未声称软件兜底已修复。status 5 同时可能来自运行时无可用物理设备或池主机内存被拒绝，两者在真机日志前无法区分。
- Vulkan 1.0 硬件核心路径、双 32 位地址拆分、固定槽位描述符等 Shader 翻译降级本轮未安全落地；CPU 合成兜底保留。
- P2 桥接（文件授权目录、剪贴板冲突、音频焦点与中断恢复、相机枚举切换、传感器单位坐标系、通知与网络状态）、P3 独立 OpenGL ES 后端、新合成器与调度功耗策略仍未实现，仅见 `docs/compatibility-roadmap.md` 路线记录。
- 本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等固件侧二进制未构建，APK 不含这些组件，与历史版本口径一致。访客黑屏、紫屏、面板全黑、控制中心灰底、壁纸模糊层、弹窗占位、Home 指示条错位等画面问题仍待真机日志与帧画面复核，本版未断言修复。

## 1.66.026.12.26.066 code 66 — 2026-12-26

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.66.026.12.26.066`
- versionCode：`66`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动（按二次分支改进建议承接 P0/P1 可落地项）

- 通用能力报告补充（`gpu/host/vulkan_adapt.c`，`learn_physical`）：在既有 API 档位、图形队列族、内存类型、`VK_KHR_swapchain` 探测之上，新增外部内存扩展 `VK_KHR_external_memory`、RGBA8/BGRA8 常见格式支持计数与核心限制（最大 2D 纹理尺寸、色彩附件数、内存分配数）的通用探测，输出一行能力报告。全部来自核心 1.0 查询与驱动自报扩展列表，无 Mali-G52、Kirin810、GPU 品牌或设备名分支；高级扩展或特性缺失仍只记警告，由运行时既有可选降级或 CPU 合成兜底承接，最小集是否满足由运行时门槛最终判定。
- 档位分类主机测试（`tests/host/vulkanadapttest.c`）：为 `api_tier` 的 1.0 / 1.1 / 1.2 / 1.3+ 分类补断言，覆盖 1.0 基线与 1.4 归入 1.3+ 的边界。
- 生命周期与单帧诊断注释（`gpu/host/surface_writes.hpp`、`gpu/host/swap_images.hpp`、`gpu/host/frame_trace.hpp`）：补注 Allocate→Import→Render→Submit→Present→Release 各阶段所有权与等待责任，以及单帧以 surface id 与 present 序列标识、阶段时间戳定位异常环节的诊断口径；本轮仅注释，未改变运行行为。
- 路线映射文档（`docs/compatibility-roadmap.md`）：把建议书 P0 基线治理、P1 GPU/显示/稳定性、P2 桥接与界面、P3 长期实验逐条映射到现有源码位置与状态；P2 文件/剪贴板/音频/相机/传感器/通知桥接与独立 OpenGL ES 后端仅记录为后续路线，本轮未实现。
- 文档同步：`README.md`、`docs/compatibility.md`、`site/llms.txt`、`site/index.html` 的版本号与功能清单更新为 code66；code53 至 code58 的锁屏 PIN、手势盾、文件桥、设备选择、三档图形模式、软件兼容开关、SIM/运营商/短信、拨号、2D 面容、锁屏桥接、Root 守卫调优、图标和自定义设备选择全部保留。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go 1.23.0，Cargo 缓存离线复用。
- 主机 Python 单元测试（`tests/host`）136 个用例通过，15 个按环境跳过；`gpu/perf` 28 个用例通过；翻译用例 18 个通过，`check-translations.py` 退出码 0；Java 单元测试清单 66 个类全部通过（含 `IconCacheTest`、`GpuCacheKeyTest`、`LockScreenTest`、`LocationProvidersTest`、`TouchSlotsTest`、`BluetoothSbcTest`、`BluetoothRfcommTest` 等），`HostPrivilegeTest`、`GpuDriverTest`、`TvRemoteTest` 通过。
- 站点静态单元测试（`scripts/test_build_site.py`）23 个用例通过；完整站点构建 `scripts/build-site.py` 在本机仍被沙箱网络阻塞：请求 GitHub Releases API 返回 `urllib.error.HTTPError: HTTP Error 403: Forbidden`，属环境网络限制，非源码回归，需联网 CI 环境复跑。
- APK badging：`package=dev.idroid.plus333 versionCode=66 versionName=1.66.026.12.26.066`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3，v1 / v3.1 / v4 未启用。
- Release APK：`idroid-1.66.026.12.26.066-code66.apk`，大小 81,876,946 字节，SHA-256 `9b4dec09b0762768bafc95502c077221bb15f441b2e7eabeffad6b3c567653da`。
- 源码归档：`iDroid-Plus-source-1.66.026.12.26.066-code66.zip`，大小 8,369,139 字节，SHA-256 `a698ff12b13e69a8ca2fd144fe9b037b08c096811c878bb9e2bee58979c6e9e0`；归档不含 `build/`、`work/`、`.git/`、`release/`。

### 未闭环

- Vulkan 1.0 硬件：运行时核心路径本轮未做 1.0 基线适配与真机验证；本版不声称 1.0 硬件 Vulkan 已可用。
- 双 32 位地址拆分、固定槽位描述符等 Shader 翻译降级本轮未安全落地；CPU 合成兜底保留。
- P2 桥接（文件授权目录、剪贴板冲突、音频焦点与中断恢复、相机枚举切换、传感器单位坐标系、通知与网络状态）、P3 独立 OpenGL ES 后端、新合成器与调度功耗策略均未实现，仅见 `docs/compatibility-roadmap.md` 路线记录。
- 色彩空间 / YUV 转换、启动状态机与安全模式、动态内存预算、图层 Z 序诊断、帧时间 P95/P99 与输入延迟指标未落地。
- `vulkan_adapt.c` 的探测诊断改动尚未重建进预编译 `libidroid_vulkan.so`；当前 APK 打包的驱动沿用 code58 预编译基线，诊断日志随下一次 GPU 驱动重建进入产物，渲染行为不受影响。
- 访客黑屏、紫屏、面板全黑、控制中心灰底、壁纸模糊层、弹窗占位、Home 指示条错位等画面问题仍待真机日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。

## 1.66.026.12.26.15 code 58 — 2026-12-26

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.66.026.12.26.15`
- versionCode：`58`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：合并 `upstream/main`（tiann/iDroid）23 个提交；合并冲突按 plus333 包名与 fork 既有译文解决，code53 至 code57 的锁屏 PIN、手势盾、文件桥、设备选择、三档图形模式、软件兼容开关、SIM/运营商/短信、拨号、2D 面容、锁屏桥接、Root 守卫调优、图标和自定义设备选择全部保留，未被上游覆盖。code57 的 Vulkan 实例扩展枚举过滤与重试、CPU 兜底衔接保持不变。
- 通用 Vulkan 能力分级（`gpu/host/vulkan_adapt.c`）：仅按驱动上报的 API 版本划分 1.0 / 1.1 / 1.2 / 1.3+ 档位，不出现 Mali-G52、Kirin810 或设备名分支；通过核心 1.0 查询探测图形队列族、内存类型数量与 `VK_KHR_swapchain` 交换链扩展，最小集信号缺失时记录警告；1.0 设备明确记录适配器不回填 1.1/1.2/1.3 核心，高级特性缺口依赖运行时既有可选降级或 CPU 合成兜底。最小可运行集是否满足仍由运行时门槛最终判定。
- 运行时门槛模型复核（`work/src/metal2vulkan/crates/metal2vulkan-runtime/src/floor.rs`）：`REQUIRED` / `OPTIONAL` 模型保持不变。`bufferDeviceAddress`、`shaderInt64`、`runtimeDescriptorArray`、`descriptorBinding*` 系列、`bresenhamLines`（线光栅化）仍属硬性必需特性，缺失即 BelowFloor；`OPTIONAL` 特性继续由翻译器按设备是否上报选择两种既有形态。本轮未为上述必需特性新增未经真机验证的降级路径。
- 设置界面保留：`SettingsActivity.java` 的 Java 自定义页面与导航结构原样保留，未采用上游任何整页布局替换；仅统一行内图标为一致的圆角线性描边风格——设备手机图标由实心改为描边，其余图标描边宽度归一为 2dp。共享矢量图同时作用于主机中心页，行为与功能不变。
- 测试对齐修复：`MacDesktopTest` 三处陈旧的默认码率/色彩预期对齐源码现行默认（M40 + 全范围色彩选项）；`UpdateSiteTest` 发布包名对齐工作流的 `iDroid-` 前缀；移除 zh-Hant `navigation.xml` 中重复的 `nav_pin`、`nav_pin_unavailable`、`nav_unpin` 键。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go 1.23.0，Cargo 缓存离线复用。
- 主机 Python 单元测试（`tests/host`）136 个用例通过，15 个按环境跳过；`gpu/perf` 28 个用例通过；翻译用例 18 个通过，`check-translations.py` 退出码 0；Java 单元测试清单全部通过（含 `IconCacheTest`、`GpuCacheKeyTest`、`LockScreenTest`、`LocationProvidersTest`、`TouchSlotsTest`、`BluetoothSbcTest`、`BluetoothRfcommTest` 等），`HostPrivilegeTest`、`GpuDriverTest`、`TvRemoteTest` 通过。
- 站点构建（`scripts/build-site.py`）在本机因沙箱网络无法访问 GitHub Releases API（HTTP 403）未跑完；属环境网络限制，非源码回归，联网 CI 环境复跑即可。
- APK badging：`package=dev.idroid.plus333 versionCode=58 versionName=1.66.026.12.26.15`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3。
- Release APK：`idroid-1.66.026.12.26.15-code58.apk`，大小 81,876,946 字节，SHA-256 `064468972209fbfd7304989f9d64ddc7979723c18fb67c6a6d49384d7afd7400`。
- 源码归档：`iDroid-Plus-source-1.66.026.12.26.15-code58.zip`，大小 8,360,246 字节，SHA-256 `1311aa4cb2b108ad179856c061a2ae84e90fd294874b8abef9fb8340f52a009e`。

### 未闭环

- Vulkan 1.0 硬件：运行时核心路径本轮未做 1.0 基线适配与真机验证，1.0 设备能否满足最小集仍由运行时门槛判定；本版不声称 Vulkan 1.0 硬件已经可用。
- 双 32 位地址拆分、固定槽位描述符等 shader 翻译降级本轮未能安全落地；CPU 合成兜底保留，相关缺口待后续轮次在真机日志与帧画面确认后闭环。
- SwiftShader 软件 Vulkan 主机受同一套运行时必需特性约束；实例扩展过滤重试沿用 code57，未对软件后端做厂商特判。
- 访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。电话短信、拨号、面容和锁屏桥接需要相应 Android 权限、访客文件协议配合以及真机日志确认实际效果。

## 1.65.026.12.25.01 code 57 — 2026-12-25

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.65.026.12.25.01`
- versionCode：`57`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：合并 `upstream/main`（tiann/iDroid）11 个提交——内核沙箱文件存在性探测策略、Camera2 60 fps 视频采集与预览、kevent 线性 data_out 缓冲推进与定时器数学饱和、`VK_EXT_shader_tile_image` 无 feedback_loop 一致性支持、ABI 基线重复键拒绝、`kern.clockrate` 应答、接收权限环形引用与深递归消除、advisory 记录锁与定时命令 `bsdlocktest`、SileoDownload 符号链接/坏列表/句柄泄漏加固、`/proc/pid/stat` 解析与计数数学溢出与 UB 防护、线程 Mach voucher 与有效 persona 解析。
- Vulkan 实例创建回退：`gpu/host/vulkan_adapt.c` 在 `vkCreateInstance` 前枚举后端实际广告的实例扩展，过滤掉后端不支持的实例扩展；若过滤后创建仍返回 `VK_ERROR_EXTENSION_NOT_PRESENT (-7)`，再以过滤后的扩展列表重试一次。实例层与应用信息原样透传；设备扩展过滤与既有运行时特性门槛保持不变。
- CPU 兜底衔接：`app/src/dev/idroid/plus333/Gpu.java` 记录探针拒绝（`REFUSED`/`NO_HOST`）状态，`cpuBootAllowed` 在探针拒绝或主机启动失败时放行 CPU 合成；`Kernel.java` 在探针返回后记录结果。系统驱动 → Turnip/PanVK → SwiftShader 软件 Vulkan → CPU 合成的原有顺序不变；所有 Vulkan host 尝试被拒绝后不再停留在未处理的无图形设备状态，CPU 合成路径正常接管。
- 图标缓存复查：`IconCache.java` 与 `IconCacheTest.java` 的缓存重建路径、符号链接/目录校验、`--gpu-not iconservicesagent` 注入时机经核查与测试覆盖一致，未发现有日志证据支持的代码缺陷；一次性修复启动、缓存索引与位图一起移出的原有语义保留不变。
- code53 至 code56 的旧功能完整保留：锁屏 PIN、手势盾、文件桥、设备选择、三档图形模式、软件兼容开关、SIM/运营商/短信摘要、短信收发监听、拨号呼叫、2D 面容、锁屏状态桥接、受 Root 守卫的调优逻辑、图标和自定义设备选择均未移除。
- 设备诊断口径：日志中的 HUAWEI BAH3-W09、Kirin 810、Mali-G52 Vulkan 1.1.97 仍低于 metal2vulkan/reims-vgpu 的运行时门槛，缺失项属于系统驱动能力缺口。本版未改动运行时门槛，不声称 Mali 硬件 Vulkan 已经可用；SwiftShader 主机仍受同一套运行时特性约束，所有 Vulkan 主机尝试失败后继续落到 CPU 合成路径。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go 1.23.0；App Java 与 GPU 驱动测试 Java 编译零 error，APK 经 zipalign 对齐与签名。
- 主机 Python 单元测试（`tests/host`）136 个用例通过，15 个按环境跳过；`gpu/perf` 28 个用例通过；`scripts` 目录 132 个用例中 3 个为 code56 基线既有的版本回退路径环境性失败（临时目录无 Git 历史，脚本回退默认版本名 1.20，与本轮改动无关）。翻译完整性校验退出码 0；`tests/android/test_translations.py` 18 个用例通过；站点构建测试 23 个用例通过；`GpuDriverTest`、`IconCacheTest` 通过；其余主机 Java 单元测试按 CI 清单运行，4 个 `app/tests` 配对测试与全部 `tests/android` 测试通过。
- APK badging：`package=dev.idroid.plus333 versionCode=57 versionName=1.65.026.12.25.01`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3。
- Release APK：`idroid-1.65.026.12.25.01-code57.apk`，大小 81,803,218 字节，SHA-256 `3115054a9f4329c9cd54a7336fae34bd3d3ea53e8800900d566cb102eb8c6cbf`。
- 源码归档：`iDroid-Plus-source-1.65.026.12.25.01-code57.zip`，大小 8,256,251 字节，SHA-256 `fe64437934e167d4252632fb336cbcc7fe6199cdd109a514002822d0986bc51d`。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。电话短信、拨号、面容和锁屏桥接需要相应 Android 权限、访客文件协议配合以及真机日志确认实际效果。

## 1.64.026.12.25.06 code 56 — 2026-12-25

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.64.026.12.25.06-code56`
- versionCode：`56`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- GPU 回退链：AUTO 且用户未预先选择 CPU 时，保留内置 SwiftShader 的 SERVICES 兜底尝试。旧过滤逻辑会移除所有 `cpuRendering` 尝试，导致系统 Mali 驱动被运行时门槛拒绝后，软件 Vulkan 主机没有机会启动。
- 启动门槛：记录当前已启动的 SwiftShader SERVICES 主机；Kernel 不再把这个已启动的软件主机误判为未经选择的纯 CPU 启动。系统驱动、Turnip、PanVK、SwiftShader、CPU 合成的原有顺序，以及探测语义、分辨率选择、壁纸缓存和 GPU-only 服务列表保持不变。
- code53 至 code55 的旧功能完整保留：锁屏 PIN、手势盾、文件桥、设备选择、三档图形模式、软件兼容开关、SIM/运营商/短信摘要、短信收发监听、拨号呼叫、2D 面容、锁屏状态桥接、受 Root 守卫的调优逻辑、图标和自定义设备选择均未移除。
- 设备诊断口径：日志中的 HUAWEI BAH3-W09、Kirin 810、Mali-G52 Vulkan 1.1.97 仍低于 metal2vulkan/reims-vgpu 的运行时门槛，缺失项属于系统驱动能力缺口。本版不声称 Mali 硬件 Vulkan 已经可用；SwiftShader 主机仍受同一套运行时特性约束，所有 Vulkan 主机尝试失败后继续落到 CPU 合成路径。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go；App Java 与 GPU 驱动测试 Java 编译零 error，APK 经 zipalign 对齐与签名。
- 主机 Python 单元测试 136 个用例通过，15 个按环境跳过；翻译完整性校验退出码 0；站点构建测试 23 个用例通过；`GpuDriverTest` 通过。
- APK badging：`package=dev.idroid.plus333 versionCode=56 versionName=1.64.026.12.25.06-code56`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3。
- Release APK：`idroid-1.64.026.12.25.06-code56.apk`，大小 81,754,066 字节，SHA-256 `f8b204f3af5cc2506c1d72bfb8fb22a9e1ddf040021a88a3ef42851d221918b5`。
- 源码归档：`iDroid-Plus-source-1.64.026.12.25.06-code56.zip`，大小 8,173,953 字节，SHA-256 `9be888e0cffc6ab855a12b8f15bd0f42faf5209b56a05479ebcae71c03009bb5`。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。电话短信、拨号、面容和锁屏桥接需要相应 Android 权限、访客文件协议配合以及真机日志确认实际效果。

## 1.64.026.12.25.05 code 55 — 2026-12-25

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.64.026.12.25.05-code55`
- versionCode：`55`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 关于页仓库链接：`UpdateSite.REPO` 由上游 `tiann/iDroid` 改为 `lqy20111226pm-arch/iDroid-Plus`；`UpdateCheck` 的 GitHub API、最新 Release 地址、订阅 feed、源码行和 Releases 行随之指向本分叉仓库。`SettingsActivity` 网站行不再显示 `idroid.run`，与源码行同样显示 `github.com/lqy20111226pm-arch/iDroid-Plus`。代码注释和补丁里的上游 issue、PR 归属引用按许可证与署名要求保留，不改成本分叉地址。
- code53/code54 旧功能完整保留：锁屏 PIN、手势盾、文件桥、设备选择、三档图形模式、软件兼容开关、GPU 回退链、SIM/运营商/短信摘要、短信收发监听、拨号呼叫、2D 面容、锁屏状态桥接和受 Root 守卫的调优逻辑均未移除。
- 安装兼容性复核：code53 与 code54 签名证书 SHA-256 相同，code55 沿用同一调试签名；APK 仅打包 `arm64-v8a`，`minSdkVersion` 26、`targetSdkVersion` 37，v2 与 v3 签名校验通过，zip 对齐校验通过。本轮未取得手机安装器拒绝文字、设备 Android 版本和 CPU ABI，因此不断言旧包安装失败已由代码修复；若 code55 仍被拦截，需要安装器提示原文和设备版本信息才能继续定位。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go；App Java 与测试 Java 编译零 error，APK 经 zipalign 对齐与签名。
- 主机 Python 单元测试 136 个用例通过，15 个按环境跳过；翻译完整性校验退出码 0；站点构建测试 23 个用例通过。
- APK badging：`package=dev.idroid.plus333 versionCode=55 versionName=1.64.026.12.25.05-code55`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3。
- Release APK：`idroid-1.64.026.12.25.05-code55.apk`，大小 81,754,066 字节，SHA-256 `4ce791ed10508ceb5aae6ae2317e8d9ec0244bea4d464e4d2245f30aa6587d01`。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。电话短信、拨号、面容和锁屏桥接需要相应 Android 权限、访客文件协议配合以及真机日志确认实际效果。

## 1.64.026.12.25.04 code 54 — 2026-12-25

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.64.026.12.25.04-code54`
- versionCode：`54`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：并入 `upstream/main`（tiann/iDroid）`f2bb1400..d6c15bcd` 的 16 个提交，覆盖 `UpdateCheck` 边界读取与缓存写入加固、`mkfifoat` 系统调用、iOS 屏幕与挖孔适配、IOKit 事件退役与隐藏展示节流、巴西葡萄牙语、多语言翻译补齐、macOS 前台键盘独占、Companion 键确认保留、无电 SIM 状态抑制、IPA 预检边界与 NUL 加固、tvOS 虚拟 HDMI 音频、GPU/perf 启动命令失败状态、ADPF 会话关闭重置、站点 release JSON 本地化解码、fwprep 符号链接 NUL 加固与 ARM64 指令兼容测试。
- fork 旧功能保留：`LockScreen`、`Pin`、`HostPrivilege`、`PrivilegeBinderProvider`、`PrivilegeRootServer`、`AndroidFolder`、`IosFiles`、`IosFileTree`、`GuestFiles`、`LocationLink`、`CellularLink`、`GestureShield`、`MacExternalDisplay`、`MainActivity`、`SettingsActivity`、`Gpu` 与既有图标资源、文件桥、设备选择、锁屏 PIN、手势盾、三档图形模式、软件兼容开关和系统驱动、Turnip、PanVK、软件 Vulkan、CPU 合成顺序均未移除。
- Ultra 主机侧桥接：`TelecomBridge` 读取 SIM、运营商、网络类型、信号、本机号码与默认网络摘要，可发送短信、读取收件箱；`CommBridge` 监听访客短信请求、运营商信息、来电与短信到达文件，并注册短信广播和电话状态监听；`PhoneBridge` 校验号码后按 `CALL_PHONE` 权限选择直接呼叫或打开拨号盘。这些桥接运行在 Android 主机侧，访客对应文件协议与原生组件仍需真机日志验证。
- 2D 面容与锁屏状态：`FaceLite` 使用 Camera1 前置摄像头、16×16 灰度向量、余弦相似度和 SharedPreferences 保存模板，不依赖 ML 包或 Google 服务。`UltraLockStore`、`UltraLockBridge` 与既有 `LockScreen`、`Pin` 分离，保存访客原生锁屏 PIN、salt/hash、启用状态、面容就绪和主机锁定状态；本版不替换现有主机锁屏与 PIN。
- 受守卫的 Root 调优：`UltraPrefs`、`RootShell`、`UltraTuning` 在无 `su` 或未授权时只保存未授权状态，不修改 governor、进程优先级或系统动画；Root 可用时才生成刷新率、CPU/GPU governor、进程优先级脚本。未接入 FairPlay/DRM 商店同步、Xposed/LSPosed 隐私模块、AppleLink、UltraRelay 与机型伪装访客内核参数。
- GPU 回退补强：`Gpu` 增加 `hostStartupFailed` 与 `cpuBootAllowed`；显式 CPU 选择和 `no-gpu` 文件保留 code52/code53 原行为，所有硬件、Mesa、SwiftShader host 尝试结束或拒绝设备后允许 CPU 合成。`Driver.SOFTWARE` 初始 Probe 改为服务加速模式，SwiftShader 失败后仍可继续落到 CPU 合成。Mali-G52 缺少 `VK_EXT_line_rasterization`、`bufferDeviceAddress`、`shaderInt64`、`runtimeDescriptorArray`、部分 descriptor binding 能力等 Vulkan 1.2 缺口仍属于设备驱动限制，本版不断言硬件或软件 Vulkan 已修复。
- 冲突取舍：上游 `dev.idroid.panel` 路径继续对齐到本地 `dev.idroid.plus333`；`MainActivity` 保留 fork 专属 `MacExternalDisplay`，同时并入上游 `KeyboardCapture`；`build-apk.sh` 同时保留旧主机兼容库、中继库和上游键盘独占库；测试包名与工作流类名适配本地 fork 包名。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go；App Java 与测试 Java 编译零 error，APK 经 zipalign 对齐与签名。
- 主机 Python 单元测试 136 个用例通过，15 个按环境跳过；翻译完整性校验退出码 0；站点构建测试 23 个用例通过。
- APK badging：`package=dev.idroid.plus333 versionCode=54 versionName=1.64.026.12.25.04-code54`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3。
- Release APK：`idroid-1.64.026.12.25.04-code54.apk`，大小 81,754,066 字节，SHA-256 `c143fc495eba9d5dcfb8228473fbe9fc750cf5e3cac91e883cc55c703c40bd65`。
- 源码归档：`iDroid-Plus-source-1.64.026.12.25.04-code54.zip`，大小 8,172,220 字节，SHA-256 `3ad44840bc0d0a1d3c09221b0ec9bee3764b9ccfa2432b696685b71b8bbaa27dc8`。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄、锁屏/FairPlay 等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。电话短信、拨号、面容和锁屏桥接需要相应 Android 权限、访客文件协议配合以及真机日志确认实际效果。

## 1.64.026.12.25.03 code 53 — 2026-12-25

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.64.026.12.25.03`
- versionCode：`53`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：并入 `upstream/main`（tiann/iDroid）87 个提交，目标提交 `f2bb1400`。覆盖 Bluetooth Classic 发现与 RSSI 保留、fwprep H.264 预设、IOSurface 空闲事务列表、`mach_port_mod_refs` 权限与计数校验、sendfile 头尾 iovec 访客内存校验、GPU 设备丢失后的命令缓冲收尾、渲染通道 begin/end 逐条记录、空闲命令队列缓冲回收、定位乱序与粗跳过滤及 CarPlay GPS+Fused 双提供方、CarPlay 低延迟 AVC mode 11、Bluetooth RFCOMM 拆除帧容错、高通驱动 `bufferDeviceAddressCaptureReplay` 禁用、BGRA10_XR 无序原位混合、shm fork 挂起修复、CarPlay OEM 触摸描述符与旋钮按钮摇杆、Mali r56p0 黑边、多输出 XR 混合矩阵键、预编译回放隔离、CarPlay TCP 端口绑定、BundleAssets 符号链接与 NUL 路径加固、面板按住命令、Watch/Mac 方向越南语与中文翻译、面板帧魔数尺寸音频头校验、XmlParser 边界深度闭合标签加固，以及主机与访客测试和固件准备链路加固。
- fork 功能保留：`dev.idroid.plus333` 包名、HomeKey、CrashLog、GlesProbe、Ipsw、UpdateApkProvider、MacExternalDisplay、自定义设备选择、面板偏好、三档图形模式、软件兼容开关、CPU 兜底、系统驱动、Turnip、PanVK、软件 Vulkan 回退顺序、既有图标资源、Android 文件桥与锁屏/PIN 逻辑均保留。上游锁屏接收器生命周期并入 `MainActivity`，不替换现有 `LockScreen`、`Pin` 与 `PanelView` 锁屏接口。
- 第三方 FruitFrame/iDroid-Ultra 评估：只移植低风险的 `GestureShield`。两条透明边缘条拦截 Android 返回滑动，音量上键与下键同时按下切换锁定；状态写入本地 `panel` SharedPreferences，不依赖 Root、Xposed 或第三方锁框架。`UltraRoot` 的 CPU/GPU 调频、`sched_boost`、renice 与 `oom_score_adj` 写入因系统状态风险未接入；`GalleryBridge` 因现有 `AndroidFolder`、`IosFiles`、`IosFileTree` 文件桥已覆盖而未重复接入；`FaceLite`、`LockStore`、`LockBridge`、`HostLockSync` 与现有锁屏/PIN 和摄像头耦合，未单独接入；`CommBridge`、`TelecomBridge`、`PhoneBridge` 需要电话短信权限与访客协议，未接入；`StoreAuto` FairPlay 解密重签与 `PrivacyXposed`、LSPosed 模块未接入。
- GPU 运行库：补丁工作副本上的 reims-vgpu 主机库、shader 编译辅助程序与 `gpu-host` 已重建；编译输出仅含既有未使用代码警告。打包 SwiftShader 仍沿用历史预构建产物，与上一版口径一致。
- 冲突取舍：上游 `dev.idroid.panel` 路径继续对齐到本地 `dev.idroid.plus333`；`iosurface.cpp` 保留 fork 富 Surface 诊断字段初始化，同时并入上游 `slots_used` 与事务计数字段；测试脚本的面板包路径已适配本地 fork 包名。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go；ikernel 双目标编译链接成功，App Java 编译零 error，APK 经 zipalign 对齐与签名。
- 主机 Python 单元测试 132 个用例通过，15 个按环境跳过；翻译完整性校验退出码 0；站点构建测试 23 个用例通过。
- APK badging：`package=dev.idroid.plus333 versionCode=53 versionName=1.64.026.12.25.03`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3。
- Release APK：`idroid-1.64.026.12.25.03-code53.apk`，大小 81,643,371 字节，SHA-256 `139bd1cb6aab7feec03bf011eccae32e8b0f570767f5183b2c5d398c558a3d45`。
- 源码归档：`iDroid-Plus-source-1.64.026.12.25.03-code53.zip`，大小 8,055,932 字节，SHA-256 `a781659d9f0e960fe5feb030e8d39fb964d44a08b0d83955d0c4855a5f2b2045`。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。

## 1.64.026.12.25.02 code 52 — 2026-12-25

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.64.026.12.25.02`
- versionCode：`52`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- Android 10 GPU 门槛修复：GPU 宿主能力判断由 API 30 放宽到 API 29；API 29 即 Android 10 设备不再在图形向导被硬性判为“需要 Android 11”。API 低于 30 的宿主进程启动时通过 `LD_PRELOAD` 预加载 `libhost-compat.so`，补入 `memfd_create`、`pthread_cond_clockwait` 等 Android 11 libc 符号；Android 9 及更早版本仍不满足 GPU 宿主门槛。设备 Vulkan 驱动无法完成探测时，继续走既有软件 Vulkan 或 CPU 渲染兜底，本版不承诺所有 Android 10 设备都可硬件 GPU 渲染。
- 图形模式选择：设置页加入硬件 GPU、软件 GPU、CPU 兜底三种模式；软件模式选择打包的 SwiftShader Vulkan 兼容驱动，软件兼容开关保留兼容回退路径。驱动策略按已选模式过滤候选，原有系统驱动、Turnip、PanVK、软件 Vulkan 与 CPU 合成回退链不被替换。
- 上游基线：本轮不新增上游合并，本地仍基于 code51 已并入的 `upstream/main` 提交 `b0020f93`；`minSdkVersion` 维持 26，`targetSdkVersion` 维持 37，高版本 Android 渲染、网络与输入路径不替换。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go；App Java 编译零 error，APK 经 zipalign 对齐与签名。
- APK badging：`package=dev.idroid.plus333 versionCode=52 versionName=1.64.026.12.25.02`，原生 `arm64-v8a`；签名校验通过 APK Signature Scheme v2 与 v3。
- Release APK：`idroid-1.64.026.12.25.02-code52.apk`，大小 81,012,587 字节，SHA-256 `e17f1368130272796e9f9c32fe0ea6be0b4d063f9b3e15124893256ff708bd71`。
- 源码归档：`iDroid-Plus-source-1.64.026.12.25.02-code52.zip`，大小 7,811,717 字节，SHA-256 `689354301d142fce02c9a63d202d975b6f97ff4dba5e7edc8fcb4d190af08499`。
- 校验备注：Python 仓库套件共运行 109 个用例，3 个失败集中在既有版本号回退路径测试，与本轮 GPU 门槛和图形模式改动无关；GPU patch 目录既有 orphan 清单警告仍为 code51 基线遗留，本轮未改动这些补丁。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。

## 1.63.026.12.25.01 code 51 — 2026-12-25

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.63.026.12.25.01`
- versionCode：`51`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：在 code50 基线之上并入 `upstream/main`（tiann/iDroid）104 个提交，目标提交 `b0020f93`；覆盖 Apple Watch 与 iPhone 双面板联动、Camera2 焦点与曝光补偿、后置摄像头缩放比例转发、S Pen 兼容、Mac 显示器横竖屏设置、CarPlay 蓝牙链路保留、剪贴板文件发送、鼠标输入归类、macOS 快捷键与输入方向、IPC 端口代际、本机 DNS 解析、信号与访客指针边界加固、sendfile、硬件特性 sysctl、视频编码器回退，以及罗马尼亚语、越南语、印尼语翻译补齐。
- 冲突取舍：fork 专属的 HomeKey、CrashLog、GlesProbe、Ipsw、UpdateApkProvider、MacExternalDisplay、自定义机型与面板逻辑全部保留；上游 `dev.idroid.panel` 源码、类引用、测试、脚本与 socket 名称继续对齐到 `dev.idroid.plus333`。`MainActivity` 去掉 `final` 以保留上游 `WatchActivity` 子类；上游生命周期代际与锁屏退休链路本轮不移植，避免依赖未迁移的 `LockScreen` 状态机而引入回归。
- GPU 适配：并入上游异步拷贝循环 32 位计数、VFX buffer 绑定与宿主 GPU 地址解析、Mali kbase scoreboard 掩码、全部 Qualcomm 驱动的原位读取 workaround、GPU 性能采样在启动超时与 PID 复用时的失败处理；fork 原有 Turnip 偏好列表 `SM6475`、`SM7150`、`SM7150-AB`、`SM7150-AC` 与 Android 12 以下守卫保留。驱动选择仍走系统驱动、Turnip、PanVK、软件 Vulkan 与 CPU 窗口合成的既有回退顺序，不替换高版本硬件渲染路径。
- 资源合并：上游 companion、媒体控制、后台音频、右缘 Home 等新增字符串进入对应语言；fork 既有译法与占位符规则保留，重复字符串键已去除。兼容性口径保持 `minSdkVersion` 26、`targetSdkVersion` 37；root/LSPosed 模块、IPA 商店、对象池重构、设置门槛绕过等缺少真机验证的第三方改动本轮不引入。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go；ikernel 双目标编译链接成功，App Java 与全部测试 Java 编译零 error。
- 主机 Python 测试 119 个用例通过、15 个按环境跳过；翻译校验退出码 0；站点构建测试 18/18 通过。
- APK badging：`package=dev.idroid.plus333 versionCode=51 versionName=1.63.026.12.25.01`，原生 `arm64-v8a`；APK 经 zipalign 对齐与签名。
- Release APK：`idroid-1.63.026.12.25.01-code51.apk`，大小 81,012,587 字节，SHA-256 `e50f3b0621e398991446558bd29f1d6dc4c36f8757d0a3de257a433c04e7a63e`。
- 源码归档：`iDroid-Plus-source-1.63.026.12.25.01-code51.zip`，大小 7,703,332 字节，SHA-256 `351357914a6263c5014a9cc4f3296a5d71ae8adead8dca2cac3f0945327e987b`。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。本机无 iOS SDK，访客音频、相机、安装器、DNS、定位、蜂窝、游戏手柄等二进制未构建，APK 中不包含这些组件，与历史版本口径一致。

## 1.62.02.2.12.24.03 code 50 — 2026-12-24

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.62.02.2.12.24.03`
- versionCode：`50`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：并入 `upstream/main`（tiann/iDroid）提交 `648bf35b`（#4115，手机 SIM 卡与运营商信息显示到 iOS 状态栏）；`CellularLink`、`CellularMapping`、`kernel/cellular.*` 链路与蜂窝资源按 fork 包名 `dev.idroid.plus333` 对齐，清单同时保留 fork 的安装包权限与上游的 `READ_PHONE_STATE`。
- 参考分支评估：查阅 `open-accel/KryoX`、`LEGNiX-zch/iDroid-4.14`、`Chen178245/iDroid-plus-mod`、`hmascs/iDroid-plus`、`hetianming/iDroid-Android` 五个第三方分支；只移植不改变高版本行为、可由能力探测自动回退的低风险项，其余依赖额外组件、缺少本机测试或属于关闭安全提示的改动不引入。
- 旧内核映射回退：`kernel/vm.cpp` 对 `MAP_FIXED_NOREPLACE` 做单次探测，探测不支持时先读取 `/proc/self/maps` 确认访客地址范围未被占用，再以 `MAP_FIXED` 精确预留；支持该标志的 4.17 及以上内核继续走原路径，预留失败仍按原逻辑 `fatal`。
- 内核门槛：`Setup.java` 无 PAuth 设备的最低内核版本由 4.19 放宽到 4.14；PAuth 设备的 5.13 判定、prctl 探测与探测失败时的版本回退保持原样，高版本路径不做替换。
- GPU 驱动选择：`Gpu.java` 的 Turnip 偏好 SoC 列表在 `SM6475` 之外补充 `SM7150`、`SM7150-AB`、`SM7150-AC`，覆盖骁龙 730 / 730G / 732G；Android 12 以下不启用该偏好的原有守卫保留。
- 兼容性口径：`minSdkVersion` 维持 26、`targetSdkVersion` 37；下载并发、对象池与缓冲重构、root/LSPosed 模块、IPA 商店、大核绑核、设置门槛绕过等第三方改动本轮不移植，避免在缺少真机测试时引入回归。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0，build-tools 35.0.0，NDK r29，Go 1.23.0；APK 经 zipalign 对齐与签名。
- ikernel 双目标编译链接成功；App Java 与单元测试 Java 编译零 error；APK badging 为 `package=dev.idroid.plus333 versionCode=50 versionName=1.62.02.2.12.24.03`，原生 `arm64-v8a`；站点脚本 16 用例通过，翻译校验退出码 0。
- Release APK：`idroid-1.62.02.2.12.24.03-code50.apk`，大小 80,725,646 字节，SHA-256 `a9e67627f065b319a11d394908767ddd0a0232eb03b94581f2c8f700b2ab1767`。
- 源码归档：`iDroid-Plus-source-1.62.02.2.12.24.03-code50.zip`，大小 7,513,391 字节，SHA-256 `74ef7abcf50ffa18eff061931c3d6988a5215a01f355a8eaf095e06c6bd80e01`。

### 未闭环

访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。蜂窝状态栏守护程序需要 iOS SDK 签名，本机未构建，APK 中不包含该二进制，与其他 guest 组件口径一致。

## 1.61.0.26.12.12.01 code 49 — 2026-12-23

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.61.0.26.12.12.01`
- versionCode：`49`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：并入 `upstream/main`（tiann/iDroid）自 code47 基线以来的 95 个提交，对齐到 v0.12.0；包含可选 iOS 锁屏离开与返回、imagent 按需启动、守护进程脏状态优先回收、kevent、IPC、线程、文件系统、sysctl、IOSurface 等路径的 copy_in/copy_out 加固，kill 权限按 XNU 语义校验，DeviceMotion 传感器跨刷新率保持活跃，高屏宽手机沉浸式选项，设置搜索纳入全部内置语言，GPU 共享堆纹理、固定 2D 视图、RGB10_420_2P 采样、深度附件与无绘制 Load 解析等修复，摄像头后置缩放跨视频格式保留，刘海双屏手机分栏状态栏恢复。
- fork 保留：HomeKey 主页按键、CrashLog 崩溃记录、GlesProbe 探针、Ipsw 固件解析、UpdateApkProvider 更新提供者、MacExternalDisplay 外接显示，以及自定义机型选择、面板宽高与缓存成员落盘逻辑继续保留，未被上游覆盖。
- 包名对齐：上游 `dev.idroid.panel` 源码目录、类引用、测试源码、脚本包名与 GPU socket 命名统一改写为本地 `dev.idroid.plus333`，与 manifest 包名和编译目录一致。
- 资源并入：上游新增的 fil、bn、cs、hi、ms、nl、pl、ro、th、uk 等语言目录与 tv、媒体控制、后台音频等字符串随合并进入；既有 fork 译文、占位符规则与合规措辞保留，站点仓库链接继续指向本分叉。
- 构建校验：App Java 与测试 Java 编译零 error，APK badging 为 `dev.idroid.plus333` versionCode 49 versionName `1.61.0.26.12.12.01`，原生 `arm64-v8a`；站点脚本 16 用例通过。
- 未闭环：访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，本版未断言修复。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0 与 build-tools 35.0.0，NDK r29，Go 1.23.0；APK 经 zipalign 对齐与签名。
- Release APK：`idroid-1.61.0.26.12.12.01-code49.apk`，大小 80,488,078 字节，SHA-256 `d10ac7b1882b4c87cc7853d7526a68796cff240d06b359be87e2863e7c81ecd9`。
- 源码归档：`iDroid-Plus-source-1.61.0.26.12.12.01-code49.zip`，大小 7,497,027 字节，SHA-256 `17911bf1d19404cd78a70910e74a4c0c4df853f882d264b18af813c07df54e66`。

## 1.60.1.12.22.03 code 48 — 2026-12-23

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.60.1.12.22.03`
- versionCode：`48`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 多语言补齐：`ar`、`b+zh+Hant`、`de`、`es`、`fr`、`in`、`ja`、`ko`、`ru`、`tr`、`vi`、`zh` 共 12 个语言目录相对默认英文的缺失字符串全部补齐；新建各语言缺失的 `setup_assistant.xml`；同一 key 跨语言语义对齐，占位符编号与类型原样保留，专有名词不译。
- 合规措辞：关于页主体与固件归属统一为「所选访客操作系统」与「固件归其所有者、按其许可使用，本应用不打包固件、不隶属于任何平台厂商」口径；软件 GPU 兼容条目继续说明回退路径由处理器执行、帧率慢于可用硬件 GPU，不承诺硬件级流畅度，无绝对化或夸大表述。
- 代码基线：沿用 code47 已合并的 `upstream/main` 与 OpenDroid 移植改动，本轮不改内核、图形驱动与安装链路；App 侧 Java 与全部测试 Java 编译零 error，翻译资源经 `check-translations.py` 校验各语言 720/720 齐全。
- 未闭环：访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，未在本版断言修复。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0 与 build-tools 35.0.0，NDK r29，Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=48 versionName=1.60.1.12.22.03`，原生代码 `arm64-v8a`。
- Release APK：`idroid-1.60.1.12.22.03-code48.apk`，大小 79,713,934 字节，SHA-256 `6ac3a834453e393f50bef8fef4b90175128999477b6e6abd79bc00b42f90118a`。
- 源码归档：`iDroid-Plus-source-1.60.1.12.22.03-code48.zip`，大小 6,417,650 字节，SHA-256 `56802d86629b8bba733af70a2aed7ece0168e94871ea9dc0db8c8aad63aff5fd`。

## 1.60.1.12.22 code 47 — 2026-12-22

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.60.1.12.22`
- versionCode：`47`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：继续合并 `upstream/main`（tiann/iDroid）最新提交，并入 GPU 驱动策略 `DriverPolicy` 重构、CarPlay 与蓝牙电话链路、Camera 数据源模型、固件看门狗续传等上游改动；fork 三档图形模式 `RenderMode`、软件兼容开关、CrashLog、GlesProbe、UpdateApkProvider、HomeReady poller 与 SwiftShader 补丁目录保留。
- 第二上游合并：参考 `Awdndczs/OpenDroid` 移植 iOS 18 显示链路探针：重复 IOMFB 调用计数、首次 swap 二十秒看门狗；设置页状态栏与导航栏沉浸，关于页去掉官网入口。
- 编译状态：双内核 ikernel / ikernel18（aarch64 ELF）重新链接通过；App 侧 Java 与全部测试 Java 编译零 error，仅 Kotlin 注解与 deprecation 无害告警；工作树无残留冲突标记。
- 未闭环：访客黑屏、紫屏、控制中心灰底、壁纸模糊缺失、弹窗按钮重叠、切换面板全黑、块纹摩尔纹、Home 指示条错位等真机画面问题仍需日志与帧画面复核，未在本版断言修复。

### 构建与校验

- 工具链：JDK 17，Android SDK Platform 37.0 与 build-tools 35.0.0，NDK r29，Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=47 versionName=1.60.1.12.22`，原生代码 `arm64-v8a`。
- Release APK：`idroid-1.60.1.12.22-code47.apk`，APK 大小 79,648,398 字节。
- APK SHA-256：`e7fbdde048524bcc8c1d9de28524edbdec4445342a9375c678b811b1c1b52990`
- 源码归档：`iDroid-Plus-source-1.60.1.12.22-code47.zip`，源码包大小 6,376,300 字节。
- 源码包 SHA-256：`6fcae4f93ddecbba740d9342b6148e8a2b59ab66285f63b95225acbd26d81fc0`

## 1.60.1.12.21 code 46 — 2026-12-21

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.60.1.12.21`
- versionCode：`46`
- 原生 ABI：`arm64-v8a`

### 本轮实质改动

- 上游合并：在 fork 基线之上合并 `upstream/main`（tiann/iDroid）最新提交，补齐 PanelLink 罗盘运动、CameraLink 屏幕模式、FirmwareDownload watchdog 与成员续传、Device appCryptex、AvcProtocol SPS/PPS 解析、BootStats 灵动岛模式等上游能力；fork 专属 CrashLog、GlesProbe、UpdateApkProvider、HomeReady poller、三档图形模式与 SwiftShader 补丁目录全部保留。
- 第二上游合并：参考 `Awdndczs/OpenDroid`（https://github.com/Awdndczs/OpenDroid ，基于 tiann/iDroid v0.11.0，GPL-3.0-or-later）移植多 iOS 版本支持：`ikernel18` 独立内核目标（编译期 `IDROID_IOS18=1` 分派）、iOS 18.6.1 缓存补丁与 UUID 分派、设置向导重跑（reopen-setup）、App 侧按根版本选择 `libikernel18.so`。
- 文档归属：README 与 NOTICE 绑定两个上游仓库 URL 及 GPL-3.0-or-later 许可来源；OpenDroid 改动清单见 NOTICE.md。
- 机型与 Home 键：并入 `Ipsw.java` 固件版本选择器（`assets/ipsw.txt` 机型固件表）与 `HomeKey.java` 实体 Home 键视图；`Device.java` 增加机型表、面板几何与 `files/iphone.txt` 持久化；`FirmwareDownload.java` 按归档规则选择成员并回写成员清单；`FirmwareInstall.java` 为自选机型估算安装权重；`PhoneDisplay.java`、`MainActivity.java`、`SettingsActivity.java` 按机型面板几何适配。
- 编译状态：双内核 ikernel / ikernel18（aarch64 ELF）、主机端与安卓端 fwprep 编译通过；App 侧 Java 编译零 error，仅 deprecation 警告；无残留冲突标记。

## 1.51 code 45 — 2026-12-19

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.51`
- versionCode：`45`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.51-code45.apk`
- 源码归档：`iDroid-Plus-source-1.51-code45.zip`

### 本轮实质改动

- 上游合并：在 1.50 code44 基线之上合并 `upstream/main` 两条提交：vm/mig 允许大尺寸 macOS `map_anon` 并实现 `mach_vm_remap_new`，GPU 在实时描边预览中保留标量片段颜色；fork 的 IOSurface 诊断、GPU 状态机、CPU fallback、retained frame、图层 fence/Alpha 保护与内存防护全部保留。
- 音频宿主链路：`kernel/hostlink.cpp` 格式头补充采样率 8000–192000 Hz、声道 1–2、位宽仅 16/32-bit 的边界拒绝；格式记录短读不再等待残缺头，直接结束连接；延迟缓冲按 size_t 计算避免乘法溢出。`tests/host/audiolinktest.cpp` 新增越界声道格式被拒绝的用例，覆盖格式协商、断开重连与错误格式拒绝。Android 侧 `AudioLink.java` 的 16-bit PCM、32-bit Float 编码选择、短读帧边界、断连清理与退出释放沿用既有实现。
- Surface 与图层复核：BGRA8/RGBA8 通道顺序、stride、plane offset、Alpha 与预乘标志诊断沿用既有记录；fence 超时、swap reply 失败、Present 被拒三条路径继续保留上一帧有效画面；面板图层失败时 Alpha 置零，不用纯灰或纯黑背景覆盖。未新增替代 GL surface、context 或 framebuffer，未把 Metal 翻译成 OpenGL，宿主 EGL/GLES 探针保持只读。
- IPA 链路：`test_ipa_preflight` 23 项、`IpaPayloadTest`、`IpaSpaceTest`、`InstallJobsTest` 沿用既有覆盖；半成品 staging 目录在失败时清理，符号链接目标做 bundle 内包含校验。日志中 appex `host signal 9` 属访客 jetsam 内存回收，与安装解包、进程 spawn 失败分开归因；缺少真机加载日志时，本轮不改动安装与解包流程，文档不写成 IPA 启动已修复。
- 历史问题复核：`DisplayLink.setDisplayRefreshRate` JNI 导出存在于当前上游代码；PanelLink/CameraLink 启动失败关闭套接字与线程，HomeReady FileObserver 不可用时由轮询线程兜底，BootStats 空值由调用侧兜底，圆角面板背景由 Alpha 门禁控制。

### 校验与未闭环边界

- 缺少真机帧缓冲、纹理对象、stride、预乘 Alpha 与合成链路证据，控制中心灰底、壁纸纹理与模糊层缺失、弹窗缩略图占位、黑屏、紫屏、块纹、摩尔纹、弹窗重叠、Home 指示条错位、切换面板全黑均不标记为已修复；文档只记录回退、防护与已通过的本地测试。
- Mali-G52 低于运行时 Vulkan floor，SwiftShader 直接加载后缺扩展报错、`gpu-host: no graphics device` 属设备驱动与运行时特性缺口；探针只读，不创建替代渲染上下文。
- 壁纸层、模糊层、弹窗层、控件层的 Alpha、blend mode、层级顺序与重复合成由 SurfaceFlinger 与访客合成器完成；Android 侧不重排图层。Widget、Poster 扩展进程被内存回收后的缓存重建发生在访客运行时，Android 侧无对应位图缓存可裁。
- IPA “无法加载进入进程”的失败阶段与报错无设备日志支撑；本地只验证归档结构、符号链接与解包前校验，进程内加载问题需后续真机日志定位。访客 HAL 音频驱动与 Metal bundle 依赖 iOS SDK 工具链，Linux 构建不重建。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29，Rust stable 1.100.1 + nightly-2026-11-03；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=45 versionName=1.51`，原生代码 `arm64-v8a`。
- 测试：host 测试套件通过（adb 缺失项跳过），fwprep Go 测试经 apfs 补丁包装通过，IPA preflight 23 项，patch series reims-vgpu 61、metal2vulkan 111 匹配；Java 主线 GlesProbe、GpuDriver、BootStats、BootWait、UpdateSite、UpdateFeed 全部退出码 0。
- APK SHA-256：`5ccd8d188733c188ffb9956208a8cd438ac48a28f309bd428d90a560287c2deb`
- APK 大小：72,525,135 字节
- 源码包 SHA-256：`b67665c6eab95c0eab1f7bbf6a2de53082f9882183e2f13661a6ce93a6eb59fe`
- 源码包大小：5,562,395 字节

## 1.50 code 44 — 2026-12-19

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.50`
- versionCode：`44`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.50-code44.apk`
- 源码归档：`iDroid-Plus-source-1.50-code44.zip`

### 本轮实质改动

- 上游合并：在上一基线 `aa75adc` 之上合并 `upstream/main`，九条图形提交（视图延后释放、half4 mad 与 half-to-float varying、buffer-backed 线性附件写入、命令缓冲 handler `_Block_copy`、GLES 自底向上与 MSAA resolve、图像先于 GPU 等待释放、Adreno 6xx 可选 16-bit 存储、1D 纹理数组单切片视图、不支持视口坐标提交前失败）进入合并树；fork 的 IOSurface 诊断、GPU 状态机、CPU fallback、retained frame 与 Android 图层保护全部保留。
- 缓冲区描述符防护：`app/jni/display.c` 在原有宽高、layers、BLOB 校验之外补充零格式拒绝；接受的描述符记录宽高、层数与格式，非法句柄释放后不覆盖槽位内既有有效 buffer，上一帧继续保留。
- 通道与帧保留复核：BGRA8/RGBA8 的通道顺序、Alpha 标志、预乘标志、色彩空间与 stride 诊断沿用既有 Surface 记录；fence 等待超时、swap reply 失败、Present 被拒三条路径继续保留上一帧有效画面，不提交空帧或黑帧。像素通道置换与色彩矩阵转换属于宿主 Rust 运行时职责，ikernel 不访问像素。
- 音频链路：合并后的访客音频驱动、`kernel/hostlink.cpp` 格式头与 `AudioLink.java` 统一支持 16-bit PCM 与 32-bit Float 两种线编码；格式头 magic、采样率、通道数、位宽校验保留，AudioTrack 按位宽选择 PCM_16BIT 或 PCM_FLOAT。本地无设备音频轨迹可定位的新增缺陷；访客 HAL 驱动需 iOS SDK 工具链，Linux 构建不重建。
- IPA 链路：`test_ipa_preflight` 23 项、`IpaPayloadTest`、`IpaSpaceTest` 全部通过；解包、中央目录、条目数与可执行文件名校验保留。缺少真机崩溃或启动日志时，不把进程加载失败归因到某个具体代码段，本轮不改动安装与解包流程。
- Rust 运行时重建：`reims-vgpu`、`metal2vulkan` 补丁系列落地后重建 `libreims_vgpu.so`、`reims-vgpu-compile`、`gpu-host` 与 Vulkan shim。
- Vulkan 实例扩展复核：可选实例扩展按驱动枚举结果剔除；运行时 floor 必需扩展若驱动缺失，`vkCreateInstance` 仍会失败，这是设备驱动支持缺口，不因重编译改变。

### 校验与未闭环边界

- 缺少真机帧缓冲、纹理对象、stride、预乘 Alpha 与合成链路证据，访客黑屏、紫屏、块纹、摩尔纹、弹窗重叠、Home 指示条错位、切换面板全黑均不标记为已修复；文档只记录回退、防护与已通过的本地测试。
- Mali-G52 低于运行时 Vulkan floor，SwiftShader 直接加载后缺扩展报错、`gpu-host: no graphics device` 属设备驱动与运行时特性缺口；探针只读，不创建替代渲染上下文，不把 Metal 翻译成 OpenGL，不替代 Vulkan host。
- 壁纸、模糊层、弹窗层、控件层的 Alpha、blend mode、层级顺序与重复合成由 SurfaceFlinger 与访客合成器完成；Android 侧不重排图层，本轮只保证无效描述符不进入图层。Widget、Poster 纹理位于访客各自进程，内存压力下由访客 jetsam 回收；Android 侧无对应内存位图缓存可裁。
- IPA “无法加载进入进程”的失败阶段与报错无设备日志支撑；本地只验证归档结构与解包前校验，进程内加载问题需后续真机日志定位。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29，Rust stable 1.100.1 + nightly-2026-11-03；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=44 versionName=1.50`，原生代码 `arm64-v8a`。
- 测试：`test_gpu_unconfirmed_swap` 6/6，站点 13/13，IPA preflight 23 项，fwprep Go 测试通过，patch series reims-vgpu 61、metal2vulkan 110 匹配；Java 主线 GlesProbe、GpuDriver、BootStats、BootWait、UpdateSite、UpdateFeed 全部退出码 0。
- APK SHA-256：`5acfbeed9f7ea173e9ef4470f9fc7708b08468e620896907d21fd4e23c8a8ef8`
- APK 大小：72,516,943 字节
- 源码包 SHA-256：`13919100d058d7479576a6531454baf00e8e69958abfb14395ae6f4a21303c07`
- 源码包大小：5,550,542 字节

## 1.49 code 43 — 2026-12-19

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.49`
- versionCode：`43`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.49-code43.apk`
- 源码归档：`iDroid-Plus-source-1.49-code43.zip`

### 本轮实质改动

- 上游合并：`fetch upstream/main` 后合并入 fork main，冲突按 fork 侧包名 `dev.idroid.plus333` 与既有夹具保留；上游提交 `ab9709aa`（gpu: present a swap once its writers are submitted #3422）的 fence、SYNC_FD、swap reply、Present 顺序与 retained frame 语义已在合并树核对一致；`518a2562`（kernel: wake only the process watchers an event concerns #3421）只处理 watcher 唤醒范围，未作为图形修复引入。
- YUV 平面校验：`kernel/iosurface.cpp` 的 `pages_for_gpu` 校验循环对 biplanar 420f 表面补充色度平面半分辨率判定，plane 1 必须为 `ceil(width/2) × ceil(height/2)`，并拒绝零宽或零高平面；stride、offset、size、分配大小、宽高原有校验保留。校验失败的 Surface 不读取，槽位保留上一帧有效画面。
- Android 缓冲区描述符校验：`app/jni/display.c` 在 `AHardwareBuffer_recvHandleFromUnixSocket` 后调用 `AHardwareBuffer_describe`，宽高必须大于零、layers 至少为 1、格式不得为 BLOB；非法句柄释放并记录日志，不覆盖槽位内既有有效 buffer。
- 内存压力分级日志：`IdroidApp.onTrimMemory` 按 complete、moderate、background、running 分级记录回收级别；Android 侧无非关键缓存可裁，访客 Poster、Widget 纹理位于各自进程，由访客 jetsam 回收。

### 校验与未闭环边界

- 像素通道置换、BGRA8/RGBA8 与 420f 的色彩矩阵转换属于宿主 Rust 运行时职责，ikernel 不直接访问像素；本轮内核与 Android 侧只做平面布局、描述符与帧保留防护，不声称像素转换已修复。
- 设备 HUAWEI BAH3-W09 的 Mali-G52 低于运行时 Vulkan floor，SwiftShader 直接加载后 `vkCreateInstance` 仍报 `Extension specified does not exist`，`gpu-host: no graphics device (status 5)`；这些是设备驱动与运行时特性缺口，不因本轮重编译消失。探针只读，不创建替代渲染上下文，不把 Metal 翻译成 OpenGL，不替代 Vulkan host。
- 10:51 日志中 BGRA8/RGBA8 的 channel order mismatch 仍走 CPU copy fallback；CollectionsPoster 压缩格式 `0x26386630` 被拒后反复重试 1290×2796 线性格式、Poster/Widget 在 memory level 17–20 被 jetsam 回收，属宿主运行时缓冲池与纹理淘汰范畴，本轮未新增淘汰代码。
- 缺少真机帧缓冲、纹理对象、stride、alpha 预乘与合成链路证据，访客黑屏、紫屏、块纹、摩尔纹、弹窗重叠、Home 指示条错位、切换面板全黑均不标记为已修复；文档只记录回退与防护结果。12-16、12-17 的 OOM `pthread_create` 与 DisplayLink `UnsatisfiedLinkError` 为历史记录，未计入本轮图形根因。
- 本轮不改动 IPA 安装链路。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=43 versionName=1.49`，原生代码 `arm64-v8a`。
- 测试：`test_gpu_unconfirmed_swap` 6/6，站点 13/13，host triagelog 通过，fwprep Go 测试通过，patch series reims-vgpu 56、metal2vulkan 101 匹配；Java 主线 GlesProbe、GpuDriver、BootStats、BootWait、UpdateSite、UpdateFeed 全部退出码 0。
- APK SHA-256：`27170bfb1a80fa2de1118a9386aec3621324a2ece7b3d61b862d575d3e2e5445`
- APK 大小：72,467,791 字节
- 源码包 SHA-256：`cf1a15231de788d2060482b3fa3336e9b92422ee13515803a14501172f8edfc0`
- 源码包大小：5,381,374 字节

## 1.48 code 42 — 2026-12-19

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.48`
- versionCode：`42`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.48-code42.apk`
- 源码归档：`iDroid-Plus-source-1.48-code42.zip`

### 本轮实质改动

- 音频链路：`kernel/hostlink.cpp` 将音频 Unix 监听 fd 提前到 `listen_main` 启动期预创建，`audio_main` 复用同一监听 fd，退出线程时不再关闭监听；`audio.sock` 在访客音频服务打开设备之前存在，消除 `AudioLink` 首连 `No such file or directory` 的重复报错。
- Vulkan 实例扩展剔除：`gpu/host/vulkan_adapt.c` 在调用真实 `vkCreateInstance` 前枚举已列出的实例扩展，只保留枚举列表内存在的启用扩展；枚举不可用时原样透传，避免 SwiftShader 报 `Extension specified does not exist`。
- Rust 运行时重建：`work/src/reims-vgpu` 与 `work/src/metal2vulkan` patch series 重新对齐后全量落地，`libreims_vgpu.so`、`reims-vgpu-compile`、`harness` 与 `gpu-host` 重新编译打包；`scripts/build-gpu.sh` 的许可证收集对未链接的 jemalloc 目标改为可选跳过并写明系统分配器口径。

### 校验与未闭环边界

- 本机 Mali-G52 仍低于运行时 Vulkan 要求，SwiftShader 缺扩展、`gpu-host: no graphics device (status 5)` 的设备侧问题不因本轮重编译消失；Surface CPU copy fallback、420f 双平面布局与压缩格式 `0x26386630` 被拒后的线性格式重试保持 code41 诊断口径。
- 访客黑屏、紫屏、花斑、控制中心块状纹理与摩尔纹、弹窗按钮与正文重叠、Home 指示条错位、切换面板全黑均未标记为已修复；探针只读，不创建替代渲染上下文，不把 Metal 翻译成 OpenGL，不替代 Vulkan host。Rust 运行时本轮已重建，但缺少真实帧缓冲证据，不声称访客 Metal/Vulkan 合成已修复。
- Poster/Widget 缓冲池 LRU 淘汰属宿主 Rust 运行时范畴，本轮未新增淘汰代码，内存压力下的 buffer 复用与缩小留待后续。
- `AudioLink` 修复结论与图形问题分开陈述，不计入图形闭环。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=42 versionName=1.48`，原生代码 `arm64-v8a`。
- APK SHA-256：`18375c306489cded4e242ae35e46f0b423dfe1ccd82b1135bcb583c7b7aac9ff`
- APK 大小：72,418,639 字节
- 源码包 SHA-256：`6ad0b963e9a9a5fc1b3a34b70e4880a47dcc28df6415cc7efc66fc21db09ffed`
- 源码包大小：5,295,159 字节

## 1.47 code 41 — 2026-12-19

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.47`
- versionCode：`41`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.47-code41.apk`
- 源码归档：`iDroid-Plus-source-1.47-code41.zip`

### 纹理导入与通道顺序审计

- GLES/EGL 纹理导入诊断继续核对 BGRA8/RGBA8 通道顺序、Alpha 预乘标志、色彩空间标签与行跨度；内核不交换通道、不执行像素转换，通道顺序不匹配与转换结果由宿主运行时负责。
- 分层记录 Surface ID、FourCC、宽高、stride、plane offset、Alpha、通道顺序、预乘标志、色彩空间、同步状态与槽位。

### 黑屏与紫屏分类记录

- 黑屏、紫屏按可疑类别记录：未初始化纹理、通道顺序错误、Alpha 缺失、帧同步竞争、内存回收导致的 Surface 失效；类别为诊断标签，内核不据此判定根因。
- 纹理导入、渲染或 Present 任一环节失败时保留上一帧有效画面并进入备用合成，记录回退原因；不强制覆盖黑色图层，不提交空帧或黑帧。

### 日志证据对应口径

- 本机 Mali-G52 低于运行时 Vulkan 要求，SwiftShader `vkCreateInstance` 缺扩展，`gpu-host: no graphics device (status 5)`；Surface 全部走 CPU copy fallback。
- BGRA8 与 RGBA8 Surface 均记录通道顺序必须与 GPU 导入格式一致；420f 为 alpha=0 双平面，plane0 512x512 stride 512 offset 0 size 40000，plane1 256x256 stride 512 offset 40000 size 20000。
- CollectionsPoster 压缩格式 `0x26386630` `'&8f0'` 创建被拒后重试线性格式；多个 Poster 与 Widget 扩展在内存 level 19 到 20 被 jetsam 回收，Surface 失效风险按 `surface-reclaimed` 类别留待日志复核。

### 边界与未闭环问题

- Android 宿主侧 EGL/GLES 仍是只读探针和适配保护：不创建替代渲染上下文，不把 Metal 翻译成 OpenGL，不替代 Vulkan host。
- 本地缺少 vgpu/metal2vulkan 运行时源码，本轮只补 Android 侧诊断、状态记录与回退保护；黑屏、紫屏、访客花斑、控制中心块状纹理与摩尔纹、弹窗按钮与正文重叠、Home 指示条错位、切换面板全黑均未标记为已修复访客 GPU 合成。
- `AudioLink` socket 报错属于独立音频链路，不计入图形结论。

### 许可证区分

- 继续沿用 `NOTICE.md`：分叉新增改动仅供个人学习、研究与非商用评估；上游 GPL/LGPL 代码与 MIT、BSD、Apache 等第三方组件保留各自原始许可证，仓库主 LICENSE 保持 GPL-3.0-or-later 不变。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=41 versionName=1.47`，原生代码 `arm64-v8a`。
- APK SHA-256：`6901f370a79feeb1bd14ad1b4fcf40cde796d153e8788771cf9e37e9487642f2`
- APK 大小：69,965,135 字节
- 源码包 SHA-256：`3fff3963b7d54ab3f7b382db9aace6994b6a300b5486566b151534d50c0500ca`
- 源码包大小：5,293,413 字节

## 1.46 code 40 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.46`
- versionCode：`40`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.46-code40.apk`
- 源码归档：`iDroid-Plus-source-1.46-code40.zip`

### 纹理格式与通道顺序诊断

- GPU 采样目标格式优先记录为 BGRA8；IOSurface 为 RGBA8 时，转换决策记录源 FourCC、目标 FourCC、通道顺序与 Alpha 复查结果。内核不执行像素通道转换，转换与 Alpha 复核属于宿主运行时；未知格式仍禁止进入 GPU 采样路径。
- 颜色错乱、泛紫、纹理异常的日志携带源格式、目标格式、通道顺序和 Alpha 校验结论，便于区分格式错配与采样/合成问题。

### 双缓冲槽位状态记录

- Surface 增加前后槽位诊断记录：0 前槽、1 后槽；GPU 读取当前槽位时的槽位归属按帧记录。实际双缓冲缓冲交换、槽位轮换属于宿主运行时，内核只记录槽位状态，不替代缓冲管理。
- Present 只消费已完成帧的状态记录；跨帧覆盖风险由宿主运行时的帧完成顺序保证，本轮不实现运行时双缓冲。

### 行跨度与平面布局校验明细

- 行跨度只使用 Surface 显式 BytesPerRow，继续禁止默认 `stride = width × bytes_per_pixel`。
- 进入 GPU 放置前逐平面校验：行跨度是否满足行元素字节、平面偏移加长度是否落在分配范围内、平面尺寸是否超出表面范围、行跨度是否按行对齐；校验失败记录具体 Surface ID、平面序号、stride、offset、长度、分配大小与拒绝原因。未对齐的行跨度记录审计告警，仍走 CPU 复制路径。

### 分层合成顺序与 Alpha/模糊阶段诊断

- 新增图层标签诊断钩子，按壁纸背景层、Alpha 混合层、模糊层、控制中心 UI 层、应用汇总切换层记录 Surface ID、格式、宽高、stride、平面偏移、Alpha、同步状态与槽位。
- 排查路径按不透明背景、透明背景、恢复模糊三个阶段记录；重复合成与错误覆盖属于访客合成器顺序问题，本轮不改动图层合成实现。

### Fence/SYNC_FD 超时与备用帧保护

- 交换链路识别等待失败结果：每帧 fence 等待未在超时内完成时，记录超时状态与超时毫秒数，保留上一帧有效画面，不向合成器提交空帧或黑帧；同步状态新增 3 表示 fence 超时保留帧。
- 每帧独立同步对象的创建与等待属于宿主 GPU 运行时；本轮不删除同步等待，也不在内核侧伪造 fence 对象。

### 应用切换面板全黑的区分记录

- 底部液态玻璃应用切换面板全黑的排查先区分两类来源：宿主 PanelView 输出空帧，或访客应用汇总界面自身合成失败。逐层记录壁纸、模糊层、UI 层、切换层的 Surface ID、格式、宽高、stride、平面偏移、Alpha、同步状态与 Present 结果；失败时保留上一帧有效画面，不强制盖成黑色。

### 边界与未闭环问题

- Android 宿主侧 EGL/GLES 仍是只读探针和适配保护：不创建替代渲染上下文，不把 Metal 翻译成 OpenGL，不替代 Vulkan host。探针补充 config id 与 caveat 只读属性。
- 本地缺少 vgpu/metal2vulkan 运行时源码，本轮只补 Android 侧诊断、状态记录与回退保护；访客花斑、控制中心块状纹理与摩尔纹、弹窗按钮与正文重叠、Home 指示条错位、切换面板全黑均未标记为已修复访客 GPU 合成。
- `AudioLink` socket 报错属于独立音频链路，不计入图形结论。

### 许可证区分

- 继续沿用 `NOTICE.md`：分叉新增改动仅供个人学习、研究与非商用评估；上游 GPL/LGPL 代码与 MIT、BSD、Apache 等第三方组件保留各自原始许可证，仓库主 LICENSE 保持 GPL-3.0-or-later 不变。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=40 versionName=1.46`，原生代码 `arm64-v8a`。
- APK SHA-256：`e051abaab1599c9717d87e6cde5801d51d40d0f74cb155e22f0aa5534f0ad8da`
- APK 大小：69,961,039 字节
- 源码包 SHA-256：`4aba2ac975f7cc48ff0d1e716468cd5177676413d96fabd4874a585f1c000bf9`
- 源码包大小：5,291,332 字节

## 1.45 code 39 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.45`
- versionCode：`39`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.45-code39.apk`
- 源码归档：`iDroid-Plus-source-1.45-code39.zip`

### EGL 探针扩展（只读边界不变）

- 探针在首个 EGL 配置上补充 `EGL_RENDERABLE_TYPE`、`EGL_SURFACE_TYPE`、`EGL_NATIVE_VISUAL_ID`、`EGL_BIND_TO_TEXTURE_RGBA`、`EGL_BIND_TO_TEXTURE_RGB`、`EGL_ALPHA_MASK_SIZE` 等只读属性；GLES 能力位通过 renderable type 位掩码推断 ES1/ES2/ES3 支持情况，不创建 context 后调用 GL 查询字符串。
- 探针仍只初始化并终止默认 EGL 显示；不创建 GL surface、context 或 framebuffer，不创建替代渲染上下文，不把 Metal 命令翻译为 OpenGL，也不替代现有 Vulkan host。
- Mali-G52 / Android 10 API29 设备上，可用与缺失能力以探针日志为准：display、config、renderable type、surface type、GLES 版本位与扩展字符串逐项记录；缺失项归类为宿主适配限制，不归因于访客 UI 合成。

### 纹理格式、行跨度与平面布局诊断

- 内部格式诊断覆盖 BGRA8、RGBA8、YUV 420f 等已知 FourCC；格式表记录是否带 Alpha 通道。创建日志输出 alpha=0/1，并标注 BGRA/RGBA 通道顺序须与 GPU 导入格式一致，ikernel 本身不交换通道。
- 行跨度只读取 Surface 提供的显式 BytesPerRow，禁止默认 `stride = width * bytes_per_pixel`；未知格式在 `pages_for_gpu()` 直接拒绝进入 GPU 采样路径，不假定每元素字节数。
- 各平面单独输出 Surface ID、格式、宽高、行跨度、平面偏移与尺寸；布局校验覆盖行跨度是否满足格式要求、总内存长度是否足够、平面起始偏移是否正确、纹理尺寸是否超出有效范围。
- Alpha 混合排查路径保留为分层验证：不透明背景先验证纹理，再恢复透明，最后恢复模糊；代码侧只记录 Alpha 标志与通道顺序，预乘与混合修正属于访客渲染链路，本轮不声称已修复。

### 同步状态与备用合成保护

- Surface 同步状态分三态记录：0 未同步、1 等待 GPU 完成、2 写入完成后再被读取；提交进入宿主时记 Pending/1，提交或交换成功记 Active/2。
- Present 被宿主拒绝、或交换回复失败时，该 Surface 标记保留上一帧有效画面（frame retained）并进入 CPU 备用合成路径；失败原因、同步状态与 Present 结果逐层写入日志。
- 双缓冲缓冲交换、每帧独立同步对象与 Fence/SYNC_FD 超时等待属于宿主 GPU 运行时职责；本地缺少 vgpu/metal2vulkan 运行时源码，本轮只在 ikernel 状态记录、日志分类与回退保护层面落地，不删除同步等待，也不声称运行时双缓冲已实现。

### 边界与未闭环问题

- Android 宿主侧 EGL/GLES 只是探针和适配保护；本轮不创建替代渲染上下文，不把 Metal 翻译成 OpenGL，不替代 Vulkan host。
- 本地未重建 Rust `reims-vgpu` 与 `metal2vulkan` 运行时；访客 UI 花斑、控制中心背景块状纹理、弹窗按钮与文字重叠、Home 指示条错位，以及底部液态玻璃滑动切换的任务切换面板完全无法加载、整屏全黑，均属于访客 UI 合成与 Surface 布局问题，文档不写死为已修复访客 GPU 合成。
- `AudioLink` socket 报错属于独立音频链路，不计入图形结论。

### 许可证区分

- 继续沿用 `NOTICE.md`：分叉新增改动仅供个人学习、研究与非商用评估；上游 GPL/LGPL 代码与 MIT、BSD、Apache 等第三方组件保留各自原始许可证，仓库主 LICENSE 保持 GPL-3.0-or-later 不变。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=39 versionName=1.45`，原生代码 `arm64-v8a`。
- APK SHA-256：`9729e8e0f92ce9247ae97ac9930a13a556881fdc01309f4dd35d363ad8f11713`
- APK 大小：69,961,039 字节
- 源码包 SHA-256：`26400d7b10afd58edf485e368a4e9e9b68b0fb0238bbd0643f2a25827c6795a4`
- 源码包大小：5,287,641 字节

## 1.44 code 38 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.44`
- versionCode：`38`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.44-code38.apk`
- 源码归档：`iDroid-Plus-source-1.44-code38.zip`

### GPU 拒绝原因分类诊断

- Surface 按 Device、Surface、Memory、Pipeline、Present、Fallback 六类记录拒绝阶段：设备宿主缺失或记录损坏、Surface 格式与布局、内存偏移与长度越界、上下文/管线创建失败、宿主拒绝提交帧、备用路径切换结果。
- 新增像素格式识别表，记录常见 FourCC、平面数与每元素字节数；多平面分别计算尺寸、步长和偏移。未知格式与压缩格式不假定每元素 1 字节，压缩格式保留明确 FourCC 与兼容性结论，布局缺少显式步长时拒绝计算。
- Surface 状态机为 `CPU_SURFACE` → `GPU_PENDING` → `GPU_ACTIVE` / `CPU_FALLBACK`：GPU 拒绝后不再把该 Surface 当作 GPU 资源；交换与提交成功置为 Active，宿主拒绝或交换回复失败置为 Refused/Fallback 并记录具体原因。
- 分级处理：满足零拷贝条件走 GPU 原位路径；不满足零拷贝但数据可访问走已验证的 CPU 复制路径；格式或内存布局确实不支持时记录分类原因再回退，不再在 `pages_for_gpu()` 失败后笼统返回 `kIOReturnUnsupported`。
- 创建日志记录 FourCC、格式名、各平面步长/偏移/尺寸、Surface RAM 位置与是否位于 RAM；不在 Surface RAM 的图像明确标注进入 CPU 复制路径。

### 麦克风链路线程复用

- `MicLink` 工作线程改为常驻：失焦时在线程等待标志位上挂起，重新获焦后复用同一线程，不再随窗口焦点快速切换反复新建线程，避免 `pthread_create` 线程堆积导致 OOM。
- 线程启动捕获 `OutOfMemoryError`，启动失败时降级关闭麦克风链路并记录日志；旧线程退出前不提前清空线程字段。

### EGL/GLES 诊断信息

- 只读探针在默认 EGL 显示初始化成功后，补充首个 EGL 配置的 RGBA、深度、模板尺寸与 surface 类型摘要。
- 探针仍只初始化并终止默认 EGL 显示；不创建 GL surface、context 或 framebuffer，不把 Metal 命令翻译为 OpenGL，也不替代现有 Vulkan host。Android 面板链路使用 `AHardwareBuffer` 与 `ASurfaceControl`，EGL 仅用于只读诊断。

### 许可证区分

- 新增 `NOTICE.md`：本分叉新增改动仅供个人学习、研究与非商用评估；上游 GPL/LGPL 代码与 MIT、BSD、Apache 等第三方组件保留各自原始许可证，fork 不能单方面更改上游许可，仓库主 LICENSE 保持 GPL-3.0-or-later 不变。
- README 与兼容性文档保留上游许可与分叉改动定位的区分描述。

### 未闭环的图形与控制中心问题

- 花斑条纹、摩尔纹、液态玻璃模糊与控制中心命令到达情况仍需真机帧画面、纹理、FIFO 读者进程和 installd 日志复核；本轮无真机帧缓冲与读者进程，不声称上述问题已修复。
- 本轮未重建 Rust `reims-vgpu` 与 `metal2vulkan` 运行时；Vulkan、纹理采样、帧缓冲格式、alpha 预乘和访客 UI 资源问题仍需真机检查闭环。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging：`package=dev.idroid.plus333 versionCode=38 versionName=1.44`，原生代码 `arm64-v8a`。
- APK SHA-256：`15028f73add3b39606c820f0b54c604ea231e026b0c978b4a5a4241d61407f22`
- APK 大小：69,956,943 字节
- 源码包 SHA-256：`a43517cb8da6da649f1db6345ac4499b9eca5f6a22fdeaf8c17f670311f5edc8`
- 源码包大小：5,261,741 字节

## 1.43 code 37 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.43`
- versionCode：`37`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.43-code37.apk`
- 源码归档：`iDroid-Plus-source-1.43-code37.zip`

### 界面圆角补全

- `Ui` 的普通次要按钮、主按钮和平铺按钮改为显式 16 dp 圆角 `GradientDrawable`，补齐 44 dp 最小高度和内边距。
- `BootHelp` 启动帮助按钮改用圆角卡片背景；对话框按钮与检查行的波纹使用独立不透明圆角遮罩，避免按压波纹超出卡片圆角。
- 设置页卡片按钮通过 `Ui.flat` 统一圆角背景；快捷磁贴背景同时作为波纹遮罩。既有卡片、检查行和代码块的圆角保持不变。

### Home-ready 信号与超时兜底

- `HomeReady` 的 `running` 标记独立于 `FileObserver`：观察器创建或启动失败时记录日志，每秒轮询继续运行；目录递归创建失败记录日志；就绪文件必须存在且长度大于 0。
- `BootStats.fallbackHome(now)` 明确记录这是宿主面板超时兜底，并设置 `homeFallback=true`；真实 `home(now)` 信号不会覆盖兜底时间戳。
- `PanelView.keepMoving()` 仅在已连接且超过就绪最晚时间时写入兜底标记。该兜底不代表访客已经写入真实 `home-ready` 文件。

### 面板与相机链路启动清理

- `PanelLink.start()` 捕获传感器或线程创建、启动阶段的 `Throwable`，失败时调用 `stop()` 清理已有资源。
- `CameraLink` 线程启动失败时关闭 listener 和已绑定套接字，再抛出 `IOException`。原有协议、消息格式和访客行为未改动。

### EGL/GLES 诊断信息

- `GlesProbe` 原生探针在 vendor、renderer、版本之外增加 EGL 配置数量和扩展字符串。
- 探针仍只初始化并终止默认 EGL 显示；不创建 GL surface、context 或 framebuffer，不把 Metal 命令翻译为 OpenGL，也不替代现有 Vulkan host。Android 面板链路使用 `AHardwareBuffer` 与 `ASurfaceControl`，EGL 仅用于只读诊断。

### 未闭环的图形与控制中心问题

- 花斑条纹、摩尔纹和访客液态玻璃模糊未在本地真机复现。本次新截图属于访客 iOS 设置画面；Android 10 API 29 不支持 `FLAG_BLUR_BEHIND` 和 `RenderEffect`，不能把访客玻璃模糊未渲染归因或修复成 Android 窗口模糊。
- 控制中心命令路径为 `GuestQuickActions` → `Installer.quickAction` → `quick-actions.fifo`；FIFO 不存在、不可写或访客守护进程未运行时提示不可用。当前缺少真机 FIFO、读者进程和 installd 日志，不能在 Android 代码层继续下结论。
- 本轮未重建 Rust `reims-vgpu` 与 `metal2vulkan` 运行时；Vulkan、纹理采样、帧缓冲格式、alpha 预乘和访客 UI 资源问题仍需真机帧画面与纹理检查闭环。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- 本地 Java 测试：`BootStatsTest`、`GpuDriverTest`、`BootWaitTest`、`UpdateSiteTest`、`UpdateFeedTest`、`GlesProbeTest` 通过；多语言键完整性检查通过；fwprep Go 测试通过 `with-apfs.sh` 包装脚本运行。
- badging：`package=dev.idroid.plus333 versionCode=37 versionName=1.43`，原生代码 `arm64-v8a`。
- APK SHA-256：`284eb9fa7e29ffcca8a3be5ab48d6fb468238630fa41a9161f7c2691c855744a`
- APK 大小：69,948,751 字节
- 源码包 SHA-256：`d8192cee32c926d40526145be3a81a87d1baf99fba6435cbcac652dee1636ae4`
- 源码包大小：5,254,867 字节

## 1.42 code 36 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.42`
- versionCode：`36`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.42-code36.apk`
- 源码归档：`iDroid-Plus-source-1.42-code36.zip`

### 上游合并与编译兼容

- 合并上游 `main`，工作区无未合并路径；蓝牙 Java 文件与 Android 测试文件的包名统一为 `dev.idroid.plus333`。
- 移除当前编译 SDK 不可用的蓝牙隐藏 API 调用：配对改用公开无参 `createBond()`，绑定判断改用 `getBondState() == BOND_BONDED`，设备类型改用 `device.getType()`；不可得的加密密钥大小以注释说明，已绑定的 Android A2DP 路由返回 16。
- CI Java 测试工作流的源码路径从旧 `dev/idroid/panel` 更新为 `dev/idroid/plus333`。

### 界面、图标与关于页文字

- 主卡片、状态检查行、引导页设备行和弹窗卡片统一使用 24 dp 圆角。
- 暗色与亮色玻璃底色改为中性灰基线，减少蓝紫观感；该改动只调整 Android 应用自身界面基线，不证明访客侧帧缓冲、纹理格式、着色器或合成链路已经修复。
- 警告、通过、错误状态图标重绘为描边圆环与圆角线条图标，代码仍按状态颜色着色。
- 英文与简体中文关于页改为中性访客系统表述；其余语言资源使用同一套中性英文表述作为回退。文字说明本应用不内置固件，也不与任何平台厂商存在关联。

### 更新检测加固

- 站点异常捕获扩大到 `Throwable`；普通请求跟随重定向并禁用缓存。
- latest 重定向缺少 `Location` 时返回明确错误；GitHub API 返回空 APK 资产地址时保留 Release 页面，不写入空地址。
- 现有共享检查池、下载池、ETag 缓存和站点失败后回退 GitHub API 的链路保持不变。

### 线程、相机、音频防御

- 启动监视线程与相机 peer 线程使用共享有界 daemon 线程池。
- 相机两个 `HandlerThread` 启动失败时捕获异常并抛出 `IOException`；音频 worker 启动失败时复位运行状态并记录日志。原有音频套接字重连退避逻辑未改动。
- 面板 holder 请求 `RGBA_8888` 格式。

### 图形能力边界与未闭环问题

- EGL/GLES 探针只初始化并终止默认 EGL 显示，记录 vendor、renderer 和版本；它不创建 GL surface、context 或 framebuffer，不把 Metal 命令翻译为 OpenGL，也不替代现有 Vulkan host。
- 已采集的华为平板日志显示：Mali-G52 系统 Vulkan 低于运行时门槛；SwiftShader `vkCreateInstance` 报告缺少扩展；Vulkan 适配器仍列出多项 1.2、1.3 特性和描述符限制缺口。
- 液态玻璃黑紫、泛紫或加载失败现象未在本环境复现。中性配色与 holder 格式改动不能作为访客渲染问题已修复的证据；闭环仍需要真机 logcat、帧画面和面板纹理检查。
- 本轮未重建 Rust `reims-vgpu` 与 `metal2vulkan` 运行时。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- 多语言键完整性测试通过；本地运行的相关 Java 测试包括 `GlesProbeTest`、`GpuDriverTest`、`BootWaitTest`、`UpdateSiteTest`、`UpdateFeedTest`；fwprep Go 测试通过 `with-apfs.sh` 包装脚本运行。
- badging：`package=dev.idroid.plus333 versionCode=36 versionName=1.42`，原生代码 `arm64-v8a`。
- APK SHA-256：`2f9d8eee9f2d522448af1d86c77197a08c1600c425293ffdeaef95bda7d18ba3`
- APK 大小：69,948,751 字节
- 源码包 SHA-256：`889cd0416021df87425bdb934217a04ac2fd350d48d110d3ebc32d126980f74c`
- 源码包大小：5,252,263 字节

## 1.41 code 35 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.41`
- versionCode：`35`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.41-code35.apk`
- 源码归档：`iDroid-Plus-source-1.41-code35.zip`

### 检查更新稳定性

- `UpdateCheck` 的检查与下载线程改为共享 daemon 线程池，避免每次检查都新建线程；线程池或线程创建失败时，错误回到主线程通过现有 `Result` 或 Toast 返回，不再让 `pthread_create` 内存错误直接终止应用。
- 站点读取失败后继续回退 GitHub API；现有 ETag、缓存条目、版本比较和 APK 资产探测链路保持不变。

### GPU 诊断与 EGL 探针

- `GlesProbe` 检查系统 EGL/GLES 库是否存在，并通过 `libidroidpanel.so` 初始化 EGL 默认显示；成功时在 GPU 诊断详情记录 EGL 版本、vendor、renderer。
- 该探针只做只读诊断，不创建 GL surface 或 framebuffer，不把 Metal 命令翻译为 OpenGL，也不替代现有 Vulkan host。
- `Gpu.probeDetail` 在 Vulkan 候选日志后追加 `gles:` 诊断行，便于真机日志区分 Vulkan 设备枚举失败与系统 EGL 可用性。

### 杂项防御性修复

- `DisplayLink.displayRefreshRate` 捕获范围从 `UnsatisfiedLinkError` 扩大到 `Throwable`；重新构建的 `libidroidpanel.so` 导出 `Java_dev_idroid_plus333_DisplayLink_setDisplayRefreshRate` 和 `Java_dev_idroid_plus333_GlesProbe_nativeProbe`。
- 面板原生库链接 `libEGL.so` 与 `libGLESv2.so`，供 EGL 探针使用。

### 未在本版闭环的图形限制

- 本版没有重建 Rust `reims-vgpu` 或 `metal2vulkan` 运行时；Vulkan 1.2 必需特性、descriptor indexing、buffer device address、64 位整数和 swapchain 扩展缺口仍由现有运行时规则判断。
- 现有日志不足以定位液态玻璃图层黑紫问题的帧缓冲、着色器或纹理格式原因；本版不能声称该图层异常已在真机消除。
- 当前环境没有连接华为平板真机，桌面就绪信号、SwiftShader 设备枚举、硬件驱动回退、EGL 初始化结果和帧渲染结果都需要设备侧 logcat 复核。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- Java 单元测试：`GlesProbeTest`、`GpuDriverTest`、`BootWaitTest`、`UpdateSiteTest`、`UpdateFeedTest` 全部通过。
- badging：`package=dev.idroid.plus333 versionCode=35 versionName=1.41`，原生代码 `arm64-v8a`。
- DEX 包含 `GlesProbe`、`UpdateCheck`、`DisplayLink`；面板原生库包含刷新速率与 EGL 探针符号，并链接 `libEGL.so`、`libGLESv2.so`。
- APK SHA-256：`eb7a96d6147b0107a223facd438cbf7bd5841d1d067df815fcddfef812be971e`
- APK 大小：69,764,431 字节
- 源码包 SHA-256：`0dfd53ca4b026b0b7fce47c354da150359228fcc3302f292e7baf6f62df2d968`
- 源码包大小：5,093,686 字节

## 1.40 code 34 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.40`
- versionCode：`34`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.40-code34.apk`
- 源码归档：`iDroid-Plus-source-1.40-code34.zip`

### GPU 驱动兜底链路

- `Gpu.drivers()` 在打包 SwiftShader 软件 Vulkan 之后继续加入系统驱动、Turnip 和 PanVK；SwiftShader 无法取得设备时，链路不再停在单一软件驱动上。
- `Gpu.cpuAllowed()` 在包内存在 SwiftShader 时允许 CPU 窗口合成作为最后兜底；显式 CPU 选择和开发用 `no-gpu` 文件保持原有行为。
- `vulkan_shim.c` 记录 `vkCreateInstance` 的返回结果、物理设备枚举数量，以及 SwiftShader `dlopen` 失败时的 `dlerror`，便于在真机日志中区分实例创建、设备枚举和候选过滤阶段。

### 未在本版闭环的图形限制

- 本版没有重建 Rust `reims-vgpu` 或 `metal2vulkan` 运行时；设备选择、Vulkan 1.2 必需特性、buffer device address、descriptor indexing、64 位整数和 swapchain 扩展缺口仍按现有运行时规则判断。
- 现有日志不足以定位液态玻璃图层黑紫问题的帧缓冲、着色器或纹理格式原因；本版不能声称该图层异常已在真机消除。
- 当前环境没有连接华为平板真机，桌面就绪信号、SwiftShader 设备枚举、硬件驱动回退和帧渲染结果都需要设备侧 logcat 复核。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- Java 单元测试：`GpuDriverTest`、`BootWaitTest`、`UpdateSiteTest`、`UpdateFeedTest` 全部通过。
- APK SHA-256：`b4958678bebf3e382b6087ece1423872063aa13206742765c7397a81fc52442d`
- 源码包 SHA-256：`5593d15031ad3d788402df28093f6d6390b09ccff0a61ea9cbc980884e3c38a0`

## 1.40 code 33 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.40`
- versionCode：`33`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.40-code33.apk`
- 源码归档：`iDroid-Plus-source-1.40-code33.zip`

### 桌面就绪信号兜底

- `HomeReady.java` 在原有 `FileObserver` 之外增加后台 daemon 轮询线程，每秒检查 guest 根目录下的 `home-ready` 文件。Android 10 上文件观察者遗漏 rename 或写入事件时，轮询可以继续触发 `panel.onReady(ready, stamp)`、日志分享回调和 `onHomeReady`。
- `stop()` 同时停止文件观察者并中断轮询线程；文件不存在时不会伪造桌面就绪状态。
- 本版只修改 Android 侧等待链路。guest installer 守护进程写出 `home-ready` 的路径未在本地重编；当前环境没有真机 logcat，不能声称桌面就绪信号已在设备上闭环收到。

### 软件 Vulkan 优先链路

- `Gpu.RenderMode.current()` 在没有保存偏好、或保存值非法时，优先选择打包的 SwiftShader 软件 Vulkan；缺少软件库时才回退硬件模式。
- `Gpu.drivers()` 在非显式 CPU 模式且 `libvk_swiftshader.so` 存在时，先返回软件 Vulkan 驱动；硬件系统驱动、Turnip 和 PanVK 只作为软件库缺失或后续兜底。显式 CPU 选择保留原有窗口合成路径。
- 该改动把不依赖厂商 Vulkan 实现的软件链路放在前面，覆盖不同厂商和型号的硬件驱动兼容问题。SwiftShader 物理设备枚举、运行时特性门槛、帧渲染以及黑紫玻璃图层仍需设备侧复核；本版不能声称这些图形症状已在真机消除。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging 校验为 `package=dev.idroid.plus333 versionCode=33 versionName=1.40`；DEX 包含 `HomeReady`、`pollHomeReady`、`home-ready poller` 和 `Gpu.RenderMode`；APK 内保留 `libvk_swiftshader.so`、`libidroid_vulkan.so` 和 `libreims_vgpu.so`。
- APK SHA-256：`86447b3ef697621ae817118cd264af0d31fb679ec986cb898c980a2c2287cc77`
- 源码包 SHA-256：`dc6f1513ad28f18e59e3103b12b3ae1bd30bcb60c53c03db1eeb171530cce147`

## 1.40 code 32 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.40`
- versionCode：`32`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.40-code32.apk`
- 源码归档：`iDroid-Plus-source-1.40-code32.zip`

### 更新检查绑定 fork 仓库

- `UpdateSite` 的站点路径原先仍指向上游 `tiann/iDroid`，只有站点读取失败后的 API 兜底才走 fork；本版让站点路径直接复用 `UpdateCheck.REPO`，两条链路都指向 `lqy20111226pm-arch/iDroid-Plus`。
- Release APK 资产名按 fork 发布口径生成：去掉标签前导 `v`，使用 `idroid-<版本>.apk`；旧逻辑按上游命名拼 `iDroid-<tag>.apk`，站点路径 HEAD 找不到资产后只能退回 Release 页面。
- `UpdateSiteTest` 与 `UpdateFeedTest` 的仓库地址、feed 链接和资产名断言同步到 fork；JVM 测试通过。

### 启动刷新率调用防御

- `DisplayLink.displayRefreshRate()` 在原生 `setDisplayRefreshRate` 方法缺失时捕获 `UnsatisfiedLinkError`，记录 warning 后返回；刷新率同步是可选辅助信息，不应阻断 `MainActivity` 启动。
- 附件崩溃记录来自旧构建 1.37；code31 APK 的 `libidroidpanel.so` 已导出对应 plus333 JNI 符号。本版改动是防御性保护，当前环境没有新的真机 logcat，不能声称已在平板上复现并修复启动闪退。

### SwiftShader 路径修复

- `vulkan_shim.c` 直接加载 `libvk_swiftshader.so` 时，目录与库名之间显式拼接 `/`，避免目录末尾缺少分隔符时形成错误路径。
- Auto 驱动顺序保持系统驱动、Turnip、PanVK、SwiftShader 软件 Vulkan、CPU 窗口合成兜底；本版只完成静态编译、符号、路径字符串、DEX 包名、资源打包和签名校验，未在真机验证 SwiftShader 物理设备枚举或帧渲染。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29，Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging 校验目标为 `package=dev.idroid.plus333 versionCode=32 versionName=1.40`；DEX 仅含 `dev.idroid.plus333` 类；`libidroidpanel.so` 导出 `Java_dev_idroid_plus333_DisplayLink_setDisplayRefreshRate`；`libidroid_vulkan.so` 保留 SwiftShader 直接加载路径。
- APK SHA-256：`e114ef687ede6b6380195ece777020cc0661d429e5a4206ba6945ff7bff3fddc`
- 源码包 SHA-256：`68e2f9465c42a0de4542a1a19eb6c3befe1c4da1dc8fd1b15712b3357b80194e`

## 1.39 code 31 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.39`
- versionCode：`31`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.39-code31.apk`
- 源码归档：`iDroid-Plus-source-1.39-code31.zip`

### 上游合并

- 已合并上游 `tiann/iDroid` `main` 至提交 `844b1fdd`；此前监控到的 `10075dd`、`7abe9848`、`3ea4b016` 已在 code30 基线中，本版不重复摘取。
- 上游新增的 scissor 玻璃全屏裁剪优化随源码合并进入工作树；分叉包名、`UpdateCheck.REPO`、崩溃归档、日志分享和三档图形模式保持原样。

### SwiftShader 软件 Vulkan 修复

- 12-18 华为 BAH3-W09 日志显示，`libvk_swiftshader.so` 已被指定为驱动，但 adrenotools 自定义驱动链路返回系统 Vulkan loader，枚举不到 SwiftShader 物理设备；随后 Mali-G52 硬件驱动又因缺少 Vulkan 1.2/1.3 特性被运行时拒绝，最终进入 CPU 兜底。
- `vulkan_shim.c` 对 `libvk_swiftshader.so` 改为按应用原生库目录绝对路径直接 `dlopen`，不再经过 adrenotools 的自定义驱动 hook；其他 Turnip、PanVK 和系统驱动链路保持不变。
- Auto 驱动顺序补齐 SwiftShader 兜底：系统驱动、Turnip、PanVK 之后才尝试 `libvk_swiftshader.so`，最后保留原有 CPU 窗口合成兜底。
- 本版只完成静态编译、原生符号、DEX 包名、资源打包和签名校验；当前环境无法连接真机，未验证 SwiftShader 在平板上的实际帧渲染。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29，Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging 校验目标为 `package=dev.idroid.plus333 versionCode=31 versionName=1.39`；DEX 仅含 `dev.idroid.plus333` 类；`libidroid_vulkan.so` 导出 `vkGetInstanceProcAddr`，并包含 SwiftShader 直接加载路径；Gpu 驱动选择单元测试通过。
- APK SHA-256：`5dc0c92af4999b0936cd6bf378ac2b739d93a72c47513d7ddc86e6de662fb16f`
- 源码包 SHA-256：`1da4ae83ecbe315ebf0b417b3ff1bdedc0cca53f9a49ccc4373d79a9a2324bd3`

## 1.38 code 30 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.38`
- versionCode：`30`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.38-code30.apk`
- 源码归档：`iDroid-Plus-source-1.38-code30.zip`

### 上游合并

- 将上游 `tiann/iDroid` `main`（合并基线 `e8f8d3c0`，远端 tip `3f05391b`，共 180 个提交）合并进本分叉；上游新增的 Java 类统一保留在 `app/src/dev/idroid/plus333/`，包名保持 `dev.idroid.plus333`，未保留 `dev.idroid.panel` 目录。
- 合并冲突按既定分叉口径解决：文档与站点正文采纳上游，仓库链接、Issues 反馈地址、包名与分叉特色段落保留本分叉；`UpdateCheck.REPO` 仍指向 `lqy20111226pm-arch/iDroid-Plus`；CrashLog 崩溃归档、LogShare 日志分享、UpdateApkProvider、Android 10 `libhost-compat.so` 兼容层、三档图形模式、蜂窝网络兜底与 BootWait 重试/等待辅助方法均未被合并覆盖。
- 上游 `kernel/threads.cpp` 的工作队列改造随合并带入；上游新增 `app/jni/video.c` 与 `ShaderPrecompile`、Gamepad、鼠标/键盘、Mac 桌面输入等配套类。

### 崩溃根因与修复

- 12-17 归档日志中的 `UnsatisfiedLinkError: DisplayLink.setDisplayRefreshRate` 属于旧构建崩溃，code29 发布 APK 的 `libidroidpanel.so` 已导出对应 plus333 JNI 符号，本版保留该导出。
- 12-18 `ikernel.log` 在内存压力（jetsam 回收扩展进程，可用内存约 1 GB 量级）下反复出现 `workqueue: thread failed`。旧路径在 `pthread_create` 失败后不释放 `Worker`、线程 kobject 端口与访客栈，也不回退 `g_nworkers` 等计数，请求失败后资源持续泄漏；上游新版 `start_worker` 已带完整失败回滚（`delete s`、`g_constrained`/`g_active_constrained` 计数回退、`kobject_destroy`、`port_deallocate`、`vm::deallocate`、`--g_nworkers`、`delete w`），本版通过合并保留该回滚路径。
- 本版未新增内核以外的行为变更；内存紧张时线程创建失败不再泄漏 Worker、端口与栈，避免重复失败累积成应用侧闪退。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools，NDK r29（`aarch64-linux-android29-clang`），Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging 校验目标为 `package=dev.idroid.plus333 versionCode=30 versionName=1.38`；dex 仅含 `dev.idroid.plus333` 类；原生库导出符号、资源与打包结构经静态校验；签名校验通过。
- **设备实测说明**：本环境无法在华为平板上实测启动；本轮仅完成内核编译、静态编译、原生符号、资源与打包校验，未做真机启动验证。
- APK SHA-256：`95845a283f31052113624ee48a98ced4e84959155074c089cd980faa75dc202a`
- 源码包 SHA-256：`52195ae8554be49485b915f3ac839f68b3b036aa79626f91a0d6f1f9d1716da5`

## 1.37 code 29 — 2026-12-18

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.37`
- versionCode：`29`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.37-code29.apk`
- 源码归档：`iDroid-Plus-source-1.37-code29.zip`

### 上游补丁采纳

- 评估上游提交 `7abe9848f98abf4dafb2c384a4ff6afee654cdb5`，`proc: retain sample validity for memory-budget fallback (#3050)`。该提交把内存压力样本的百分比与采样有效性打包为 `MemoryPressure`，在 `/proc/meminfo` 样本不完整时保留上一份有效样本，并让 RSS 预算入口在不完整样本下也走宿主可用内存兜底。
- `kernel/proc.cpp` 存在一处语义冲突：本分叉把上游预算判断函数保留为 `should_shed_tier0` 布尔谓词，并单独用 `severe` 决定本轮批量回收数量；本轮未直接替换为上游的 `shed_budget` 返回计数形式，而是保留本分叉的谓词与 `severe` 分流，同时采纳上游的 `MemoryPressure` 状态、无效样本保留逻辑和 `kernel/mig.cpp` 的不完整压力兜底。
- 其余上游提交未纳入；本轮未改动 Java 面板、JNI 导出、GPU 主机、网络链接、固件准备流程，`UpdateCheck.REPO`、CrashLog 崩溃归档与 LogShare 日志分享通道保持原样。
- 本版已推送 GitHub：main 分支提交与 Release 标签 `v1.37-code29` 已上传，APK 与源码包作为发布资产发布。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29（`aarch64-linux-android29-clang`），Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- `ikernel` 已按补丁后的 `kernel/` 源码重编；badging 校验目标为 `package=dev.idroid.plus333 versionCode=29 versionName=1.37`；dex 仅含 `dev.idroid.plus333` 类；签名校验通过。
- **设备实测说明**：本环境无法在华为平板上实测启动；本轮仅完成内核编译、静态编译、原生符号、资源与打包校验，未做真机启动验证。
- APK SHA-256：`8a8f484276139d46af8d4ca3a8b9c17195f4734c194993f1e1c5c0098b7fbe2b`
- 源码包 SHA-256：`da495ee536613fb100d648fa0e84189a87c27930feaf9522ba6e39231c10c3ed`

## 1.36 code 28 — 2026-12-17

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.36`
- versionCode：`28`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.36-code28.apk`
- 源码归档：`iDroid-Plus-source-1.36-code28.zip`

### 本轮范围

- 本版是 1.35 code27 之上的维护打包迭代，继续携带上一版 `DisplayLink` JNI 包名修复；`app/jni/display.c` 的 plus333 导出符号保持不变。
- 本轮未合并新的上游提交，未改动 JNI 导出、GPU 主机、网络链接、线程模型、固件准备流程，也未改动 `UpdateCheck.REPO`、CrashLog 崩溃归档与 LogShare 日志分享通道。
- APK 版本元数据刷新为 `1.36` / `28`；README、兼容性说明、站点首页与 `llms.txt` 的版本描述同步更新。
- 上一版 1.35 code27 的历史条目、已知问题记录和旧版本兼容说明继续保留。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29（`aarch64-linux-android29-clang`），Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging 校验：`package=dev.idroid.plus333 versionCode=28 versionName=1.36`；dex 仅含 `dev.idroid.plus333` 类；签名校验通过。
- **设备实测说明**：本环境无法在华为平板上实测启动；本轮仅完成静态编译、原生符号、资源与打包校验，未做真机启动验证。
- APK SHA-256：`05d919fce4efe5181010dbea0e930454c74a1c59886579d3934360de5e9e7876`
- 源码包 SHA-256：`cff9ebf048fa5dbcf43cf68296b60cc10d783af5c984ded7b9a8b6dc7851453f`

## 1.35 code 27 — 2026-12-17

> **【紧急更新】本版紧急修复 1.34 code 26 在部分 Android 10 平板上启动即闪退的问题；仍在使用 1.34 的设备请优先升级到本版。**

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.35`
- versionCode：`27`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.35-code27.apk`
- 源码归档：`iDroid-Plus-source-1.35-code27.zip`

### 上一版本 1.34 code 26 的 bug

- **现象**：HUAWEI BAH3-W09（Kirin 810，Android 10 API 29，内核 4.14.116）安装 1.34 code26 后启动即闪退；崩溃栈为 `MainActivity.onStart → syncDisplayRefreshRate → DisplayLink.displayRefreshRate`。
- **异常**：`java.lang.UnsatisfiedLinkError: No implementation found for void dev.idroid.plus333.DisplayLink.setDisplayRefreshRate(int, float, float, boolean)`；虚拟机依次尝试解析 `Java_dev_idroid_plus333_DisplayLink_setDisplayRefreshRate` 与 `Java_dev_idroid_plus333_DisplayLink_setDisplayRefreshRate__IFFZ` 两个符号，均未在原生库中命中。
- **根因**：包名由 `dev.idroid.panel` 改为 `dev.idroid.plus333` 时，`app/jni/display.c` 中 `setDisplayRefreshRate` 的 JNI 导出函数名仍为 `Java_dev_idroid_panel_DisplayLink_setDisplayRefreshRate`；预编译 `libidroidpanel.so` 的 `nm` 符号也只有 panel 版本。Java 侧按 plus333 包名查找原生方法失败，应用在启动阶段同步显示刷新率时抛出链接错误。
- **日志区分**：日志中历史 `OutOfMemoryError` 线程崩溃属于旧会话记录，不是本次启动阻断点；本次唯一启动阻断是上述 JNI 符号缺失。

### 本轮修复

- 将 `display.c` 该导出符号改为 `Java_dev_idroid_plus333_DisplayLink_setDisplayRefreshRate`；全量审计 `app/jni` 与所有 Java native 类，确认源码、注释与文档中不再残留 `dev_idroid_panel` / `dev.idroid.panel`。
- 使用 NDK r29 的 `aarch64-linux-android29-clang` 重编 `libidroidpanel.so`；`nm -D` 验证导出 `Java_dev_idroid_plus333_DisplayLink_setDisplayRefreshRate`，且无 panel 包名符号；其余预编译原生库未重编。
- About 页应用名与介绍文案更新为 iDroid Plus 333，中英文 strings 同步；源代码行保持指向 fork 仓库 `lqy20111226pm-arch/iDroid-Plus`，未改回上游 tiann；必要的开源许可声明与商标说明保留。
- 启动图标改为扁平双色风格：保留安卓机器人头部、身体、手臂、胸前白色苹果与黑色圆角底；同步更新 `ic_launcher_foreground.xml`、`ic_launcher_monochrome.xml`、`assets/idroid-logo.svg`、`assets/idroid-boot.svg`；adaptive-icon 结构与黑色背景 `#000000` 保持不变。
- 保留 `UpdateCheck.REPO`、CrashLog 崩溃安装、LogShare 日志收集与分享通道。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29（`aarch64-linux-android29-clang`），Go 1.23.0；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging 校验：`package=dev.idroid.plus333 versionCode=27 versionName=1.35`；dex 仅含 `dev.idroid.plus333` 类；签名校验通过。
- **设备实测说明**：本环境无法在华为平板上实测启动；本轮仅完成静态编译、原生符号、资源与打包校验，未做真机启动验证。
- APK SHA-256：`f64dea88d52254aa388e58745a92a51ad5077c8e78c4b80ace9902fa2e8bcbe7`
- 源码包 SHA-256：`31f1d36226d131adf72684f361b3bd167d995925974629d6058325c3ede39740`

## 1.34 code 26 — 2026-12-17

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.34`
- versionCode：`26`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.34-code26.apk`
- 源码归档：`iDroid-Plus-source-1.34-code26.zip`

### 合并范围

- 合并上游 `upstream/main`，tip `e8f8d3c0f891f1e9f5610ba3733294df0a3aa63c`，merge-base `c81713642c46ec04802ed4d4d92f29d700ec1a87`，共纳入上游 187 个提交；本地检查点 `b417204` 与上游 tip 形成双父合并提交 `3e55457`。
- 合并入库 441 个文件，无冲突标记、无未跟踪残留；源码目录由上游 `dev/idroid/panel` 整体适配为本分叉包名 `dev/idroid/plus333`，Manifest `package` 与 JNI 导出符号同步改名，复核 `app/src/`、`docs/` 无 `dev.idroid.panel` 残留。
- 上游新增的 Java 类（HostPrivilege、PrivilegeBinderProvider、PrivilegeRootServer、SafeModeNotice、SileoBootstrap、SileoDownload、ThemePrefs、UpdateFeed、UpdateSite、VideoEncoderLink、VolumeKeys 等）随合并进入；本分叉独有类 `CrashLog.java`、`UpdateApkProvider.java`、`UpdateCheck` 内 APK 内下载与安装逻辑、`host-compat.c` Android 10 shim 全部保留。
- 上游线程模型、锁结构与防御性加固逐字保留；本轮未重写上游线程模型，未改动预编译 Rust vgpu 库，未重编 gpu-host C++ 二进制。

### 崩溃根因与修复

- 崩溃样本来自 HUAWEI BAH3-W09（Kirin 810，Android 10 API 29，内核 4.14.116，约 6.1 GB 内存）。Java 层先出现 `OutOfMemoryError: pthread_create (1040KB stack) failed: Out of memory`，栈分布在 `MainActivity.watchBoot`（启动线程）、`UpdateCheck.check`（update-check 线程，由设置页检查更新触发）、`CameraLink.<init>`（camera-link 线程）；随后 RenderThread 原生线程 `pthread_create failed: clone failed: Out of memory`，`libc++abi: terminating with uncaught exception of type std::__1::system_error: thread constructor failed: Out of memory`，触发 SIGABRT。
- 线程生命周期复核结论：`MainActivity.bootWatch` 带存活与 generation 守卫复用；`UpdateCheck.check` 启动侧有 `launched` 标志去重、设置页 `checking` 布尔守卫；`CameraLink` 在 `openCameraLink` 有非空守卫，`onStop` 调 `pause`、`onDestroy` 调 `close` 并退出 socket 线程；BatteryLink、WifiLink、MicLink、MotionLink、HapticLink、AudioLink、PanelLink、VolumeLink、TorchLink、FirmwareDownload 等链接模式与上游一致，FirmwareDownload workers 全部 join；全仓仅 `Installer.java` 使用 `Executors.newSingleThreadExecutor()`，无共享线程池。Java 侧未发现可被消除的重复启动，线程 OOM 属于设备内存与线程上限环境压力，故不改动上游线程模型。
- 合并冲突解决时丢失的上游方法已补回：`SettingsActivity` 的 `themePicker`、`animateThemeThumb`、`animateThemeText`、`privilegeModeLabel`、`privilegeStatusText`、`choosePrivilegeMode`、`apps`、`hardware` 共 8 个方法从上游同名文件恢复；同时移除被错误并入 `controls()` 的重复 guest、相机、麦克风、音频块（这些归属 `hardware()`），本分叉的图形模式与软件兼容开关行归位到 `display()`。
- `MacDesktop` 恢复 `FULL_RANGE_COLOR_OPTIONS` 常量，移除误留的未用 `VIDEO_BIT_RATE`；`SettingsActivity` 的 `LAN` 权限常量改用字符串字面量 `android.permission.ACCESS_LOCAL_NETWORK`，规避本地 android-36 jar 未导出该字段导致的编译错误；Manifest 权限声明保持不变。
- gpu-host C++ `std::thread` 未捕获异常先评估 Java 层规避；本轮未重编 NDK C++ host。若设备复现原生线程 OOM，优先释放链接线程与后台服务，再评估 host 二进制单独链接预编译 `.so` 重编。

### GPU 兜底

- 复核 `drivers()`：软件模式 `RenderMode.SOFTWARE` 且存在软件驱动时仅选 SOFTWARE；兼容开关开启时按 SYSTEM、TURNIP、PANVK、SOFTWARE 顺序；默认链为 SYSTEM、TURNIP、PANVK。SOFTWARE 仅在显式选择软件模式或兼容开关开启时进入自动链。
- SOFTWARE 驱动经 `--env IDROID_VULKAN_DRIVER_NAME=libvk_swiftshader.so` 与 `--driver libs` 指定，host 导出 `IDROID_VULKAN_DRIVER_DIR`、`HOOK_DIR` 并 LD_PRELOAD shim，`vulkan_shim.c` 经 adrenotools 或 dlopen 加载；打包的 SwiftShader `libvk_swiftshader.so` 位于 `lib/arm64-v8a/`。
- `cpuAllowed(c, home)` = `cpuChosen(c) || no-gpu` 标记文件存在；`Probe.cpuRendering()` 对 SERVICES、NO_HOST、REFUSED 返回 true；`safeBoot` 闸门在 `!cpuAllowed && probe.cpuRendering()` 时抛出 `gpu_required`。即硬件 GPU 与软件 GPU 均被拒时，CPU 兜底需显式选择 CPU 渲染或放置 `no-gpu` 标记，避免静默拒绝启动。
- 预编译原生库齐备：`libgpuhost.so`、`libreims_vgpu.so`、`libreims_vgpu_compile.so`、`libidroid_vulkan.so`、`libvk_swiftshader.so`、`libhost-compat.so` 等 14 个 arm64-v8a 库全部进入 APK。

### 重复实现清理

- 仅合并真正重复的辅助逻辑；上游线程模型与本分叉防御性判空加固（Kernel、CameraLink、NetworkLink、WifiLink、Gpu、AppCrashes、DisplayLink、ExitReport、GuestClipboard、GuestQuickActions、LocationLink、MotionLink、PanelOutbox 等）全部保留，未为精简删掉已验证行为。
- 扫描到的同名方法命中均为匿名内部类回调、枚举覆写或接口实现，属正常结构，未强行合并；未发现跨文件可安全去重的重复辅助方法。

### 日志反馈通道

- 复用现有 `LogShare.collect` / `LogShare.share`：`collect` 在原有 iOS crash 归档基础上新增 `appCrashReports`，把应用 `filesDir/crashes/` 下 `crash-<pid>-<stamp>.txt` 以 `app-crash/` 前缀纳入 ZIP 归档，沿用既有报告数量上限与尾部截断；分享走 `ACTION_SEND application/zip`。
- 设置页保留既有 `shareLogs()`、`previewLogs()`、`feedback()`、`showCrashes()` 入口；`feedback()` 弹二选一：带设备详情打开带 `bug.yml` 模板的 Issues 新建页，或不带详情进入 GitHub Issues 选择页；退出报告流程复用 `LogShare.shareSummary` 摘要分享，未额外新增按钮。
- 反馈目标指向本分叉仓库 `lqy20111226pm-arch/iDroid-Plus`：`UpdateCheck.REPO` 与 `SettingsActivity.SOURCE` 均指向该仓库，Issues 地址为 `https://github.com/lqy20111226pm-arch/iDroid-Plus/issues/new`。

### 反馈方式（遇到 bug 时请按此操作）

- 遇到崩溃、黑屏、启动失败或显示异常时，请在应用设置页使用自带日志通道导出日志 ZIP，把 ZIP 上传到本分叉仓库 Issues：`https://github.com/lqy20111226pm-arch/iDroid-Plus/issues/new`。反馈中附带设备型号、Android 版本、内核版本与图形模式选择；下次更新将优先查看带日志附件的反馈，无日志的描述难以定位原生层与线程层问题。

### 构建与校验

- 工具链：JDK 17，Android SDK build-tools 35.0.0，NDK r29（`aarch64-linux-android29-clang`），Go 1.23.0 构建 `libfwprep.so`；APK 经 zipalign 4 字节对齐与 debug keystore 签名。
- badging 校验：`package=dev.idroid.plus333 versionCode=26 versionName=1.34`；dex 内含全部 `dev.idroid.plus333` 类；签名校验通过。
- APK SHA-256：`57dca16ea0c5c5a2bc9e0a749e352061dda22eae77681401610ccf45a4de6526`
- 源码包 SHA-256：`10a07c3bb74444559b748b5078fef605344575c8a9afe72ec30a8d6eab6895f1`

## 1.33 code 25 — 2026-12-17

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.33`
- versionCode：`25`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.33-code25.apk`
- 源码归档：`iDroid-Plus-source-1.33-code25.zip`

### 上游提交评估与兼容采纳

- 评估上游提交 `c7c80b96aa75d6de24703db22c46bbaa00acdd07` perf: skip unchanged GPU snapshots and shorten boot helper waits (#2774)。
- 采纳面板侧等待与缓存标识部分：新增 `BootWait` 启动辅助等待器，gpu-host 就绪等待与 fwprep、locale 进程退出等待改为带退避的限时等待；GPU 缓存标记升级为 v2，APK 替换后按原生库、图形二进制与系统指纹的 SHA-256 内容标识判断是否保留缓存。
- 未改动本分叉三档图形选择、TURNIP、PANVK、SwiftShader 软件兜底顺序，未改动偏好迁移与既有防御性修复。
- 上游提交中的 gpu-host 快照跳过补丁属于预编译图形主机二进制链路，不在面板编译范围内，本轮未纳入；配套测试与 CI 清单改动未纳入。

### 稳定性加固

- 缓存标识不可读或内容校验失败时清空 rt 与 mesa 缓存；缓存目录仍存在时不写入新标记，避免把不完整缓存误记为有效。

### 校验信息

- APK SHA-256：`8603932872c151487d625558ecf29d2606a07e70535bd985bef45310bf0392ca`
- 源码包 SHA-256：`6461a453ff5af8591dd5477b649c92dbfd1a978b631589d5eec1262257f16d75`

## 1.32 code 24 — 2026-12-17

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.32`
- versionCode：`24`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.32-code24.apk`
- 源码归档：`iDroid-Plus-source-1.32-code24.zip`

### 上游提交评估与兼容采纳

- 评估上游提交 `c572ec255714b03ca17653e5143e8c950a667995` Claim package restart under boot lock：延迟发起的包重启在原 guest 启动仍持有 generation 时，先在启动锁内登记该请求再重启；启动代际不匹配、设备非 PHONE 或固件缺失时放弃重启。
- 采纳范围仅限启动锁与重启代际防护；未改动本分叉三档图形选择、SwiftShader 软件兜底、GPU 环境变量与偏好迁移逻辑。上游该提交附带的 HomeReady 线程分岔在本分叉无对应代码路径，已跳过。
- 复核上游提交 `b8ea48182cfe902732d334400d9440bcad430fc5` 的模糊渲染环境变量，本分叉 Gpu.java 与 boot-gpu.sh 已包含对应开关，无需再次合并。

### 稳定性加固

- 快捷操作重启线程记录发起时的启动代际，经 `restartPhoneIfCurrent` 校验；代际失效时不再触发重启与界面重建。

### 校验信息

- APK SHA-256：`3e00731757c8ba2a7f9a79a990aaa45b4ad9ed3acca2d151b48fb7002fba6a38`
- 源码包 SHA-256：`22ac6912c4972ea3eb6a9fcd0ed98e97c471c4fba04cb68004ad63eb7ef05f05`

## 1.31 code 23 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.31`
- versionCode：`23`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.31-code23.apk`
- 源码归档：`iDroid-Plus-source-1.31-code23.zip`

### 稳定性加固

- 网络回调：当前网络记录文件父目录为空时跳过重复启动判断，不再对空父目录做相等比较；默认网络回调注册与属性写入路径保持原有逻辑。
- GPU 链路静态复核：Driver 枚举 SYSTEM、TURNIP、PANVK、SOFTWARE 与回退尝试列表完整可调用；SYSTEM 硬件厂商驱动 → TURNIP → PANVK → SwiftShader → CPU 兜底顺序未改动。预编译 guest 内核与 gpu-host 二进制不在面板编译链路内，性能结论仅为代码级与静态校验口径。
- 蓝牙代码保持原样，等待上游主仓库后续支持。

### 校验信息

- APK SHA-256：`0e6f67eb78c5e7c760284b6db60958c5144ae317e7a0bd7b4744106f5cc54891`
- 源码包 SHA-256：`6d9705030858a1fa26cd83f0f24ce5e5463c2493982172db0bde8f8208c6846f`

## 1.30 code 22 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.30`
- versionCode：`22`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.30-code22.apk`
- 源码归档：`iDroid-Plus-source-1.30-code22.zip`

### 稳定性加固

- 退出报告：会话上下文在报告写入前被清空时直接返回，不再对空上下文读取偏好设置；退出分类与报告持久化路径保持原有逻辑。
- 其余图形、传感器、定位与剪贴板路径沿用上一版防御；蓝牙代码保持原样，等待上游主仓库后续支持。

### 校验信息

- APK SHA-256：`374c2e51658b717483d697b0a966feeb3f3708a3af6a91890e2005ccc649be76`
- 源码包 SHA-256：`9d3a4ffd596f7f1d8a174c432a6973319c5c5090b5ef87bf07ede52ec824aa10`

## 1.29 code 21 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.29`
- versionCode：`21`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.29-code21.apk`
- 源码归档：`iDroid-Plus-source-1.29-code21.zip`

### 稳定性加固

- 定位链路：`LocationManager.getAllProviders()` 返回空列表时跳过 provider 匹配，不再对空集合做包含判断；定位更新注册与末次定位发送路径保持原有逻辑。
- 其余图形、传感器、网络与剪贴板路径沿用上一版防御；蓝牙代码保持原样，等待上游主仓库后续支持。

### 校验信息

- APK SHA-256：`6b587b57bd94ba1d70a9e5e38320d133ee22b2afd2d77ae24c03a91fe3fa4500`
- 源码包 SHA-256：`99c2b4205c347b1239d11e11bc0eb5f7ca555cc5149b8dd2a2aaf47795aeb248`

## 1.28 code 20 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.28`
- versionCode：`20`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.28-code20.apk`
- 源码归档：`iDroid-Plus-source-1.28-code20.zip`

### 稳定性加固

- GPU 启动命令组装：Context 或 ApplicationInfo 为空、nativeLibraryDir 缺失时返回空参数列表，不再把空库目录拼进驱动命令；SYSTEM 硬件驱动路径保持原有顺序不变。
- 驱动回退链沿用 SYSTEM → TURNIP → PANVK → SwiftShader → CPU 兜底；蓝牙代码保持原样，等待上游主仓库后续支持。

### 校验信息

- APK SHA-256：`6a0181dea6dc272be0eab9e0d2b1e507d4eb7adb317e9cb3dc4cae6c6178ced9`
- 源码包 SHA-256：`ee8ff7b2a869cd68a450e609d4f4dc950757d04e37ed54aaf1c3a34e9b72813d`

## 1.27 code 19 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.27`
- versionCode：`19`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.27-code19.apk`
- 源码归档：`iDroid-Plus-source-1.27-code19.zip`

### 稳定性加固

- 崩溃汇总：崩溃日志文件句柄为空时返回空列表，不再进入文件通道读取；崩溃落盘记录器沿用既有失败不掩盖原始异常的防护。
- 其余图形、传感器、网络与剪贴板路径沿用上一版防御；蓝牙代码保持原样，等待上游主仓库后续支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `19`、versionName `1.27`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`；zipalign 校验通过。
- APK SHA-256：`0fc39085acc525903431fe792e8caf4506ff02bf2f337de3cabda59e0e191610`。
- 源码归档 SHA-256：`223db7dea2d48eb6d432d81259bef8e3a147f76d9d7d285668b632ae276af2d7`。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；崩溃汇总实际表现需设备侧复核。

## 1.26 code 18 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.26`
- versionCode：`18`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.26-code18.apk`
- 源码归档：`iDroid-Plus-source-1.26-code18.zip`

### 稳定性加固

- 壁纸缓存扫描：扩展目录为空时返回空集合，不再对空目录对象拼接子路径；既有纹理与透明快照判定逻辑不变。
- 面板事件、显示、剪贴板与音频防御沿用上一版；蓝牙代码保持原样，等待上游主仓库后续支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `18`、versionName `1.26`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`；zipalign 校验通过。
- APK SHA-256：`7795cb41e655da3f581c54fe08692a6b00f8c9203817ae34f3a516ee8930c9ac`。
- 源码归档 SHA-256：`ce39b8c1edda857b8a6a3c04d8c3f53ea4b712c38fb92b197f3516c7b4f5cbde`。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；壁纸缓存实际表现需设备侧复核。

## 1.25 code 17 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.25`
- versionCode：`17`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.25-code17.apk`
- 源码归档：`iDroid-Plus-source-1.25-code17.zip`

### 稳定性加固

- 剪贴板传输：剪贴板服务缺失时直接结束传输并释放忙状态，不再空指针读取主剪贴板。
- 音频链路沿用既有连接关闭与中断防护；图形、传感器、网络路径沿用上一版防御。
- 蓝牙代码保持原样，等待上游主仓库后续支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `17`、versionName `1.25`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`；zipalign 校验通过。
- APK SHA-256：`780e9fceba2ebe50d062340011364c6540325109f35f70612c03e73a569acb3b`。
- 源码归档 SHA-256：`98019a3bfe506f64a8e2ba956f2e273e969048cdebdcb95ff4773b4bf95f958a`。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；剪贴板与音频实际表现需设备侧复核。

## 1.23 code 16 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.23`
- versionCode：`16`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.23-code16.apk`
- 源码归档：`iDroid-Plus-source-1.23-code16.zip`

### 稳定性加固

- 显示链路：光标覆盖层像素缓冲为空时不下发原生绘制；显示模式参数列表为空时按默认尺寸处理，避免越界读取。
- 面板尺寸计算与刷新率跟随逻辑保持不变；其余图形、传感器、网络路径沿用上一版防御。
- 蓝牙代码保持原样，等待上游主仓库后续支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `16`、versionName `1.23`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`；zipalign 校验通过。
- APK SHA-256：`47e081717a4b118be526d1845c22add3db07e8053995132ff40b8698f3aea50f`。
- 源码归档 SHA-256：`005cea8027b00def59b997096cce5c4cc295055387e75610168c50756f9fe2c2`。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；显示链路实际表现需设备侧复核。

## 1.22 code 15 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.22`
- versionCode：`15`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.22-code15.apk`
- 源码归档：`iDroid-Plus-source-1.22-code15.zip`

### 稳定性加固

- 面板事件出站队列：输入与传感器事件载荷为空时不入队；排空批次时空事件与空载荷被跳过，避免数组拷贝读到空指针。
- 队列优先级与时间戳包顺序保持不变；图形、相机、网络路径沿用上一版防御。
- 蓝牙代码保持原样，等待上游主仓库后续支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `15`、versionName `1.22`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`；zipalign 校验通过。
- APK SHA-256：`50c7b7bd0df220f0868661ce3474e0ee3ab47cba4f72dfa4d3a93277e40f3e3e`。
- 源码归档 SHA-256：`8a80da2ea42f2e112ba27471794721b5f0f4db1ad1bc40117eb9c463693c12e1`。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；事件队列实际表现需设备侧复核。

## 1.21 code 14 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.21`
- versionCode：`14`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.21-code14.apk`
- 源码归档：`iDroid-Plus-source-1.21-code14.zip`

### 稳定性加固

- 震动反馈：震动服务缺失时构造与播放路径安全返回，不再读取空 Vibrator；持续震动结束前做空引用防护。
- 震动链路：同步队列关闭时使用安全退出，避免线程在事件排空前被强制终止。
- 其余图形、相机、网络与蓝牙路径保持上一版状态；蓝牙仍等待上游主仓库支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `14`、versionName `1.21`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`；zipalign 校验通过。
- APK SHA-256：`bcdd8c4f8438413fcedbae74e21ab0c54501471f54b564b570d07ce5a9951ee2`。
- 源码归档 SHA-256：`4272d0cc80edc7a1c54eb3d65a8cdbfb0ff426fda217d95069023b165eebe46c`。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；震动实际表现与缺库回退还需设备侧复核。

## 1.20 code 13 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.20`
- versionCode：`13`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.20-code13.apk`
- 源码归档：`iDroid-Plus-source-1.20-code13.zip`

### GPU 加速与稳定性加固

- GPU 启动链：真实硬件 GPU（系统厂商驱动）优先，经内置图形调用转移层后依次尝试 Turnip、PanVK，SwiftShader 软件 Vulkan 与 CPU 窗口合成仅作最后兜底；启动顺序沿用既有探测与记忆机制。
- 传感器链路：传感器事件值缺失或长度不足时安全丢弃，不再把空值写入缓存；传感器服务为空时退出订阅流程，避免注册与读取阶段空指针。
- 姿态与指南针：旋转向量四元数样本长度校验后再做坐标重映射；设备姿态缓存与重力加速度样本在缺失时保持上次有效值，防止指南针朝向计算读取越界。
- 兼容性回退：面板层保留旧内核与低版本安卓的空值防御路径；蓝牙代码保持原样，等待上游主仓库后续支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `13`、versionName `1.20`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`，v2/v3 签名方案有效；zipalign 校验通过。
- 原生库均为 ARM aarch64；SwiftShader 仅依赖 `liblog.so`、`libnativewindow.so`、`libm.so`、`libdl.so`、`libc.so`。
- DEX 内可检索到 `gpu_software_compat`、`hardwareVendor`、`gpu_render_mode`、`libvk_swiftshader.so`。
- APK SHA-256：`203c54ebfe64416c620e0321c0b1430b3f87bd4ed74bf4938bf5ef3d880abff1`，大小 67,783,917 字节。
- 源码归档 SHA-256：`6bc3c41edb5b6de3d42e5783e75d8da25f7849334859e4b49175c2f2fa863e26`，大小 3,068,640 字节。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；图形性能、传感器与指南针实际表现、开关持久化与缺库回退还需设备侧复核。预编译 guest 内核与 GPU host 二进制不在面板编译链路内，本版不重编译这些产物。源码默认 GPL-3.0-or-later，例外许可见 `CONTRIBUTING.md`；SwiftShader 锁定提交 `f004bd69ef474cdfebe9a61ebffab4d1d906de93`。

## 1.1.8 code 12 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.1.8`
- versionCode：`12`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.1.8-code12.apk`
- 源码归档：`iDroid-Plus-source-1.1.8-code12.zip`

### 稳定性与兼容性加固

- GPU 兼容路径：优先直接使用真实 GPU 硬件加速，中间经过内置图形调用转移层；其后依次为 Mesa 驱动、SwiftShader 软件 Vulkan，CPU 窗口合成排在最后。兼容开关适用于所有设备。
- 相机链路：逐相机捕获 `CameraAccessException` 与 `IllegalArgumentException`，跳过不可读相机；空特性、空预览/静态尺寸、YUV 平面缺失或空平面时安全返回，避免采集线程崩溃。
- 网络链路：路由表、地址列表与地址对象增加空值防护；Wi-Fi 与蜂窝回退在网络回调缺失属性时保持上次有效状态，不抛出空指针。
- 内核启动：原生库目录缺失时返回启动失败状态，不再拼接空路径；厂商识别在 `SOC_MODEL` 缺失时回退到硬件标识。
- 蓝牙代码保持原样，未改动；等待上游主仓库后续支持。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `12`、versionName `1.1.8`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`，v2/v3 签名方案有效；zipalign 校验通过。
- 原生库均为 ARM aarch64；SwiftShader 仅依赖 `liblog.so`、`libnativewindow.so`、`libm.so`、`libdl.so`、`libc.so`。
- DEX 内可检索到 `gpu_software_compat`、`hardwareVendor`、`Android Cellular`、`gpu_render_mode`、`libvk_swiftshader.so`。
- APK SHA-256：`bbb2414261d803e882f42c9fcc9b8d55d91f03959202367997bb04bc1eb519b9`，大小 67,783,917 字节。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；三档图形、相机采集、网络连通性、开关持久化与缺库回退还需设备侧复核。源码默认 GPL-3.0-or-later，例外许可见 `CONTRIBUTING.md`；SwiftShader 锁定提交 `f004bd69ef474cdfebe9a61ebffab4d1d906de93`。

## 1.1.7 code 11 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.1.7`
- versionCode：`11`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.1.7-code11.apk`
- 源码归档：`iDroid-Plus-source-1.1.7-code11.zip`

### 软件 GPU 兼容开关

- 新增独立偏好 `gpu_software_compat`，设置页标题「软件 GPU 兼容」。
- **开启**：跳过全部硬件驱动探测，直接使用内置 SwiftShader 软件 Vulkan；软件 Vulkan 无法运行时，CPU 窗口合成仍是最后兜底。
- **关闭**：保持自动回退链，系统驱动 → Turnip → PanVK → SwiftShader → CPU。
- 代价说明：软件路径由处理器执行，响应速度和帧率比可用的硬件 GPU 慢；仅用于兼容性兜底，不承诺硬件级流畅度，也不调用真实 GPU 硬件加速。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `11`、versionName `1.1.7`，应用名 `iDroid Plus 333`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`，v2/v3 签名方案有效。
- 原生库均为 ARM aarch64；SwiftShader 仅依赖 `liblog.so`、`libnativewindow.so`、`libm.so`、`libdl.so`、`libc.so`。
- DEX 内可检索到 `gpu_software_compat`、`hardwareVendor`、`Android Cellular`、`gpu_render_mode`、`libvk_swiftshader.so`。
- APK SHA-256：`aa58ae6997c9add0d3942e74e0b810169f8eda686c5ff6effa06c472a45f3359`，大小 67,783,917 字节。

### 边界与归属

无真机崩溃日志，本版仅代码级防御与静态校验；三档图形、开关持久化、缺库回退和蜂窝 Guest 连通性仍需设备侧复核。源码默认 GPL-3.0-or-later，例外许可见 `CONTRIBUTING.md`；SwiftShader 锁定提交 `f004bd69ef474cdfebe9a61ebffab4d1d906de93`。

## 1.1.6 code 10 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.1.6`
- versionCode：`10`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.1.6-code10.apk`
- 源码归档：`iDroid-Plus-source-1.1.6-code10.zip`

### 目标

在 1.1.5 稳定性修复基础上再做一轮兼容性和代码级清扫。本版没有真机崩溃日志，因此只做代码层防御和静态校验，不声称已在真机复现或修复任何问题。

### 兼容性与防御性改动

- **GPU 探测与厂商识别**：`Gpu` 增加芯片厂商标签（Qualcomm、ARM、MediaTek、unknown）；Turnip 优先的 SoC 判断从 SM6475 扩展到已知 Adreno 系列前缀；驱动库存在性判断对空 Context 和空原生库目录做了防护。
- **回退链加固**：硬件驱动（系统、Turnip、PanVK）全部尝试之后，才轮到内置 SwiftShader 软件 Vulkan，最后才是 CPU 窗口合成；软件模式被选中但其库缺失时不再返回空驱动列表，继续走硬件尝试和 CPU 兜底。
- **软件 GPU 兜底开关**：设置中新增「软件 GPU 兜底」开关（偏好 `gpu_force_software`）。开启后，硬件驱动全部失败才尝试 SwiftShader 软件 Vulkan；该路径由处理器执行光栅化，响应比可用的硬件 GPU 慢，CPU 窗口合成仍是最后兜底。
- **旧偏好迁移**：`cpu_rendering` 到 `gpu_render_mode` 的迁移保留；未知枚举值继续回落到默认硬件模式。
- **空指针与网络回调防护**：`NetworkLink` 和 `WifiLink` 对路由目标、网关、链路地址、回调网络对象增加空值判断；缺失地址不再中断整条记录发布。
- **低内存与旧版本**：应用实现 `onTrimMemory` 记录内存级别；网络回调的权限异常继续被捕获，不向崩溃处理器抛出。
- **资源与 so 缺失**：GPU 主机库和可选 Shim 库按文件存在性检查；缺失库时跳过对应驱动尝试，不伪装驱动已加载。

### 本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `10`、versionName `1.1.6`，应用名 `iDroid Plus 333`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`，v2/v3 签名方案有效。
- 原生库均为 ARM aarch64；SwiftShader 仅依赖 `liblog.so`、`libnativewindow.so`、`libm.so`、`libdl.so`、`libc.so`。
- DEX 内可检索到 `gpu_force_software`、`hardwareVendor`、`Android Cellular`、`gpu_render_mode`、`libvk_swiftshader.so` 与模糊关闭项环境变量。
- APK SHA-256：`85f20fe5257efb1386ba9d96448e17e4f58727145f092948b638fa3ab5fa60e0`，大小 67,783,917 字节。

### 尚未完成的设备侧复核

- 硬件、软件、CPU 三档及兜底开关的真机启动、模式持久化、缺库回退。
- 蜂窝网络下的 Guest 连通性；低内存场景的界面表现。
- Linux 环境无法构建的 iOS guest 守护进程、Metal/watch/macOS Mach-O bundle、音频驱动和相机 ISP，仍属于上游工具链兼容边界。

### 性能边界与归属

硬件 GPU 为最快路径；软件 GPU 只保证图形命令链路，不承诺硬件帧率；CPU 兜底最慢。本分叉基于 [tiann/iDroid](https://github.com/tiann/iDroid)，SwiftShader 锁定提交 `f004bd69ef474cdfebe9a61ebffab4d1d906de93`；源码默认 GPL-3.0-or-later，例外许可见 `CONTRIBUTING.md`。

## 1.1.5 code 9 — 2026-12-16

### 版本信息

- 应用名：iDroid Plus 333
- 包名：`dev.idroid.plus333`
- versionName：`1.1.5`
- versionCode：`9`
- 原生 ABI：`arm64-v8a`
- Release APK：`idroid-1.1.5-code9.apk`
- 源码归档：`iDroid-Plus-source-1.1.5-code9.zip`

### 稳定性目标

本版以稳定性为主，不新增面向用户的功能。当前没有真机崩溃日志，因此不推断崩溃根因，只在代码层保留可复核的证据。

### 崩溃记录与日志落盘

- 新增 `CrashLog`：注册默认未捕获异常处理器，把线程、进程 PID、时间戳、包名和完整堆栈写入应用私有目录 `files/crashes/crash-<pid>-<时间戳>.txt`；记录完成后交回原有处理器，系统默认崩溃流程不受影响。
- 记录过程自身捕获所有 `Throwable`，失败时只写一条错误日志，不会掩盖原始异常。

### 网络链路

- `WifiLink` 的网络请求在 Wi-Fi 之外补充蜂窝网络传输类型；没有 Wi-Fi 可用时选择已连接的蜂窝链路作为兜底，入站记录使用合成标识 `Android Cellular`。
- `NetworkLink` 继续发布默认网络的 IPv4 前缀、网关和 DNS，不区分传输类型。

### 图形回退链

- 硬件模式下驱动尝试顺序为系统驱动 → Turnip → PanVK；全部失败后再尝试内置 SwiftShader 软件 Vulkan，最后才落到 CPU 窗口合成兜底。
- 三档偏好 `gpu_render_mode` 与旧 `cpu_rendering` 布尔偏好的迁移保持不变。
- 选择软件 GPU 但本机缺少 SwiftShader 库时，应用回退到现有硬件驱动列表，不会伪装成软件驱动已经加载。

### 上游合并

- 合并上游 tiann/iDroid 提交 `b8ea48182cfe902732d334400d9440bcad430fc5`（Core Animation variable blur 改走 render passes）：`Gpu.options()` 增加 `CA_DISABLE_COMPUTE_COPY_BASE_MIP=1` 和 `CA_DISABLE_COMPUTE_DOWNSAMPLE_BLUR=1`，并同步 `scripts/boot-gpu.sh` 与 `gpu/README.md` 的说明。冲突处保留本分叉的三档图形、偏好迁移和 SwiftShader 补丁。

### 性能边界

- 硬件 GPU 为最快路径；软件 GPU 由处理器执行光栅化，只保证图形命令链路，不承诺硬件帧率；CPU 兜底最慢，部分界面和应用可能绘制异常。
- 软件渲染帧率取决于处理器核心与实现，本版不提供帧率承诺。

### 本版本地静态校验

- `aapt2 dump badging`：包名 `dev.idroid.plus333`、versionCode `9`、versionName `1.1.5`，应用名 `iDroid Plus 333`，原生代码 `arm64-v8a`。
- `apksigner verify` 通过，签名 DN `CN=iDroid debug`，v2/v3 签名方案有效。
- APK 原生库均为 ARM aarch64；SwiftShader 共享库仅依赖 `liblog.so`、`libnativewindow.so`、`libm.so`、`libdl.so` 和 `libc.so`。
- DEX 内可检索到 `CrashLog`、`Android Cellular`、`gpu_render_mode`、`libvk_swiftshader.so` 与新关闭项环境变量。
- APK SHA-256：`b46040bb5cf912e4dd262e2c4880f6b3ca4972e5e0638dbfc0b01614f50bb001`，大小 67,783,917 字节。

### 尚未完成的设备侧复核

- 硬件 GPU、软件 GPU、CPU 兜底三条路径的真机启动和界面绘制。
- 图形模式选择持久化、旧偏好迁移、缺库回退，以及蜂窝网络下的 iOS 网络连通性。
- Linux 环境无法构建的 iOS guest 守护进程、Metal/watch/macOS Mach-O bundle、音频驱动和相机 ISP，仍属于上游工具链兼容边界，不代表本分叉删除了这些源码。

### 上游归属与许可证

本分叉基于 [tiann/iDroid](https://github.com/tiann/iDroid)。SwiftShader 来自 [google/SwiftShader](https://github.com/google/swiftshader.git)，锁定提交为 `f004bd69ef474cdfebe9a61ebffab4d1d906de93`。分叉改动不替换上游版权、许可证或许可条款；源码默认 GPL-3.0-or-later，`gpu/patches/` 与 `gpu/bundle/compat/` 的例外许可见 `CONTRIBUTING.md`。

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

### 尚未完成的设备侧复核

- 硬件 GPU、软件 GPU、CPU 兜底三条路径的真机启动和界面绘制。
- 图形模式选择持久化、首启动图形步骤、旧偏好迁移和软件库缺失时的回退行为。
- Linux 环境无法构建的 iOS guest 守护进程、Metal/watch/macOS Mach-O bundle、音频驱动和相机 ISP，仍属于上游工具链兼容边界，不代表本分叉删除了这些源码。

### 上游归属

本分叉基于 [tiann/iDroid](https://github.com/tiann/iDroid)。SwiftShader 来自 [google/SwiftShader](https://github.com/google/swiftshader.git)，锁定提交为 `f004bd69ef474cdfebe9a61ebffab4d1d906de93`。分叉改动不替换上游版权、许可证或许可条款。
