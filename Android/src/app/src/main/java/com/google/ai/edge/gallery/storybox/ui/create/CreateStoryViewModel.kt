package com.google.ai.edge.gallery.storybox.ui.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.edge.gallery.storybox.data.model.AgeRange
import com.google.ai.edge.gallery.storybox.data.model.GeneratedStory
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.model.Story
import com.google.ai.edge.gallery.storybox.data.model.StoryGenerationRequest
import com.google.ai.edge.gallery.storybox.data.model.StoryLanguage
import com.google.ai.edge.gallery.storybox.data.model.StoryTone
import com.google.ai.edge.gallery.storybox.data.model.StoryType
import com.google.ai.edge.gallery.storybox.data.model.toStory
import com.google.ai.edge.gallery.storybox.data.repository.ParentSettingsRepository
import com.google.ai.edge.gallery.storybox.data.repository.StoryRepository
import com.google.ai.edge.gallery.storybox.domain.safety.ChildSafetyFilter
import com.google.ai.edge.gallery.storybox.domain.usecase.GenerateStoryUseCase
import com.google.ai.edge.gallery.ui.modelmanager.ModelManagerViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateStoryUiState(
  val ageRange: AgeRange = AgeRange.AGE_6_8,
  val storyType: StoryType = StoryType.BEDTIME,
  val theme: String = "睡前放松",
  val protagonist: String = "小兔子",
  val language: StoryLanguage = StoryLanguage.CHINESE,
  val durationMinutes: Int = 3,
  val tone: StoryTone = StoryTone.GENTLE,
  val customRequirement: String = "",
  val inProgress: Boolean = false,
  val generatedStory: GeneratedStory? = null,
  val savedStory: Story? = null,
  val errorMessage: String = "",
)

