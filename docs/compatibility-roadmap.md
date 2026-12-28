# 兼容性与改进路线图 — code68

本文件把《二次分支技术改进建议与实施方案》的条目映射到 iDroid Plus 333 的现有源码，
标注本轮（code68，在 code67 基线上合并上游 main 123 个提交）已承接、部分承接与未闭环范围。建议文档中的目录划分只是逻辑边界，
实施时优先复用现有模块，不为目录整洁大规模搬移代码。

## 通用分级原则（贯穿所有条目）

- 兼容判断只基于运行时查询到的结果：Vulkan API 版本、队列族、内存类型、设备扩展、
  Feature、图像格式、外部内存能力与核心限制。禁止按 Mali-G52、Kirin810、GPU 品牌或
  设备名编写新的特判分支。
- Vulkan 1.0、1.1、1.2、1.3+ 走同一套最小集探测。高级特性或扩展缺失时记录警告，
  接入运行时既有可选降级路径；只有最小可运行集不满足时，由运行时门槛拒绝（status 5）。
- CPU 合成是最后兜底，不是默认渲染路径；软件 Vulkan（SwiftShader）同样受运行时必需
  特性约束，不假设它自动满足全部硬件驱动要求。
- 未在真机验证的能力一律标注为未知或实验性，不写成正式支持。

## 状态口径

- **已具备**：现有代码与测试覆盖该路径，本轮未改动行为。
- **部分**：现有代码承接了建议的一部分，剩余子项列入开放范围。
- **未实现**：本轮不落地，仅作为后续路线记录；不得在发布说明中声称完成。

## P0 基线治理与兼容

| 建议条目 | 现有代码位置 | 状态 | 说明与开放范围 |
| --- | --- | --- | --- |
| 固定可复现基线、依赖版本与构建参数（建议 1.1） | `scripts/build-apk.sh`、`scripts/build-gpu.sh`、`scripts/test-host.sh` | 部分 | 工具链口径见 README 与 CHANGELOG：JDK 17、NDK r29、Go、Cargo；基线 APK、日志与 SHA-256 已在 code58/code66/code67/code68 发布记录中保存。开放：干净环境复现构建与基线分支自动化归档。 |
| 分支与提交管理（建议 1.2） | 本地备份分支 `backup/pre-code58-merge`；合并提交与功能提交分开 | 已具备 | 上游同步在独立提交完成；开放：`feature/*`、`experimental/*` 分支流程制度化。 |
| 独立应用标识、包名、签名与更新渠道（建议 1.3） | 包名 `dev.idroid.plus333`；`apksigner` v2/v3 校验；更新检查绑定本仓库 | 已具备 | 开放：签名密钥离线备份与轮换流程文档化；更新包安装前的 ABI、版本、包标识与摘要校验记录。 |
| 统一 CPU/内核/系统调用能力探测（建议 2.1） | `kernel/pacga.cpp`、`kernel/vm.cpp`、`gpu/host/vulkan_adapt.c` | 部分 | CPU LSE/PAuth/PAC 探测在内核侧；Vulkan 档位、队列、内存、扩展、格式与限制探测在适配器侧。开放：支持 / 受限 / 未知 / 不支持四态结果的统一抽象层。 |
| `MAP_FIXED_NOREPLACE` 安全回退（建议 2.2） | `kernel/vm.cpp`；`tests/host/vmfixedclaimtest.cpp` | 已具备 | 旧内核先探测 `MAP_FIXED_NOREPLACE`，仅对本模块预留区使用 `MAP_FIXED`；主机测试覆盖预留区所有权与地址冲突。开放：部分重叠、并发申请与释放后重用的真机复核。 |
| pidfd 与进程生命周期（建议 2.3） | `kernel/bsd_proc.cpp`；`tests/host/proclifecycle.cpp`；`tests/host/test_gpu_host_pidfd.py` | 部分 | 进程创建、运行、退出、回收与 IPC 清理状态已有测试；开放：PID 重用、父进程提前退出、异常终止与重复清理的边界复核。 |
| Android libc 兼容与时钟语义（建议 3.1、3.2） | host-compat 预加载兼容层；`tests/host/semtest.cpp`、`tests/host/waittest.cpp` | 部分 | 符号缺失、系统调用不支持、权限拒绝与资源耗尽的错误区分已有基础；开放：逐接口核对 `clock_id`、剩余时长计算与信号中断重试。 |
| ABI 与动态库符号检查（建议 3.3） | `tests/abi/`；APK `arm64-v8a` native-code 校验 | 部分 | 静态 ABI 清单与 badging 检查已有；开放：ELF 动态符号缺失的自动化门禁。 |

