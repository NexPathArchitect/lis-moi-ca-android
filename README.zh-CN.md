<div align="center">

# Lis-moi ça

**面向药品标签的语音优先 Android 朗读助手。**
把相机对准标签，听产品名、成分和剂量，并在本地留存朗读记录。

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-2.12-295000?logo=square&logoColor=white)
![ML Kit](https://img.shields.io/badge/ML%20Kit-OCR-4285F4)

[English](README.md) · [Français](README.fr.md) · [中文](README.zh-CN.md)

</div>

---

## 痛点

药品标签字小、信息密，还常常绕在圆瓶上：品牌名、活性成分、剂量和注意事项分布在不同面上，老年人和视力不佳者很难读清；照护者也不一定在身边帮忙辨认。

## 解决方案

Lis-moi ça 用相机读取标签，通过加拿大卫生部 DPD 数据库识别产品，语音播报结果，并把药品和朗读记录保存在本地。

| | 功能 | 说明 |
|---|---|---|
| 📷 | **相机读标签** | CameraX 预览 + ML Kit 文字识别；暗光自动开灯，全程语音引导。 |
| 🔢 | **编号投票** | 提取 8 位 DIN/NPN 候选编号，保留在 3 张图上读得一致的编号。 |
| ⌨️ | **手动输入** | 相机读不到时，可手动输入 8 位编号。 |
| 💊 | **DPD 查询** | Repository 查询加拿大卫生部 DPD API，获取品牌、厂商、活性成分和剂量。 |
| 🔊 | **语音朗读** | TTS（fr-CA）播报产品名、成分和剂量。 |
| 🗂️ | **已存药品** | 识别出的药品和朗读记录存入 Room，同一产品不会重复建卡。 |
| 🕘 | **朗读历史** | 已保存记录按最新在前排列；点卡片可重新朗读。 |
| ♿ | **无障碍** | Material 3 大字号、适合 TalkBack 的法语标签；TalkBack 开启时暂停语音引导。 |

## 预览

| 主页 | 手动输入 | 朗读结果 |
|---|---|---|
| ![主页](docs/screenshots/home.png) | ![手动输入](docs/screenshots/manual-entry.png) | ![朗读结果](docs/screenshots/result-reading.png) |

| 已存药品 | 朗读历史 |
|---|---|
| ![已存药品](docs/screenshots/medicaments.png) | ![朗读历史](docs/screenshots/historique.png) |

## 适用人群

- 视力不佳或阅读有困难的老年人。
- 帮助管理用药的家人和照护者。
- 课程演示项目：展示 Android Compose/MVVM 与清晰的数据层架构。

## 演示流程

```text
相机 / 手动输入 DIN
→ 查询加拿大卫生部 DPD API
→ 返回产品、成分和剂量
→ TTS 朗读结果
→ 在 Room 中保存药品和朗读记录
```

### 应用内快速操作

1. 打开应用，选择 **Lire**。
2. 应用请求相机权限时请允许。
3. 把相机对准药品标签；如果相机读不到，选择 **Taper le numéro** 手动输入 DIN。
4. 在确认屏核对产品名、成分和剂量。
5. 选择 **Oui, l'enregistrer** 保存药品和朗读记录。
6. 打开 **Mes médicaments** 查看已存药品，或 **Historique** 重听某条朗读。

### 测试样例编号

| DIN / NPN | 预期结果 |
|---|---|
| `02354950` | Dexilant / Dexlansoprazole 30 mg |
| `00001783` | Xylocaine，含盐酸利多卡因和肾上腺素 |
| `00321772` | 未知编号：DPD 数据库中未找到产品 |
| `80000000` | NPN 类编号：天然健康产品暂不支持 |

`80000000` 是用来触发 NPN 分支的模拟编号，不是真实的天然健康产品编号。

## 技术栈

版本取自 `gradle/libs.versions.toml` 与 `app/build.gradle.kts`。

| 组件 | 版本 | 用途 |
|---|---|---|
| **构建与语言** | | |
| AGP | 9.4.1 | Android 构建插件 |
| Kotlin | 2.2.10 | 应用语言；协程处理异步 |
| KSP | 2.2.10-2.0.2 | Room 注解处理 |
| JDK | 11 | source/target 兼容 Java 11 |
| **UI 与导航** | | |
| Compose BOM · Material 3 | 2026.02.01 | 声明式 UI；Material 3 由 BOM 对齐 |
| Navigation Compose | 2.10.2 | 屏幕导航 |
| Lifecycle | 2.11.0 | runtime / viewmodel / runtime-compose / viewmodel-compose |
| Activity Compose | 1.13.0 | `ComponentActivity` 接入 Compose |
| core-ktx | 1.19.1 | Android KTX 扩展 |
| **相机与 OCR** | | |
| CameraX | 1.7.0 | camera2 / lifecycle / view 预览与图像分析 |
| ML Kit 文字识别 | 16.0.1 | 标签文字识别 |
| **网络 / 序列化 / 本地** | | |
| Retrofit | 2.12.0 | DPD API HTTP 客户端 |
| retrofit2-kotlinx-serialization-converter | 1.0.0 | Retrofit ↔ kotlinx.serialization |
| OkHttp | 4.12.0 | 底层客户端、请求超时 |
| kotlinx-serialization-json | 1.11.0 | JSON 反序列化 |
| Room | 2.8.5 | runtime / ktx / compiler |
| **测试** | | |
| JUnit | 4.13.2 | JVM 单元测试 |
| androidx.test.ext junit | 1.3.0 | 仪器化测试 |
| Espresso | 3.7.0 | UI 测试 |
| kotlinx-coroutines-test | 1.9.0 | 协程测试调度器 |

应用配置：`applicationId = com.lismoica`，`versionName 1.0`，`minSdk 26`，`targetSdk` / `compileSdk 37`。

其他内置项（无外部版本依赖）：Android 内置 `TextToSpeech` 语音朗读、Kotlin Flow / StateFlow 响应式状态、加拿大卫生部 DPD 公开 API 作为数据源。

## 如何运行

### 运行要求

- 安装了较新 Kotlin/Compose 环境的 Android Studio。
- JDK 11。
- Android SDK 平台 37。
- 最低支持 Android 8.0（API 26）。
- Android 模拟器或 Android 8.0 以上真机。
- 读取标签需要相机权限。
- 查询加拿大卫生部 DPD 需要联网。

### 如何运行

1. 克隆仓库：

   ```bash
   git clone https://github.com/NexPathArchitect/lis-moi-ca-android.git
   ```

2. 在 Android Studio 中打开项目文件夹。
3. 等待 Gradle 同步完成。
4. 启动模拟器或连接真机。
5. 运行 `app` 配置。

在真机上，应用请求相机权限时请允许。

### 数据与部署

- 应用数据保存在设备本地的 Room SQLite 数据库（`lismoica.db`）；无外部数据库服务器，使用应用无需账号或密码。
- 首次启动时创建数据库，并写入四个默认分类：Médicament、Courrier、Menu、Autre。
- 加拿大卫生部 DPD 查询走公开 API，无需 API 密钥；唯一需要的网络访问就是这次 DPD 查询。
- release 构建对 `androidx.**`、`kotlin.**`、`kotlinx.**` 包启用优化。

### 如何测试

**单元测试**

```bash
./gradlew testDebugUnitTest
```

Windows 上：

```powershell
.\gradlew.bat testDebugUnitTest
```

**编译 debug APK**

```bash
./gradlew assembleDebug
```

debug APK 生成在 `app/build/outputs/apk/debug/`。

**仪器化测试 APK**

```bash
./gradlew assembleDebugAndroidTest
```

### 排障

- **Gradle 同步失败或依赖无法解析**：检查 JDK 11、Android SDK 37 平台和联网下载依赖，然后等待同步完成。
- **单元测试跑不起来**：Windows 下用 `.\gradlew.bat testDebugUnitTest`。单元测试中 Room 和 API 层由内存替身替换，无需真机。
- **「未找到产品」**：DIN 格式有效，但 DPD 数据库无匹配；请对照标签核对编号。
- **离线、无缓存**：设备无网络，且该药品没有保存的参考记录；联网后重试。
- **网络超时或错误**：DPD 请求超时（10 秒）或返回 HTTP 错误；检查连接后选择「重试」。
- **相机打不开或权限被拒**：在系统设置里检查相机权限；若已拒绝两次，Android 不再弹框，请从应用内按钮进入设置。

## 项目架构

```text
UI（Compose 屏幕）
  → ViewModel
  → Repository
  → Remote：Retrofit + 加拿大卫生部 DPD API
  → Local：Room 数据库
```

依赖方向单向：界面调用 ViewModel，ViewModel 调用 Repository，Repository 再调用 Remote（Retrofit）或 Local（Room）层；下层不反向调用界面或 ViewModel。

Repository 负责把网络和 Room 错误转换成清楚的 UI 状态，避免原始异常直接抛给界面。

## 仓库结构

```text
app/
  src/main/java/com/lismoica/
    camera/       CameraX 预览和 ML Kit 标签分析
    lecture/      DIN/NPN 提取、编号投票、语音文本准备
    voix/         Text-to-Speech 朗读器
    model/        共用 DIN/NPN 类型和文本规范化
    data/remote/  Retrofit DTO 和加拿大卫生部 API 客户端
    data/local/   Room 实体、DAO 和数据库
    data/repository/ Repository、DPD 映射和标签匹配
    ui/           Compose 屏幕、导航和主题
docs/
  项目提案、可行性说明、工作计划、UML 图、线框图和测试报告
```

## 文档

| 文件 | 说明 |
|---|---|
| [`docs/proposition-lis-moi-ca.md`](docs/proposition-lis-moi-ca.md) | 项目提案：目标、目标用户和技术。 |
| [`docs/resume-faisabilite-lis-moi-ca.md`](docs/resume-faisabilite-lis-moi-ca.md) | 可行性摘要：结论、v1 范围、风险和六周计划。 |
| [`docs/plan-travail-s1-s3-lis-moi-ca.md`](docs/plan-travail-s1-s3-lis-moi-ca.md) | 工作计划：分工、层间契约、GitHub 规则、测试策略和时间安排。 |
| [`docs/contrat.md`](docs/contrat.md) | 命名、包名、屏幕和数据层契约。 |
| [`docs/uml/architecture.md`](docs/uml/architecture.md) | 分层/MVVM 架构概览。 |
| [`docs/uml/er-diagram.md`](docs/uml/er-diagram.md) | Room 表、删除约束和索引。 |
| [`docs/uml/classes-xuefeng.md`](docs/uml/classes-xuefeng.md) | 类图：数据层和 Mes médicaments 屏幕。 |
| [`docs/uml/classes-isabelle.md`](docs/uml/classes-isabelle.md) | 类图：屏幕、相机、朗读和语音。 |
| [`docs/maquettes/wireframes.md`](docs/maquettes/wireframes.md) | 五个屏幕的线框图。 |
| [`docs/rapport-faisabilite-lis-moi-ca.md`](docs/rapport-faisabilite-lis-moi-ca.md) | 可行性报告：ML Kit、DPD API、隐私、语音合成、挑战和解决方案。 |
| [`docs/rapport-test-preliminaire-lis-moi-ca.md`](docs/rapport-test-preliminaire-lis-moi-ca.md) | 初步测试报告：标签读取、API 查询、设计约束和计划措施。 |

## 当前状态和已知限制

- 主演示链路可用：输入 DIN → 查询 DPD → 识别产品 → 语音朗读 → 保存药品和朗读记录。「Pris」按钮登记一次服药；若同一药品在同一时段（上午 / 晚上）已服过，应用会发出提醒。
- 历史屏列出已保存记录，点按可重听。
- 完整离线缓存回退尚未完成；DPD 查询需要联网。
- NPN 编号会被拦截并提示暂不支持；天然健康产品数据库尚未接入。
- 药品列表卡片目前只显示品牌名；成分/剂量副标题还需要打磨。
- 超时处理由 JVM 单元测试覆盖；冒烟测试中尚未在真机复现超时场景。

## 后续改进

- 定时服药提醒。
- 收藏、筛选和条码扫描。
- 接入天然健康产品（NPN）数据库。
- 完整离线缓存回退。
- 打磨药品列表的成分/剂量副标题。

## 隐私和公开数据

- DPD 数据来自加拿大卫生部公开药品数据库。
- 应用不保存任何私人患者信息。
- 演示用 DIN 是课程测试使用的公开产品编号。

## 团队

**420-DA4 — 移动应用编程** 课程期末项目（Collège LaSalle），2026 年 12 月。

**团队：** Isabelle — @IsadoraEaston · Xuefeng — @NexPathArchitect

<https://github.com/NexPathArchitect/lis-moi-ca-android>
