# 小星星故事机 / Little Star Story Box

小星星故事机是一款面向 3-12 岁儿童和家长的端侧 AI 儿童故事机 App。它基于 Google 开源项目 `google-ai-edge/gallery` 的 Android 源码二次开发，复用原项目的模型 allowlist、模型下载、模型管理、LiteRT-LM / AICore 本地推理、Hugging Face 模型获取和开源许可能力，并把通用 AI Gallery 产品化改造成家长可控的儿童故事生成与朗读工具。

本项目不是 Google 官方儿童产品，不使用 Google、AI Edge Gallery、Gemini、Gemma 等名称作为 App 品牌。原始版权声明和 Apache-2.0 License 保留在仓库中。

## 产品定位

- 本地模型运行，故事生成内容默认不上传云端。
- 支持离线生成睡前故事、动物故事、科普故事、成语故事、英语启蒙故事和情绪安抚故事。
- 家长可以设置年龄、默认语言、故事长度、内容安全等级、禁用词、禁用主题、每日时长、睡前模式、睡前时段、默认语速、自由输入权限、删除权限和模型下载权限。
- 故事、收藏、播放历史、每日使用统计和家长设置保存在本机 Room 数据库中。
- 使用 Android 系统 TextToSpeech 朗读故事，并支持语速、字体、夜间阅读和睡眠定时。
- App 不提供开放式儿童 Chat 入口，孩子不会直接接触无限制大模型。

## 当前功能

- 品牌改造：App 名称、小星星图标、主题色、启动页、`applicationId = com.vincent.littlestarstorybox`。
- 首页：按年龄、收藏、播放次数和睡前模式推荐故事；展示今日剩余收听分钟数；支持一键主题预设进入创作。
- 创作：自动应用家长默认年龄、语言和时长；支持年龄、故事类型、主题、主角、长度、语言、语气和家长允许时的自定义要求；支持睡前预设；睡前时段会自动收敛为更安静、更短的睡前故事；生成前会执行禁用主题、禁用词和儿童安全检查。
- 智能故事生成：复用原 Gallery 本地 LLM 初始化与推理链路，按儿童安全 Prompt 输出结构化故事、摘要、成长点、互动问题、关键词和晚安信息。
- 故事库：本地故事列表、搜索、收藏、删除权限管控、打开播放、按主题/年龄/时长筛选、按最近更新/播放次数/长短排序、TXT 导出、JSON 导出、按已有故事再创作。
- 播放页：故事展示、每日剩余时间提示、每日时长硬限制、TTS 播放/暂停/重新朗读、语速、字体、夜间模式、收藏、可生效的 5/10/15 分钟睡眠定时。
- 模型中心：家长门槛后展示 LLM 模型列表，支持下载、删除、设为默认模型。
- 家长中心：算术题门槛、年龄/语言/长度/安全设置、禁用词、禁用主题、每日时长、睡前模式、睡前时段、默认朗读语速、自由输入/模型下载/删除权限、使用统计、本地数据清理、开源许可和隐私说明。
- 使用统计：记录每日生成数量、播放次数、收听分钟数、收藏数量和收听历史，家长中心展示今日用量进度。
- 儿童安全：Prompt 约束 + 本地关键词过滤 + 输出安全校验。
- 隐私：Firebase Analytics 在本分支中关闭，FCM 注册入口从 Manifest 移除；模型下载仍需要联网。

## 技术架构

- Kotlin + Jetpack Compose + Material 3
- ViewModel + StateFlow + Coroutine
- Hilt 依赖注入
- Room 本地数据库
- WorkManager 模型下载
- 原 Gallery 的 `ModelManagerViewModel`、`DownloadRepository`、`DownloadWorker`
- 原 Gallery 的 `Model.runtimeHelper`、`LlmModelHelper`、LiteRT-LM / AICore 推理抽象
- Android TextToSpeech

新增代码主要位于：

