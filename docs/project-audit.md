# 小星星故事机项目审计报告

审计对象：Google 开源项目 `google-ai-edge/gallery`，当前源码快照来自 `88c25bf66d26340b238c3629af12e92b077f2d41`。

## 1. 当前项目主要模块

- 根目录包含 `LICENSE`、`README.md`、`model_allowlist.json`、`model_allowlists/`、`skills/`、`mcp/`，Android 工程位于 `Android/src`。
- Android 工程是单模块应用，入口模块为 `Android/src/app`，Gradle 根在 `Android/src/settings.gradle.kts`，应用配置在 `Android/src/app/build.gradle.kts`。
- 主要 Kotlin 包为 `com.google.ai.edge.gallery`：
  - `MainActivity.kt`：安装 SplashScreen、加载模型 allowlist、设置 Compose 内容。
  - `GalleryApp.kt` / `ui/navigation/GalleryNavGraph.kt`：原 Gallery 导航入口。
  - `ui/home/`：原 Gallery 首页、设置弹窗、促销页。
  - `ui/modelmanager/`：模型中心、全局模型管理、模型导入、下载/删除/初始化 UI。
  - `data/`：模型、任务、配置、allowlist 解析、下载仓库、DataStore 仓库。
  - `runtime/`：`LlmModelHelper` 抽象、`runtimeHelper` 分发、AICore/LiteRT-LM 初始化与推理入口。
  - `ui/llmchat/`：AI Chat 任务和多轮流式生成逻辑。
  - `ui/llmsingleturn/`：Prompt Lab / Ask Image / Ask Audio 类单轮任务逻辑。
  - `customtasks/agentchat/`：Agent Skills、MCP、技能管理。
  - `customtasks/tinygarden/`、`customtasks/mobileactions/`、`customtasks/examplecustomtask/`：示例和实验任务。
  - `notifications/`、`worker/`：通知、后台下载 WorkManager。

## 2. 模型下载与模型管理代码位置

- 模型 allowlist：根目录 `model_allowlist.json`、`model_allowlists/*.json`，App 内加载文件名为 `model_allowlist.json`。
- allowlist 解析：`Android/src/app/src/main/java/com/google/ai/edge/gallery/data/ModelAllowlist.kt`。
- 模型数据结构：`Android/src/app/src/main/java/com/google/ai/edge/gallery/data/Model.kt`。
- 下载仓库：`Android/src/app/src/main/java/com/google/ai/edge/gallery/data/DownloadRepository.kt`。
- 后台下载 Worker：`Android/src/app/src/main/java/com/google/ai/edge/gallery/worker/DownloadWorker.kt`。
- 模型 UI 和状态：`Android/src/app/src/main/java/com/google/ai/edge/gallery/ui/modelmanager/ModelManagerViewModel.kt`、`GlobalModelManager.kt`、`ModelManager.kt`、`ModelList.kt`。

## 3. 本地推理相关代码位置

- 统一推理接口：`Android/src/app/src/main/java/com/google/ai/edge/gallery/runtime/LlmModelHelper.kt`。
- Runtime 分发：`Android/src/app/src/main/java/com/google/ai/edge/gallery/runtime/ModelHelperExt.kt`。
- LiteRT-LM 聊天运行：`Android/src/app/src/main/java/com/google/ai/edge/gallery/ui/llmchat/LlmChatModelHelper.kt`。
- AICore 运行：`Android/src/app/src/main/java/com/google/ai/edge/gallery/runtime/aicore/AICoreModelHelper.kt`。
- 单轮推理调用样例：`Android/src/app/src/main/java/com/google/ai/edge/gallery/ui/llmsingleturn/LlmSingleTurnViewModel.kt`。

## 4. Chat、Prompt Lab、Ask Image、Audio Scribe、Agent Skills