@HiltViewModel
class CreateStoryViewModel
@Inject
constructor(
  private val generateStoryUseCase: GenerateStoryUseCase,
  private val storyRepository: StoryRepository,
  private val parentSettingsRepository: ParentSettingsRepository,
) : ViewModel() {
  private val _uiState = MutableStateFlow(CreateStoryUiState())
  val uiState = _uiState.asStateFlow()

  val settings: StateFlow<ParentSettings> =
    parentSettingsRepository
      .observeSettings()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParentSettings())

  private var defaultsApplied = false

  init {
    viewModelScope.launch {
      settings.collect { parentSettings ->
        if (!defaultsApplied) {
          defaultsApplied = true
          _uiState.update {
            it.copy(
              ageRange = parentSettings.childAgeRange,
              language = parentSettings.defaultLanguage,
              durationMinutes = parentSettings.defaultDurationMinutes,
            )
          }
        }
        if (!parentSettings.allowChildFreeInput && uiState.value.customRequirement.isNotBlank()) {
          _uiState.update { it.copy(customRequirement = "") }
        }
      }
    }
  }

  fun setAgeRange(value: AgeRange) = _uiState.update { it.copy(ageRange = value) }

  fun setStoryType(value: StoryType) = _uiState.update { it.copy(storyType = value) }

  fun setTheme(value: String) = _uiState.update { it.copy(theme = value) }

  fun setProtagonist(value: String) = _uiState.update { it.copy(protagonist = value) }

  fun setLanguage(value: StoryLanguage) = _uiState.update { it.copy(language = value) }

  fun setDuration(value: Int) = _uiState.update { it.copy(durationMinutes = value) }

  fun setTone(value: StoryTone) = _uiState.update { it.copy(tone = value) }

  fun setCustomRequirement(value: String) {
    if (!settings.value.allowChildFreeInput) return
    _uiState.update { it.copy(customRequirement = value.take(300)) }
  }

  fun prefillFromStory(story: Story) {
    _uiState.update { state ->
      state.copy(
        ageRange = AgeRange.entries.firstOrNull { it.label == story.ageRange } ?: state.ageRange,
        storyType = StoryType.entries.firstOrNull { it.label == story.storyType } ?: state.storyType,
        theme = story.theme,
        protagonist = story.protagonist,
        language = StoryLanguage.entries.firstOrNull { it.label == story.language } ?: state.language,
        durationMinutes = story.durationMinutes,
        tone = state.tone,
        customRequirement =
          if (settings.value.allowChildFreeInput) {
            "延续《${story.title}》的温暖风格，换一个新的情节。"
          } else {
            ""
          },
        generatedStory = null,
        savedStory = null,
        errorMessage = "",
      )
    }
  }

  fun prefillQuickTheme(choice: String) {
    val preset =
      when (choice) {
        "睡前故事" ->
          QuickStoryPreset(
            storyType = StoryType.BEDTIME,
            theme = "睡前放松",
            protagonist = "小兔子",
            tone = StoryTone.CALM,
          )
        "动物朋友" ->
          QuickStoryPreset(
            storyType = StoryType.ANIMAL,
            theme = "友谊",
            protagonist = "小熊",
            tone = StoryTone.GENTLE,
          )
        "太空冒险" ->
          QuickStoryPreset(
            storyType = StoryType.ADVENTURE,
            theme = "好奇心",
            protagonist = "小宇航员",
            tone = StoryTone.MAGICAL,
          )
        "恐龙世界" ->
          QuickStoryPreset(
            storyType = StoryType.ADVENTURE,
            theme = "勇敢",
            protagonist = "小恐龙",
            tone = StoryTone.ENCOURAGING,
          )
        "公主与骑士" ->
          QuickStoryPreset(
            storyType = StoryType.FAIRY_TALE,
            theme = "善良",
            protagonist = "小公主",
            tone = StoryTone.MAGICAL,
          )
        "成语故事" ->
          QuickStoryPreset(
            storyType = StoryType.IDIOM,
            theme = "诚实",
            protagonist = "小兔子",
            tone = StoryTone.EDUCATIONAL,
          )
        "科普启蒙" ->
          QuickStoryPreset(
            storyType = StoryType.SCIENCE,
            theme = "保护环境",
            protagonist = "小机器人",
            tone = StoryTone.EDUCATIONAL,
          )
        "情绪安抚" ->
          QuickStoryPreset(
            storyType = StoryType.EMOTION,
            theme = "管理情绪",
            protagonist = "小猫",
            tone = StoryTone.GENTLE,
          )
        "英语小故事" ->
          QuickStoryPreset(
            storyType = StoryType.ENGLISH,
            theme = "分享",
            protagonist = "小狗",
            tone = StoryTone.FUNNY,
            language = StoryLanguage.BILINGUAL,
          )
        else ->
          QuickStoryPreset(
            storyType = StoryType.CUSTOM,
            theme = "好奇心",
            protagonist = "小兔子",
            tone = StoryTone.GENTLE,
          )
      }
    _uiState.update { state ->
      state.copy(
        storyType = preset.storyType,
        theme = preset.theme,
        protagonist = preset.protagonist,
        tone = preset.tone,
        language = preset.language ?: state.language,
        generatedStory = null,
        savedStory = null,
        errorMessage = "",
      )
    }
  }

  fun applyBedtimePreset() {
    val parentSettings = settings.value
    _uiState.update {
      it.copy(
        ageRange = parentSettings.childAgeRange,
        storyType = StoryType.BEDTIME,
        theme = "睡前放松",
        durationMinutes = parentSettings.defaultDurationMinutes.coerceAtMost(5),
        tone = StoryTone.CALM,
        language = parentSettings.defaultLanguage,
        generatedStory = null,
        savedStory = null,
        errorMessage = "",
      )
    }
  }

  fun generate(modelManagerViewModel: ModelManagerViewModel) {
    val state = uiState.value
    viewModelScope.launch {
      val parentSettings = parentSettingsRepository.getSettings()
      val validationError = validateRequest(state, parentSettings)
      if (validationError != null) {
        _uiState.update { it.copy(errorMessage = validationError, generatedStory = null, savedStory = null) }
        return@launch
      }

      val request =
        state
          .copy(
            storyType = if (parentSettings.bedtimeModeEnabled && isInBedtimeWindow(parentSettings)) StoryType.BEDTIME else state.storyType,
            tone = if (parentSettings.bedtimeModeEnabled && isInBedtimeWindow(parentSettings)) StoryTone.CALM else state.tone,
            durationMinutes =
              if (parentSettings.bedtimeModeEnabled && isInBedtimeWindow(parentSettings)) {
                state.durationMinutes.coerceAtMost(parentSettings.defaultDurationMinutes.coerceAtMost(5))
              } else {
                state.durationMinutes
              },
          )
          .let { effectiveState ->
        StoryGenerationRequest(
          ageRange = effectiveState.ageRange,
          storyType = effectiveState.storyType,
          theme = ChildSafetyFilter.sanitizeUserInput(effectiveState.theme),
          protagonist = ChildSafetyFilter.sanitizeUserInput(effectiveState.protagonist),
          language = effectiveState.language,
          durationMinutes = effectiveState.durationMinutes,
          tone = effectiveState.tone,
          customRequirement =
            effectiveState.customRequirement
              .takeIf { parentSettings.allowChildFreeInput && it.isNotBlank() }
              ?.let { ChildSafetyFilter.sanitizeUserInput(it) },
        )
          }
      _uiState.update { it.copy(inProgress = true, errorMessage = "", generatedStory = null) }
      val downloadedModels = modelManagerViewModel.getAllDownloadedModels().filter { it.isLlm }
      val selectedModel = modelManagerViewModel.getSelectedModel()
      val model =
        downloadedModels.firstOrNull { it.name == selectedModel?.name } ?: downloadedModels.firstOrNull()
      val result = generateStoryUseCase(request, modelManagerViewModel, model)
      result
        .onSuccess { generated ->
          val story = generated.toStory(request = request, modelName = model?.displayName?.ifBlank { model.name } ?: "")
          storyRepository.saveStory(story)
          _uiState.update {
            it.copy(inProgress = false, generatedStory = generated, savedStory = story)
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              inProgress = false,
              errorMessage = error.message ?: "这个故事生成失败了，我们换个主题再试试。",
            )
          }
        }
    }
  }

  private fun validateRequest(state: CreateStoryUiState, settings: ParentSettings): String? {
    val textForSafety =
      listOf(state.theme, state.protagonist, state.customRequirement)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    if (ChildSafetyFilter.containsUnsafeInput(textForSafety)) {
      return "这个主题暂时不适合儿童故事，请换一个更温暖安全的想法。"
    }

    val disabledTheme =
      settings.disabledThemes.firstOrNull { blocked ->
        blocked.isNotBlank() && state.theme.contains(blocked, ignoreCase = true)
      }
    if (disabledTheme != null) {
      return "家长已禁用“$disabledTheme”相关主题，请选择其他故事主题。"
    }

    val blockedWord =
      settings.blockedWords.firstOrNull { blocked ->
        blocked.isNotBlank() && textForSafety.contains(blocked, ignoreCase = true)
      }
    if (blockedWord != null) {
      return "这个故事要求包含家长设置的禁用词“$blockedWord”，请换一个说法。"
    }

    return null
  }

  private fun isInBedtimeWindow(settings: ParentSettings): Boolean {
    val start = parseTime(settings.bedtimeStartTime) ?: return false
    val end = parseTime(settings.bedtimeEndTime) ?: return false
    val now = LocalTime.now()
    return if (start <= end) {
      !now.isBefore(start) && !now.isAfter(end)
    } else {
      !now.isBefore(start) || !now.isAfter(end)
    }
  }

  private fun parseTime(value: String): LocalTime? =
    runCatching {
      val parts = value.split(":")
      LocalTime.of(parts.getOrNull(0)?.toInt() ?: 0, parts.getOrNull(1)?.toInt() ?: 0)
    }.getOrNull()

  private data class QuickStoryPreset(
    val storyType: StoryType,
    val theme: String,
    val protagonist: String,
    val tone: StoryTone,
    val language: StoryLanguage? = null,
  )
}
