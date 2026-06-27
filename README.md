# 手机数据修复精灵

手机数据修复精灵是一款基于 Android 原生 Java 开发的文件扫描与数据恢复类应用。项目通过扫描设备外部存储中的图片、音频、视频和文档文件，提供分类筛选、预览、恢复导出、订单支付、客服咨询、案例展示等功能。

## 项目概览

- 应用名称：手机数据修复精灵
- 应用包名：`com.file.app`
- 当前版本：`2.3`
- VersionCode：`23`
- 开发语言：Java
- 构建系统：Gradle
- Android Gradle Plugin：`7.3.1`
- Gradle Wrapper：`7.4`
- 最低系统版本：Android 4.4，`minSdk 19`
- 目标系统版本：Android 12，`targetSdk 31`
- 编译 SDK：`compileSdk 32`

## 核心功能

- 图片恢复：扫描常见图片、缓存图片、社交应用图片和相册文件，支持按来源、大小、时间筛选。
- 音频恢复：扫描 `mp3`、`wav`、`ogg`、`amr`、`wma` 等音频文件，支持音频时长展示。
- 视频恢复：扫描 `mp4`、`avi`、`3gp`、`wmv`、`m4v` 等视频文件，支持视频恢复与预览。
- 文档恢复：扫描 `doc`、`docx`、`xls`、`xlsx`、`ppt`、`pptx`、`pdf`、`txt`、`zip`、`rar` 等文件。
- 文件导出：将扫描结果复制到应用恢复目录，并刷新系统媒体库。
- 文件预览：集成腾讯 X5/TBS SDK，用于 Office、PDF、网页等内容查看。
- 支付能力：集成支付宝 SDK，支持订单创建、订单支付和支付状态查询。
- 用户与订单：支持用户注册、用户信息获取、订单列表、会员列表和问题反馈。
- 客服与案例：提供客服咨询、帮助案例、常见问题和恢复引导页面。
- 渠道打包：内置多个产品渠道，可按渠道生成不同 APK 文件名。

## 技术栈

- AndroidX AppCompat
- Material Components
- ConstraintLayout
- Lifecycle ViewModel / LiveData
- Navigation
- MultiDex
- Glide
- LiveEventBus
- 腾讯 TBS SDK
- 支付宝 SDK
- 友盟统计与 APM
- xUtils 本地模块
- NiceSpinner 本地模块
- 自定义权限库 `library` 模块

## 项目结构

```text
FileRecovery/
├── app/                  # 主应用模块
│   ├── libs/             # 本地 AAR/JAR 依赖
│   └── src/main/
│       ├── java/com/file/app/
│       │   ├── config/   # 全局配置、接口地址、应用常量
│       │   ├── db/       # 本地数据库相关代码
│       │   ├── event/    # 事件与状态模型
│       │   ├── model/    # 用户、订单、配置、支付等数据模型
│       │   ├── tools/    # 文件扫描、文件工具、通用工具
│       │   ├── ui/       # Activity 与页面逻辑
│       │   ├── uibase/   # 基础 Activity、Fragment、Adapter
│       │   └── widget/   # 自定义控件与弹窗
│       └── res/          # 布局、图片、颜色、主题等资源
├── library/              # 权限申请辅助库
├── nicespinner/          # 下拉选择控件库
├── xutils/               # 本地 xUtils 相关功能模块
├── gradle/wrapper/       # Gradle Wrapper 配置
├── build.gradle          # 根项目 Gradle 配置
├── settings.gradle       # 模块声明与仓库配置
└── gradle.properties     # Gradle 与 AndroidX 配置
```

## 环境要求

- Android Studio Arctic Fox 或更高版本，推荐使用新版 Android Studio。
- JDK 8 或兼容 Android Gradle Plugin 7.3.1 的 JDK。
- Android SDK Platform 32。
- Gradle 使用项目自带 Wrapper，无需单独安装。
- 真机或模拟器需要授予存储相关权限，文件扫描功能建议使用真机验证。

## 快速开始

1. 克隆或下载项目：

```bash
git clone <your-repository-url>
cd FileRecovery
```

2. 使用 Android Studio 打开项目根目录。

3. 等待 Gradle 同步完成。

4. 连接 Android 设备或启动模拟器。

5. 运行默认 Debug 包：

```bash
./gradlew :app:assembleDebug
```

Windows 环境可使用：

```powershell
.\gradlew.bat :app:assembleDebug
```

6. 安装 APK：

```bash
adb install app/build/outputs/apk/channel1/debug/*.apk
```

实际 APK 路径会根据渠道和构建类型变化，请以 `app/build/outputs/apk/` 目录下生成结果为准。

## 渠道打包

项目在 `app/build.gradle` 中配置了多个渠道：

- `channel1`
- `channel2`
- `channel3`
- `channel4`
- `channel5`
- `channel6`
- `channel7`
- `channel888`
- `channel999`
- `channel1000`

构建指定渠道 Debug 包：

```powershell
.\gradlew.bat :app:assembleChannel1Debug
```

构建指定渠道 Release 包：

```powershell
.\gradlew.bat :app:assembleChannel1Release
```

构建全部 Release 渠道包：

```powershell
.\gradlew.bat clean :app:assembleRelease
```

生成的 APK 文件名格式为：

```text
手机数据修复精灵_<versionName>_<channelName>.apk
```

## 权限说明

应用需要以下权限以支持网络请求、设备识别、文件扫描和文件恢复：

