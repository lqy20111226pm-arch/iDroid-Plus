# iDroid Plus 333 — 合规性修改与理解性修改对照报告

- 仓库：`/home/user/Doubao/chats/38456567133729026/iDroid`
- 基线：HEAD `95123472`，Release 1.60.1.12.22 code47，包名 `dev.idroid.plus333`，ABI `arm64-v8a`
- 本轮范围：中文（`values-zh`）翻译补齐与术语/理解校对；站点与构建脚本的合规归属链接、陈旧版本文案修订。
- 环境限制：本机无 Android SDK / NDK / Gradle，本轮只改 XML / HTML / Markdown / Python 文本并做解析与单元测试校验，未重新打包 APK，未提交 git commit。

## 一、校验结果

| 校验项 | 结果 |
| --- | --- |
| `app/res/values-zh/*.xml` XML 解析（ElementTree） | 通过，0 解析错误 |
| 中文 strings/navigation 缺 key（对照英文默认 `values/`） | 0 缺失、0 多余 |
| `%1$d` 等格式占位符中英集合比对 | 0 错配 |
| `scripts/check-translations.py`（含 `--require-complete values-zh`） | 退出码 0，`values-zh 720/720` |
| `scripts/test_build_site.py`（16 个用例） | 全部 OK |
| 残留旧术语「客体」（`app/res/values-zh/`） | 0 文件 |

## 二、理解性修改（中文翻译）

### 2.1 补齐缺失译文（13 条）

| 文件 | key | 译文 |
| --- | --- | --- |
| `app/res/values-zh/strings.xml` | `phantom_step_skip` | 已显示则跳过 |
| `app/res/values-zh/strings.xml` | `settings_bottom_room` | 为安卓底部手势留出空间 |
| `app/res/values-zh/strings.xml` | `settings_bottom_room_on` | 底部留出一条黑边给安卓，同时隐藏其导航栏；从 iOS 底部边缘上滑即可避开安卓主页手势 |
| `app/res/values-zh/strings.xml` | `settings_bottom_room_off` | 画面铺满到底部边缘；安卓的主页上滑手势可能在那里接管滑动 |
| `app/res/values-zh/strings.xml` | `settings_right_edge_home` | 右边缘返回手势回到主页 |
| `app/res/values-zh/strings.xml` | `settings_right_edge_home_on` | 从安卓右边缘向内滑动时，按下 iOS 主页键，而不是进入 iOS 界面 |
| `app/res/values-zh/strings.xml` | `settings_right_edge_home_off` | 右边缘滑动不纳入安卓返回手势，转发给 iOS 处理 |
| `app/res/values-zh/strings.xml` | `settings_pin_screen` | 锁定屏幕以屏蔽安卓手势 |
| `app/res/values-zh/strings.xml` | `settings_pin_screen_on` | 打开时请求安卓屏幕固定，屏蔽安卓主页、最近任务和通知栏下拉滑动 |
| `app/res/values-zh/strings.xml` | `settings_pin_screen_off` | 安卓系统手势在顶部和底部边缘保持可用 |
| `app/res/values-zh/navigation.xml` | `nav_pin` | 锁定屏幕（屏蔽安卓手势） |
| `app/res/values-zh/navigation.xml` | `nav_unpin` | 解除屏幕锁定 |
| `app/res/values-zh/navigation.xml` | `nav_pin_unavailable` | 请先在安卓安全设置中开启应用固定 |

### 2.2 术语统一：客体 → 访客

英文 `guest` 在旧中文译文里混译为「客体」与「访客」。本轮统一为「访客」，涉及 5 个文件：

- `app/res/values-zh/strings.xml`
- `app/res/values-zh/navigation.xml`
- `app/res/values-zh/brightness.xml`
- `app/res/values-zh/network-check.xml`
- `app/res/values-zh/settings_help.xml`

### 2.3 理解偏差校对（2 处）

| key | 英文原文 | 旧中文（偏差） | 改后中文 |
| --- | --- | --- | --- |
| `settings_performance_detail` | Delivered frame rate, screen refresh and guest target | 显示交付帧率、屏幕刷新率和 **iOS 请求**帧率 | 交付帧率、屏幕刷新率和**访客目标**帧率 |
| `settings_sileo_warning` | …modify guest files. | 修改**虚拟设备中的**文件 | 修改**访客系统中的**文件 |

其余可接受表述（如 haptic sync 译为铃声与振动）保留未动。

## 三、合规性修改（归属链接与版本文案）

### 3.1 面向用户的仓库链接：上游 `tiann/iDroid` → 分叉 `lqy20111226pm-arch/iDroid-Plus`

