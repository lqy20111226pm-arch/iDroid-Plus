# iDroid Plus 333 — 其余 11 个 locale 翻译补齐与合规复核报告

- 仓库：`/home/user/Doubao/chats/38456567133729026/iDroid`
- 分支：`merge/upstream-opendroid-next-1.60.1.12.22.03`
- 基线：Release 1.60.1.12.22 code47，包名 `dev.idroid.plus333`，ABI `arm64-v8a`
- 本轮范围：补齐 `ar`、`b+zh+Hant`、`de`、`es`、`fr`、`in`、`ja`、`ko`、`ru`、`tr`、`vi` 共 11 个 locale 相对默认英文 `app/res/values/` 的缺失字符串；新建各 locale 缺失的 `setup_assistant.xml`。
- 环境限制：本机无 Android SDK / NDK / Gradle，本轮只改 XML 文本并做解析与签名校验；未提交 git commit，未打包 APK。

## 一、校验结果

| 校验项 | 结果 |
| --- | --- |
| 11 个 locale 全部 XML ElementTree 解析 | 通过，0 解析错误 |
| 多余 key（译文存在而默认英文缺失） | 0 |
| 占位符签名（编号 + 类型，按编号排序后比对） | 0 错配 |
| `scripts/check-translations.py`（无参数） | 退出码 0，11 个 locale 均 `720/720 resources present` |
| `scripts/check-translations.py --require-complete`（11 个 locale 全部传入） | 退出码 0，无缺失资源 |
| diff 性质 | 纯追加新增 `<string>`，既有译文 0 删除、0 改写 |
| `setup_assistant.xml` | 11 个 locale 全部新建，各含 6 条 `<string>`，带 SPDX 头 |
| 专有名词保留 | `iDroid Plus 333`、`PanVK`、`Turnip`、`SwiftShader`、`Mesa`、`HomeView`、`Finder`、`DMG`、`Setup Assistant`、`Vulkan`、`Monet`、`Dynamic Island`、`Live Activities`、`HFS+`、`APFS`、`ADB`、`Clipboard` 等未译；`app_name` 在 11 个 locale 均保持 `iDroid Plus 333` |

## 二、各 locale 补齐条数

合计 **630** 条新增译文（含每个 locale 新建 `setup_assistant.xml` 的 6 条）。

| locale | 补齐条数 | 分文件明细（文件:条数） |
| --- | --- | --- |
| `ar` | 79 | clipboard 3，files 16，gpu_required 7，mac_desktop 13，navigation 3，settings_help 3，setup_assistant 6，strings 28 |
| `b+zh+Hant` | 39 | gpu_required 7，navigation 3，setup_assistant 6，strings 23 |
| `de` | 41 | gpu_required 7，navigation 3，settings_help 2，setup_assistant 6，strings 23 |
| `es` | 76 | clipboard 3，files 16，gpu_required 7，mac_desktop 13，navigation 3，phone_display 1，settings_help 2，setup_assistant 6，strings 25 |
| `fr` | 48 | gpu_required 7，navigation 3，settings_help 2，setup_assistant 6，strings 30 |
| `in` | 28 | gpu_required 7，settings_help 2，setup_assistant 6，strings 13 |
| `ja` | 91 | clipboard 3，files 16，gpu_required 7，mac_desktop 13，navigation 5，phone_display 10，settings_help 3，setup_assistant 6，strings 28 |
| `ko` | 26 | gpu_required 7，setup_assistant 6，strings 13 |
| `ru` | 88 | clipboard 3，files 16，gpu_required 7，mac_desktop 13，navigation 3，phone_display 10，settings_help 3，setup_assistant 6，strings 27 |
| `tr` | 72 | clipboard 3，files 16，gpu_required 7，mac_desktop 13，navigation 3，settings_help 3，setup_assistant 6，strings 21 |
| `vi` | 42 | gpu_required 7，navigation 3，settings_help 2，setup_assistant 6，strings 24 |

## 三、处理规则

1. **对照源文案**：每条译文以 `app/res/values/` 默认英文为准；缺 key 清单按当前磁盘文件重新核对，未沿用 `/tmp/locale_gap.json` 改动前快照。
2. **占位符**：`%1$s`、`%1$d`、`%2$s`、`%3$d` 等占位符的编号与类型原样保留；允许译文调整语序，编号不变。
3. **术语一致**：同一 key 在 11 个 locale 语义一致；产品名、驱动名、界面名、文件系统名等专有名词不译。
4. **合规措辞**：沿用默认英文的克制口径，不夸大性能、不承诺保证。`settings_software_compat_detail` 等性能相关条目明确说明软件回退路径运行在处理器上，响应与帧率慢于可用的硬件 GPU，不承诺硬件级流畅度；不出现「最快保证」「完美兼容」等绝对化表述。
5. **未触碰内容**：既有 `<plurals>`、`<string-array>` 与既有译文未改动；范围外的历史占位符顺序差异保持原样，未在本轮调整。

## 四、改动文件

- 修改：`app/res/values-{ar,b+zh+Hant,de,es,fr,in,ja,ko,ru,tr,vi}/` 下既有 `clipboard.xml`、`files.xml`、`gpu_required.xml`、`mac_desktop.xml`、`navigation.xml`、`phone_display.xml`、`settings_help.xml`、`strings.xml`（各 locale 按自身缺口涉及其中部分文件）。
- 新建：`app/res/values-{ar,b+zh+Hant,de,es,fr,in,ja,ko,ru,tr,vi}/setup_assistant.xml`（11 个）。

## 五、未执行事项

- 未 `git add` / `commit` / `push`；改动保留在工作区。
- 未构建或打包 APK；`release/` 既有 code47 产物保持原样。