- `INTERNET`：访问服务端接口、订单和配置数据。
- `ACCESS_NETWORK_STATE`：判断当前网络状态。
- `ACCESS_WIFI_STATE`：读取 Wi-Fi 状态。
- `READ_PHONE_STATE`：用于设备信息或统计相关逻辑。
- `READ_EXTERNAL_STORAGE`：读取设备外部存储文件。
- `WRITE_EXTERNAL_STORAGE`：导出或保存恢复文件。
- `MOUNT_UNMOUNT_FILESYSTEMS`：历史兼容权限，普通应用通常无法直接使用。

Android 10 及以上设备使用了 `requestLegacyExternalStorage=true` 以兼容传统外部存储访问方式。Android 11 及以上系统对存储权限有更严格限制，发布前建议根据目标市场要求适配分区存储或媒体访问权限。

## 主要配置

核心配置位于：

```text
app/src/main/java/com/file/app/config/Configs.java
```

常见配置项：

- `APP_NAME`：应用名称与恢复文件保存目录名称。
- `UM_KEY`：友盟 App Key。
- `HTTP_URL`：服务端接口根地址。
- `HTTP_REGISTER`：设备注册接口。
- `HTTP_GETUSERINFO`：用户信息接口。
- `HTTP_CREATEORDER`：创建订单接口。
- `HTTP_PAYORDER`：支付订单接口。
- `HTTP_CHECKPAYSTATUS`：支付状态查询接口。
- `HTTP_ORDERLIST`：订单列表接口。
- `HTTP_MEMBERLIST`：会员套餐接口。

## 文件扫描逻辑

文件扫描逻辑位于：

```text
app/src/main/java/com/file/app/tools/FileScanTask.java
```

扫描类型：

- `FILE_PICTURE`：图片文件。
- `FILE_MUSIC`：音频文件。
- `FILE_VEDIO`：视频文件。
- `FILE_OFFIECE`：文档与压缩文件。

扫描状态：

- `STATE_RUN`：扫描中。
- `STATE_PAUSED`：扫描暂停。
- `STATE_CANCELED`：扫描取消。
- `STATE_PAID`：支付或订购流程中。

扫描结果通过 `FileScanListener` 回调给页面层，用于更新进度、展示文件列表和处理扫描完成状态。

## 恢复文件目录

恢复文件默认保存到外部存储目录下的应用目录：

```text
/sdcard/手机数据修复精灵/<分类目录>/
```

目录由 `Configs.getFileRoot(String dir)` 创建。如果目录不存在，应用会自动创建。

## Release 与签名

Release 构建配置位于 `app/build.gradle`：

```groovy
signingConfigs {
    release {
        storeFile file('../filerecovery')
        storePassword '123456'
        keyAlias = 'filerecovery'
        keyPassword '123456'
    }
}
```

当前 Release 构建中签名配置未启用：

```groovy
// signingConfig signingConfigs.release
```

发布正式版本前建议：

- 使用自己的正式签名文件。
- 不要将真实签名文件、签名密码或敏感密钥提交到公开仓库。
- 通过 `gradle.properties`、环境变量或 CI/CD Secret 管理敏感信息。
- 检查服务端接口、友盟 Key、支付配置是否对应生产环境。

## 混淆配置

混淆规则位于：

```text
app/proguard-rules.pro
```

当前 Release 构建启用了 `minifyEnabled true`，并保留了以下主要内容：

- Activity、Application、Service、Receiver、Provider。
- AndroidX 与 Material 相关类。
- 应用 UI 与自定义 Widget。
- 友盟 SDK。
- 腾讯 TBS SDK。
- xUtils 注解与相关类。
- Glide 模块。
- 支付宝 SDK。
- Parcelable、Serializable 相关类。

## 常用命令

清理构建缓存：

```powershell
.\gradlew.bat clean
```

构建 Debug 包：

```powershell
.\gradlew.bat :app:assembleDebug
```

构建 Release 包：

```powershell
.\gradlew.bat :app:assembleRelease
```

查看所有 Gradle 任务：

```powershell
.\gradlew.bat tasks
```

## 开发注意事项

- 项目依赖 `jcenter()`，部分旧依赖未来可能不可用，建议逐步迁移到 `google()`、`mavenCentral()` 或可靠镜像源。
- 代码中存在支付、统计、服务端接口和签名相关配置，公开仓库发布前请完成敏感信息清理。
- 外部存储扫描在 Android 高版本上受系统策略限制，建议重点测试 Android 10、Android 11、Android 12 及以上设备。
- 支付流程依赖服务端订单接口和支付宝 SDK，调试前请确认接口、订单状态和回调逻辑可用。
- Office/PDF 预览依赖腾讯 TBS SDK，部分设备首次加载可能需要初始化内核。
- 文件扫描涉及大量 I/O 操作，建议在真机上验证性能、权限申请和异常文件处理。

## 贡献指南

1. Fork 本仓库。
2. 创建功能分支：

```bash
git checkout -b feature/your-feature
```

3. 提交变更：

```bash
git commit -m "feat: add your feature"
```

4. 推送分支：

```bash
git push origin feature/your-feature
```

5. 创建 Pull Request。

## 许可证

本项目当前未声明开源许可证。如需公开发布或二次分发，请先补充许可证文件，并确认第三方 SDK、图片资源、AAR/JAR 包和服务端接口的授权范围。