## P1 GPU、显示与稳定性（本轮承接项）

| 建议条目 | 现有代码位置 | 状态 | 说明与开放范围 |
| --- | --- | --- | --- |
| 统一 Frame ID 与跨阶段 Trace（建议 4.1） | `gpu/host/frame_trace.hpp`、`gpu/host/swap_images.hpp` | 部分 | 单帧以 surface id 与 present 序列标识，阶段时间戳覆盖 Start→Ready→Locked→Posted→Notified→Returned→End。开放：Metal 命令缓冲、Vulkan 执行、Buffer 导入与 Present 之间的跨层同一标识关联。 |
| 纹理格式与颜色通道映射（建议 4.2） | `gpu/host/` 纹理导入诊断；`gpu/perf/` 回归脚本 | 部分 | 既有 RGBA/BGRA 通道顺序、stride 与格式记录；开放：固定测试图案与像素值断言，按驱动核查格式、Usage 与 External Memory 支持。 |
| Alpha 混合一致性（建议 4.3） | 既有 Alpha 标记与保留帧路径 | 部分 | 预乘标志随纹理导入记录；开放：Alpha 0 / 0.5 / 1、多层叠加与透明背景模糊的回归测试集。 |
| 色彩空间与 YUV 转换（建议 4.4） | 运行时 Rust 侧（`work/src/metal2vulkan/`） | 未实现 | 主机侧不读取像素；色域标记、YUV 矩阵与范围测试数据待运行时闭环。 |
| Buffer、Fence 与资源生命周期（建议 4.5） | `gpu/host/surface_writes.hpp`、`gpu/host/swap_images.hpp`、`gpu/host/frame_trace.hpp` | 部分 | 本轮在头文件补注 Allocate→Import→Render→Submit→Present→Release 各阶段的所有权与等待责任：写入序列由队列排序、快照由读取方持有，缓冲释放等待完成序列。开放：跨进程导入有效性、Fence 未完成时复用缓冲的压力与句柄泄漏测试。 |
| GPU 能力协商而非只看版本（建议 4.6） | `gpu/host/vulkan_adapt.c` 的 `learn_physical`；运行时 `work/src/metal2vulkan/crates/metal2vulkan-runtime/src/floor.rs` | 部分 | 本轮探测补充外部内存扩展、RGBA8/BGRA8 常见格式支持、核心限制，以及地址模型、bindless 描述符、线光栅化三类通用降级缺口计数；本层不启用缺失特性、不替代翻译实现、不在主机层拒绝设备。必要 / 可选 / 优化扩展分级仍由运行时 `REQUIRED` / `OPTIONAL` 模型承担。开放：初始化前后实际启用能力与探测报告的对照记录；双 32 位地址拆分和固定槽位描述符翻译降级仍未落地。 |
| 驱动档案与软件回退（建议 4.7） | `app/src/dev/idroid/plus333/Gpu.java`；SwiftShader 直接加载路径；CPU 合成兜底 | 部分 | 硬件 Vulkan、软件 Vulkan、CPU 合成三档与缺失库回退已有；开放：按 GPU 型号、驱动版本、Android/内核组合维护结构化能力档案；界面显示实际运行后端与回退原因，而不仅是用户选择的模式。未闭环：低于运行时楼层的 Mali-G52 被拒后，SwiftShader 兜底仍报 status 5，根因在预编译 Rust 运行时楼层判定，待真机日志区分“无可用物理设备”与“池主机内存被拒绝”。 |
| 独立 OpenGL ES 后端（建议 4.8） | `GlesProbe` 探针 | 未实现（P3） | EGL/GLES 探针只报告可用属性，没有资源模型、Shader 转换、同步、图像格式与合成语义；探针不等于后端。 |
| Surface 图层管理与图层诊断（建议 5.1、5.2） | `gpu/host/display_out.hpp`、`gpu/host/surface_writes.hpp` | 部分 | Buffer 与 Surface 对应关系、旧帧保留已有；开放：稳定 Surface ID、Z 序、裁剪矩形、Alpha 与 Present 时间的图层诊断记录。 |
| 帧时间与延迟统计（建议 5.3） | `gpu/perf/present.py`、`gpu/perf/gaps.py` | 部分 | 现有帧间隙与 Present 采样；开放：1% Low、P95/P99 帧时间、输入到显示延迟与 GPU 排队时间指标。 |
| 启动状态机、启动诊断与崩溃恢复（建议 6） | 既有 home-ready 轮询与超时兜底 | 未实现 | 开放：明确的启动阶段状态机、阶段耗时与失败原因展示、连续失败安全模式、最后一次成功配置保护。 |
| 内存预算与缓存策略（建议 7） | `onTrimMemory` 压力等级日志；图标缓存 `IconCache` | 部分 | 可重建缓存回收已有基础；开放：动态内存预算、纹理 / Shader / Pipeline 缓存按压力回收，Pipeline Cache 与驱动及运行时版本绑定校验。 |

