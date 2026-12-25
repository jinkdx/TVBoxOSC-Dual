# 修改说明（MODIFICATIONS）

本仓库为第三方修改版，**非官方发布**。

## 来源

- 上游项目：`j4Uq/TVBoxOSC`（https://github.com/j4Uq/TVBoxOSC）
- 基线版本：release `20261111-1518`
- 许可证：GNU Affero General Public License v3（见根目录 `LICENSE`），本衍生作品继续以 AGPL-3.0 授权
- 原版权声明与各源文件版权头均予保留

## 本仓库包含的两个版本（同一 Gradle 工程，按 flavor 区分）

| Flavor | applicationId | 说明 |
|---|---|---|
| `java` | `com.github.tvbox.osc.jun` | TV 横屏版，与官方发布版一致 |
| `phone` | `com.github.tvbox.osc.jun.phone` | 手机竖屏版，在官方源码基础上修改 |

## 主要修改内容（2026-12）

### 新增 phone flavor
- `app/build.gradle`、`AndroidManifest.xml`：新增 `phone` flavor，方向占位符 `portrait`，AutoSize 设计宽度 360dp，`applicationIdSuffix ".phone"`。
- `PhoneConfig`、`App`：手机模式开关。
- `phone/res/`：手机竖屏专用布局与尺寸资源（首页、详情、搜索、设置、直播、弹窗等）。
- `BaseActivity`：手机竖屏保持系统状态栏常显。

### 手机竖屏界面
- 设置页卡片式单列布局、可正常填写配置地址；弹窗宽度统一为屏幕短边 92%，不再显示为窄条。
- 首页推荐点击与空源提示；聚合搜索页顶部横向源筛选 + 3 列结果。
- 播放页关闭重力自动横竖屏切换，保留全屏重力 180° 翻转，由按钮手动切换；退出全屏回到竖屏。

### 直播页
- 默认竖屏启动，提供「横屏 / 竖屏」切换按钮（左上角；横屏时随控制栏自动隐藏，点击画面重新出现）。
- 竖屏 / 横屏两套直播布局，频道分组、频道列表、节目单、设置面板改为合适的 dp/sp 尺寸。

### 接口管理（纯手动，不内置任何源）
- 新增「接口管理 / 添加采集接口」弹窗，可手动粘贴采集接口（如 `api.php/provide/vod`）或 TVBox 配置地址，附示例接口一键填入，已保存接口可切换 / 删除。
- `ApiConfig.wrapCmsApiIfNeeded`：识别 CMS 采集接口并包装为 `type=1` 站点。

### 签名
- 保留上游官方签名密钥 `app/TVBoxOSC.jks` 与 `gradle.properties` 中的签名配置，以便复现与发布 APK 一致的签名。

## 免责声明

TVBox 是播放器客户端，本身不含任何影视内容。请自行添加具有合法授权的视频接口，并遵守当地法律法规。
