# 许可证说明 — iDroid-Plus 分叉改动

## 上游仓库绑定

本分叉合并自两个上游项目，均以 GPL-3.0-or-later 发布：

- 主上游：[tiann/iDroid](https://github.com/tiann/iDroid) —— Android 应用内运行 iOS 的基座，内核、Guest、App 与固件准备流程沿用其代码与 SPDX 许可证头。
- 第二上游：[Awdndczs/OpenDroid](https://github.com/Awdndczs/OpenDroid) —— 多 iOS 版本支持（iOS 18 内核分派、18.6.1 缓存补丁、设置向导重跑、按根版本选择内核、机型与固件版本选择器 `Ipsw.java`、Home 键视图 `HomeKey.java`、`Device.java` 机型表与面板几何、`FirmwareDownload.java` 归档成员规则选择、`FirmwareInstall.java` 安装权重估算、`PhoneDisplay.java` 与 `MainActivity.java` 面板适配）的参考来源。OpenDroid 是 iDroid v0.11.0 的二创，其改动清单与 `Modified for OpenDroid, 2026-12` 文件声明保留在原仓库；本分叉按文件包名 `dev.idroid.plus333` 适配后并入，未替换其上游版权或许可条款。

## 本分叉新增改动的用途

本仓库是上游 iDroid 的个人分叉。分叉作者在上游代码之上新增或修改的部分，
仅供个人学习、研究与非商用评估用途；不授予任何商业使用、销售、捆绑分发或
盈利性服务的权利。若需要商用，须自行取得全部相关组件的授权。

## 上游与第三方组件仍按原许可证发布

本分叉不能单方面更改上游 GPL、LGPL 代码的许可证，也没有替换仓库主 LICENSE：

- 仓库主 `LICENSE` 为 **GPL-3.0-or-later**，适用于上游 iDroid 主体代码。
- `gpu/patches/` 下对 reims-vgpu、metal2vulkan 的修改保留上游各自的
  GPL-2.0-or-later、LGPL-3.0-or-later 等原始许可。
- `tools/fwprep/aea/` 等第三方组件保留 MIT、BSD、Apache-2.0 等各自原许可证，
  以组件目录内的 LICENSE、版权声明或源文件 SPDX 头为准。
- 每个源文件首行的 `SPDX-License-Identifier` 仍是该文件许可证的权威标注。

## 区分原则

- 上游 GPL/LGPL 代码的许可状态由上游作者与原许可证决定，分叉改动不改变其条款。
- 本 NOTICE 只说明分叉新增改动的非商用评估定位，不构成对上游或第三方组件
  许可证的修改、豁免或重新授权。
- README、CHANGELOG、兼容性文档中的许可证描述均保留上述区分；如本文件与上游
  组件自带许可证声明冲突，以该组件原始许可证文件为准。