## P2 桥接与界面（本轮不实现，路线记录）

| 建议条目 | 现有基础 | 开放范围 |
| --- | --- | --- |
| 文件桥双向授权目录、变更通知、冲突与完整性校验（建议 8.1） | `PhoneBridge`、`CommBridge` | 授权目录边界、路径穿越与符号链接测试、断点恢复与大小限制。 |
| 剪贴板双向同步与冲突处理（建议 8.2） | 既有文本剪贴板同步 | 来源标识、重复内容检测、冲突策略与用户开关；敏感内容不落日志。 |
| 音频焦点、采样率、声道、中断恢复（建议 8.3） | host audio link | 焦点抢占、前后台切换恢复、延迟与欠载统计。 |
| 相机枚举、前后切换、分辨率帧率协商（建议 8.4） | `guest/camera/` | 占用与异常退出重开、自动曝光对焦、横竖屏转换测试。 |
| 传感器单位、坐标系与外设映射（建议 8.5） | 传感器、键盘鼠标手柄路径 | 坐标系与时间戳统一、采样频率变化下的数据一致性。 |
| 通知与网络状态同步（建议 8.6） | 网络共享状态基础 | 通知点击跳转、Wi-Fi / 蜂窝 / 离线区分；敏感操作逐项授权。 |
| 设备兼容页、GPU 控制中心、脱敏诊断导出与多配置文件（建议 9） | 设置页与三档图形模式 | 能力报告展示、后端与回退原因显示、诊断日志导出、安全配置选择。 |

## P3 长期实验（本轮不实现）

- 独立 OpenGL ES 后端：资源模型、SPIR-V/Shader 转换、同步与图像格式、合成语义全部需要独立实现。
- 新合成器与图层模型重构。
- GPU 调度与功耗策略（省电 / 平衡 / 高性能 / 自动）。
- 扩大不同 GPU、内核与 Android 组合的真机覆盖矩阵。

## 本轮未闭环清单（发布说明不得声称已完成）

1. Vulkan 1.0 硬件运行时核心路径未做适配与真机验证；本版不声称 1.0 硬件 Vulkan 可用。
2. 双 32 位地址拆分、固定槽位描述符等 Shader 翻译降级本轮未安全落地；CPU 合成兜底保留。
3. 色彩空间 / YUV 转换、启动状态机与安全模式、内存动态预算、图层 Z 序诊断、帧时间 P95/P99
   与上述 P2 桥接条目均未实现，仅保留为路线。
4. 访客黑屏、紫屏、面板全黑、控制中心灰底、壁纸模糊层、弹窗占位、Home 指示条错位等
   画面问题仍待真机日志与帧画面复核。