App 更新检查 `UpdateCheck.java` 实际绑定分叉仓库；站点此前把源码 / Releases / Issues / 讨论区 / 已知问题 / 开发文档链接指向上游，与下载渠道不一致。本轮改指分叉：

| 文件 | 修订内容 |
| --- | --- |
| `scripts/build-site.py` | `REPO` 常量由 `tiann/iDroid` 改为分叉；Releases API 与 beta 标签链接同步指向分叉 |
| `scripts/test_build_site.py` | 测试 fixture 中的 release URL / html_url 改指分叉 |
| `site/_partials/footer.html` | 源代码链接改指分叉（作者署名 `weishu` / `github.com/tiann` 为上游归属，保留） |
| `site/_partials/nav.html` | 已知问题、讨论区链接改指分叉 |
| `site/devices/index.html` | Discussions、KNOWN-ISSUES 链接改指分叉 |
| `site/download/index.html` | Releases 链接与 `<code>` 仓库名双语改指分叉；文案明确「本分叉仓库」 |
| `site/index.html` | GitHub 源码链接、已知问题链接改指分叉 |
| `site/install-ipa/index.html` | KNOWN-ISSUES、`docs/development.md` 链接改指分叉 |
| `site/llms.txt` | Releases 链接改指分叉 |

### 3.2 陈旧版本文案同步到 code47

| 文件 | 旧文案 | 改后 |
| --- | --- | --- |
| `site/index.html` | Current release 1.51 code 45（中英摘要） | Current release 1.60.1.12.22 code 47，摘要对齐本轮 CHANGELOG（DriverPolicy、CarPlay/蓝牙、Camera、固件看门狗、iOS 18 显示链路探针） |
| `site/index.html` | Page describes version 0.10 (December 17, 2026) | 去掉硬编码旧版本号与日期，改为「最新版本及日期见上方」 |
| `site/llms.txt` | Describes version 0.10, released December 17, 2026 | 去掉硬编码版本/日期，改指 Releases 页 |
| `site/llms.txt` | Changelog 摘要首条为 1.51 code 45 | 首条改为 1.60.1.12.22 code 47；1.51 code 45 保留为 Earlier release 历史条目 |

### 3.3 保留未改的上游归属（合规所需署名）

下列位置的 `tiann/iDroid` 是版权 / 许可证 / 提交出处署名，不属于可切换的下载渠道链接，按 GPL 与归属要求保留：

- `README.md`（Upstream 链接、上游归属段）、`NOTICE.md`（主上游条目）、`CHANGELOG.md`（合并基线与历史版本说明）、`KNOWN-ISSUES.md`（上游 issue / PR / 旧版本号引用）、`docs/gpu/in-place-attachment-reads.md`（上游 PR #1613 出处）、`spikes/avplayer/README.md`（上游 issue 引用）。
- `app/src/` Java 注释中的 `tiann/iDroid#编号` 为出处引用，保留。

### 3.4 既有合规基线（复核确认，无需新增改动）

- `README.md` Legal / License 段：独立分叉声明、与 Apple / Google 无关联、商标声明、GPL-3.0-or-later、`TRADEMARKS.md`、免责担保条款齐备。
- `NOTICE.md`：区分上游 GPL / LGPL / MIT / BSD / Apache 许可，说明分叉新增改动仅供个人学习、研究与非商用评估。
- App 内字符串：固件许可归属（`about_firmware`）、商标声明（`about_trademark`）、第三方组件许可证（`licenses_body`）、`settings_sileo_warning` 的 educational-only 与第三方各自许可证提示齐备。
- `AndroidManifest.xml` 权限：相机、麦克风、蓝牙、网络、位置、通知、安装包、Shizuku API 等；本轮未新增独立隐私政策文件（仓库未发现数据收集 / 广告埋点代码；`logs` 相关字符串仅指本机日志，分享前提示删除个人信息）。

## 四、未纳入本轮的事项（边界说明）

1. 其余 11 个 locale（ar、b+zh+Hant、de、es、fr、in、ja、ko、ru、tr、vi）仍有 13–30 条缺失译文，本轮未翻译。
2. 环境无 SDK / NDK / Gradle，未构建、签名或发布新 APK；`release/` 目录现有 code47 APK 与源码 zip 保持原样，未被本轮改动覆盖。
3. 本轮改动停留在工作区，未执行 `git add` / `commit` / `push`。
4. `site/ads.txt` 含一条 Google AdSense publisher 记录；站点页面未见广告位代码嵌入，本轮未改动，如后续上线需确认该记录归属与用途。
