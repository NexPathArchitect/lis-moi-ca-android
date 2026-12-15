# Lis-moi ça — 药品标签语音朗读助手

[English](README.md) · [Français](README.fr.md) · [中文](README.zh-CN.md)

**Lis-moi ça** 是一个 Android 应用，帮助视力不佳的老年人和家属读取药品标签。应用通过相机识别标签，提取 DIN/NPN 编号，查询加拿大卫生部 DPD 药品数据库，朗读产品名、成分和剂量，并把识别出的药品和朗读记录保存到本地 Room 数据库。

**团队：** Doris Isabelle Easton · Xuefeng Hu

## 应用能做什么

1. 相机预览对准药品标签。
2. ML Kit 读取标签上的文字。
3. 应用提取 8 位 DIN/NPN 候选编号，并保留出现次数最多的编号。
4. 如果相机无法读取标签，用户可以手动输入编号。
5. Repository 查询加拿大卫生部 DPD API，获取品牌、厂商、活性成分和剂量。
6. 确认屏朗读识别结果。
7. 用户可以把药品和朗读记录保存到本地 Room 数据库。

## 适用人群

- 视力不佳或阅读有困难的老年人。
- 帮助管理用药的家人和照护者。
- 课程演示项目：展示 Android Compose/MVVM 与数据层架构。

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
6. 打开 **Mes médicaments** 查看已保存的药品。

### 测试样例编号

| DIN / NPN | 预期结果 |
|---|---|
| `02354950` | Dexilant / Dexlansoprazole 30 mg |
| `00001783` | Xylocaine，含盐酸利多卡因和肾上腺素 |
| `00321772` | 未知编号：DPD 数据库中未找到产品 |
| `80000000` | NPN 类编号：天然健康产品暂不支持 |

`80000000` 是用来触发 NPN 分支的模拟编号，不是真实的天然健康产品编号。

## 运行要求

- 安装了较新 Kotlin/Compose 环境的 Android Studio。
- JDK 11。
- Android SDK 平台 37。
- 最低支持 Android 8.0（API 26）。
- Android 模拟器或 Android 8.0 以上真机。
- 读取标签需要相机权限。
- 查询加拿大卫生部 DPD 需要联网。

## 如何运行

1. 克隆仓库：

   ```bash
   git clone https://github.com/NexPathArchitect/lis-moi-ca-android.git
   ```

2. 在 Android Studio 中打开项目文件夹。
3. 等待 Gradle 同步完成。
4. 启动模拟器或连接真机。
5. 运行 `app` 配置。

在真机上，应用请求相机权限时请允许。

## 如何测试

### 单元测试

```bash
./gradlew testDebugUnitTest
```

Windows 上：

```powershell
.\gradlew.bat testDebugUnitTest
```

### 编译 debug APK

```bash
./gradlew assembleDebug
```

debug APK 生成在 `app/build/outputs/apk/debug/`。

### 仪器化测试 APK

```bash
./gradlew assembleDebugAndroidTest
```

## 技术栈

- Kotlin 2.2.10
- Jetpack Compose 和 Material 3
- Navigation Compose
- CameraX
- ML Kit 文字识别
- Text-to-Speech 语音合成
- Retrofit 和 OkHttp
- kotlinx.serialization
- Room
- Flow / StateFlow
- 加拿大卫生部 DPD API

## 项目架构

```text
UI（Compose 屏幕）
  → ViewModel
  → Repository
  → Remote：Retrofit + 加拿大卫生部 DPD API
  → Local：Room 数据库
```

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

- 主演示链路可用：输入 DIN → 查询 DPD → 识别产品 → 语音朗读 → 保存药品和朗读记录。
- 完整离线缓存回退尚未完成；DPD 查询需要联网。
- NPN 编号会被拦截并提示暂不支持；天然健康产品数据库尚未接入。
- 历史记录屏仍是占位屏。
- 服药提醒、双剂量警告、收藏、筛选和条码扫描属于后续改进。
- 药品列表卡片目前只显示品牌名；成分/剂量副标题还需要打磨。
- 超时处理由 JVM 单元测试覆盖；冒烟测试中尚未在真机复现超时场景。

## 隐私和公开数据

- DPD 数据来自加拿大卫生部公开药品数据库。
- 应用不保存任何私人患者信息。
- 演示用 DIN 是课程测试使用的公开产品编号。
