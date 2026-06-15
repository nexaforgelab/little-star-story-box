package com.google.ai.edge.gallery.storybox.domain.service

import android.content.Context
import com.google.ai.edge.gallery.data.BuiltInTaskId
import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.data.ModelDownloadStatusType
import com.google.ai.edge.gallery.runtime.runtimeHelper
import com.google.ai.edge.gallery.storybox.data.model.GeneratedStory
import com.google.ai.edge.gallery.storybox.data.model.StoryGenerationRequest
import com.google.ai.edge.gallery.storybox.data.model.StoryType
import com.google.ai.edge.gallery.storybox.domain.prompt.ChildSafetyPrompts
import com.google.ai.edge.gallery.storybox.domain.prompt.StoryPrompts
import com.google.ai.edge.gallery.storybox.domain.safety.ChildSafetyFilter
import com.google.ai.edge.gallery.ui.modelmanager.ModelManagerViewModel
import com.google.ai.edge.litertlm.Contents
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

interface StoryAiService {
  suspend fun generateStory(request: StoryGenerationRequest): Result<GeneratedStory>

  suspend fun regenerateStory(storyId: String, instruction: String): Result<GeneratedStory>

  suspend fun generateBedtimeStory(request: StoryGenerationRequest): Result<GeneratedStory>

  suspend fun generateScienceStory(request: StoryGenerationRequest): Result<GeneratedStory>

  suspend fun generateEnglishStory(request: StoryGenerationRequest): Result<GeneratedStory>

  suspend fun generateParentChildQuestions(story: String): Result<List<String>>
}

interface GalleryStoryAiService : StoryAiService {
  suspend fun generateStory(
    request: StoryGenerationRequest,
    modelManagerViewModel: ModelManagerViewModel,
    model: Model?,
  ): Result<GeneratedStory>
}

@Singleton
class DefaultStoryAiService
@Inject
constructor(@ApplicationContext private val context: Context) : GalleryStoryAiService {
  override suspend fun generateStory(request: StoryGenerationRequest): Result<GeneratedStory> =
    Result.success(StoryPrompts.fallbackStory(request))

  override suspend fun regenerateStory(storyId: String, instruction: String): Result<GeneratedStory> =
    Result.failure(IllegalStateException("重新生成需要先打开原故事。"))

  override suspend fun generateBedtimeStory(request: StoryGenerationRequest): Result<GeneratedStory> =
    generateStory(request.copy(storyType = StoryType.BEDTIME))

  override suspend fun generateScienceStory(request: StoryGenerationRequest): Result<GeneratedStory> =
    generateStory(request.copy(storyType = StoryType.SCIENCE))

  override suspend fun generateEnglishStory(request: StoryGenerationRequest): Result<GeneratedStory> =
    generateStory(request.copy(storyType = StoryType.ENGLISH))

  override suspend fun generateParentChildQuestions(story: String): Result<List<String>> =
    Result.success(listOf("你最喜欢故事里的哪一段？", "这个故事让你想到今天的什么事情？"))

  override suspend fun generateStory(
    request: StoryGenerationRequest,
    modelManagerViewModel: ModelManagerViewModel,
    model: Model?,
  ): Result<GeneratedStory> =
    withContext(Dispatchers.Default) {
      if (model == null) {
        return@withContext Result.failure(
          IllegalStateException("还没有下载故事模型，请让家长先到模型中心下载一个模型。")
        )
      }
      val downloadStatus = modelManagerViewModel.uiState.value.modelDownloadStatus[model.name]?.status
      if (downloadStatus != ModelDownloadStatusType.SUCCEEDED) {
        return@withContext Result.failure(
          IllegalStateException("还没有下载故事模型，请让家长先到模型中心下载一个模型。")
        )
      }
      val input = listOf(request.theme, request.protagonist, request.customRequirement.orEmpty()).joinToString(" ")
      if (ChildSafetyFilter.containsUnsafeInput(input)) {
        return@withContext Result.failure(
          IllegalArgumentException("这个主题不太适合小朋友，我们换一个更温暖的故事吧。")
        )
      }

      runCatching {
        val task =
          modelManagerViewModel.getTaskById(BuiltInTaskId.LLM_CHAT)
            ?: modelManagerViewModel.uiState.value.tasks.firstOrNull()
            ?: throw IllegalStateException("没有可用于故事生成的本地模型任务。")
        if (model.instance == null) {
          initializeModel(modelManagerViewModel, task, model)
        }
        model.runtimeHelper.resetConversation(
          model = model,
          systemInstruction = Contents.of(ChildSafetyPrompts.systemPrompt),
        )
        val raw = runInference(model = model, prompt = StoryPrompts.build(request))
        val safety = ChildSafetyFilter.validateGeneratedStory(raw)
        if (!safety.isSafe) {
          throw IllegalStateException(safety.message)
        }
        StoryPrompts.parse(raw, request)
      }
    }

  private suspend fun initializeModel(
    modelManagerViewModel: ModelManagerViewModel,
    task: com.google.ai.edge.gallery.data.Task,
    model: Model,
  ) {
    suspendCancellableCoroutine { continuation ->
      modelManagerViewModel.initializeModel(
        context = context,
        task = task,
        model = model,
        onDone = {
          if (continuation.isActive) {
            continuation.resume(Unit)
          }
        },
        onError = { error ->
          if (continuation.isActive) {
            continuation.resumeWithException(IllegalStateException(error))
          }
        },
      )
    }
  }

  private suspend fun runInference(model: Model, prompt: String): String {
    return suspendCancellableCoroutine { continuation ->
      val output = StringBuilder()
      model.runtimeHelper.runInference(
        model = model,
        input = prompt,
        resultListener = { partialResult, done, _ ->
          output.append(partialResult)
          if (done && continuation.isActive) {
            continuation.resume(output.toString())
          }
        },
        cleanUpListener = {
          if (continuation.isActive) {
            continuation.resume(output.toString())
          }
        },
        onError = { message ->
          if (continuation.isActive) {
            continuation.resumeWithException(IllegalStateException(message))
          }
        },
      )
      continuation.invokeOnCancellation { model.runtimeHelper.stopResponse(model) }
    }
  }
}