- AI Chat：`ui/llmchat/`，包含 `LlmChatTaskModule.kt`、`LlmChatViewModel.kt`、`LlmChatScreen.kt`。
- Prompt Lab：`ui/llmsingleturn/`，使用 `PromptTemplateConfigs.kt` 和 `LlmSingleTurnViewModel.kt`。
- Ask Image：原项目通过 `BuiltInTaskId.LLM_ASK_IMAGE`、`model.llmSupportImage`、`LlmSingleTurnViewModel` 和通用 Chat/输入组件实现。
- Ask Audio / Audio Scribe：原项目通过 `BuiltInTaskId.LLM_ASK_AUDIO`、`model.llmSupportAudio`、音频输入组件和 `audioClips` 推理参数实现。
- Agent Skills：`customtasks/agentchat/` 与 `assets/skills/`，包含本地技能、MCP 管理、权限弹窗、技能测试等能力。

## 5. 可以直接复用的能力

- 模型 allowlist 加载、模型下载、取消下载、删除本地模型、导入本地模型。
- 模型状态判断：未下载、下载中、已下载、初始化中、已初始化。
- LiteRT-LM / AICore 本地推理抽象和 `model.runtimeHelper.runInference` 流式输出。
- WorkManager 下载、Hugging Face 授权入口、本地模型路径管理。
- Compose、Material 3、Hilt、DataStore、StateFlow、Coroutine 架构基础。
- 开源许可展示插件 `play-services-oss-licenses`。

## 6. 需要删除或隐藏的 Demo 能力

- 原 Gallery 首页、通用任务入口、Benchmark 入口、Promo 页、Notifications 入口。
- Prompt Lab、AI Chat、Ask Image、Ask Audio、Agent Chat 等不应直接暴露给儿童的开放式入口。
- Mobile Actions、Tiny Garden、Example Custom Task 等 Demo/实验任务。
- Benchmark 可保留在代码中，但不在儿童故事机主 UI 中展示，后续只放入家长高级设置。

## 7. 需要新增的儿童故事机模块

- `storybox/data`：Room 数据库、故事、家长设置、播放历史、每日使用数据。
- `storybox/domain`：故事 Prompt、儿童安全过滤、AI 服务、生成/保存/查询用例、Android TTS 管理。
- `storybox/ui`：首页、故事库、创作、播放、模型中心、家长中心和复用组件。
- 新主入口 `StoryBoxApp`，以底部导航替代原 Gallery 任务导航。

## 8. 模型中心如何复用

- 继续使用 `ModelManagerViewModel.loadModelAllowlist()` 加载官方 allowlist。
- 使用 `ModelManagerViewModel.getAllModels()` / `getAllDownloadedModels()` 构建家长可理解的模型卡片。
- 使用 `downloadModel(null, model)`、`cancelDownloadModel(model)`、`deleteModel(model)` 复用下载和删除能力。
- 在故事创作页只检查已下载模型；无模型时提示家长进入模型中心下载。

## 9. 推理接口如何复用

- 故事生成服务在 `StoryAiService` 中包装原 `Model.runtimeHelper`。
- 调用链为：输入安全检查 -> `StoryPrompts` 构建 Prompt -> 初始化/复用已下载模型 -> `runInference` 流式收集文本 -> 输出安全检查 -> 结构化解析 -> Room 保存。
- 不把 Prompt、模型调用或数据库逻辑写入 Composable。

## 10. 品牌替换位置

- `Android/src/app/build.gradle.kts`：`applicationId`。
- `Android/src/app/src/main/AndroidManifest.xml`：App label、deep link scheme、图标、主题。
- `Android/src/app/src/main/res/values/strings.xml`：`app_name` 和相关品牌文本。
- `Android/src/app/src/main/res/values/themes.xml`：启动页背景和 splash icon。
- `Android/src/app/src/main/java/com/google/ai/edge/gallery/ui/theme/Color.kt`、`Theme.kt`：主色、背景、Material 主题。
- README：产品定位、二次开发说明、隐私、儿童安全、Roadmap。

## 11. 构建入口和运行方式

- Android Gradle 根目录：`Android/src`。
- 清理：`cd Android/src && ./gradlew clean`。
- 构建 debug 包：`cd Android/src && ./gradlew assembleDebug`。
- 生成 APK：`Android/src/app/build/outputs/apk/debug/app-debug.apk`。