- `Android/src/app/src/main/java/com/google/ai/edge/gallery/storybox/data`
- `Android/src/app/src/main/java/com/google/ai/edge/gallery/storybox/domain`
- `Android/src/app/src/main/java/com/google/ai/edge/gallery/storybox/ui`
- 审计报告：`docs/project-audit.md`

## 构建方式

Android 工程目录：

```bash
cd Android/src
```

本机如果默认 Java 是 26，需要使用 JDK 21 或 JDK 17 构建。例如：

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@21/21.0.11/libexec/openjdk.jdk/Contents/Home
```

本机 Android SDK 路径通过 `Android/src/local.properties` 配置：

```properties
sdk.dir=/Users/vinc/Library/Android/sdk
```

清理和构建：

```bash
./gradlew clean
./gradlew assembleDebug
```

Debug APK 输出：

```text
Android/src/app/build/outputs/apk/debug/app-debug.apk
```

## 模型下载说明

1. 启动 App 后进入“模型”。
2. 通过家长门槛：输入 `8 + 6` 的答案。
3. 选择适合设备的 LLM 模型并下载。
4. 下载完成后可设为默认模型。
5. 回到“创作”页生成故事。

模型下载会访问模型 allowlist 和模型文件地址，可能需要网络。故事生成在已下载的本地模型中运行。

## 测试故事生成

1. 先在模型中心下载至少一个 LLM 模型。
2. 从首页选择一个主题，或进入“创作”。
3. 选择年龄、类型、主题、主角、长度、语言和语气。
4. 点击“开始讲故事”。
5. 生成成功后故事会自动保存到本地故事库，并写入今日生成统计。

没有模型时，创作页会提示：“还没有下载故事模型，请让家长先到模型中心下载一个模型。”

## 测试 TTS

1. 从故事库或创作结果打开故事播放页。
2. 点击“播放”。
3. 如果今日剩余分钟数不足，播放页会阻止播放并提示原因。
4. 可调整语速、字体，或切换夜间模式。
5. 可选择 5/10/15 分钟睡眠定时，到点会停止朗读。
6. 如果系统 TTS 不可用，页面会提示检查系统语音设置。

## 测试家长中心

1. 进入“家长”。
2. 输入 `8 + 6` 的答案 `14`。
3. 修改年龄段、默认语言、默认长度、安全等级、禁用词、禁用主题、每日时长、睡前时段、默认朗读语速、自由输入权限、删除权限等设置。
4. 使用“清除本地故事数据”验证本地数据清理。
5. 打开“开源许可”和“隐私说明”查看合规说明。

## 儿童安全说明

故事生成链路：

1. 输入安全检查。
2. 儿童安全 Prompt 构建。
3. 本地模型推理。
4. 输出安全检查。
5. 结构化解析。
6. 保存到本地数据库。

当前版本使用关键词规则和 Prompt 双重约束，禁止血腥暴力、恐怖惊吓、成人内容、毒品烟酒、自残自杀、仇恨歧视、危险行为指导、隐私索取、绕过家长等内容。

## 隐私说明

- 不要求登录。
- 不收集儿童真实姓名、学校、地址、电话、照片等个人信息。
- 不上传故事内容和孩子输入。
- 本地故事、收藏、设置和历史可以在家长中心清除。
- 模型下载和开源许可列表需要联网。
- 当前版本不包含云同步、账号系统、云端生成或付费系统。

## 开源许可

本项目保留原项目 Apache-2.0 License：

- `LICENSE`
- 原始源码文件中的版权声明
- App 内“开源许可”入口

## Roadmap

- 看图讲故事：复用原 Ask Image 能力，但需要额外儿童图像安全策略。
- 儿童语音识别和跟读模式。
- 本地儿童音色、多角色朗读、背景音乐。
- 故事音频文件导出。
- AI 绘本插图生成。
- 更复杂的本地儿童安全分类模型。
- PIN 码家长门槛。
- 家长远程管理、云同步、账号体系、付费系统。
- 硬件故事机、蓝牙音箱连接。
