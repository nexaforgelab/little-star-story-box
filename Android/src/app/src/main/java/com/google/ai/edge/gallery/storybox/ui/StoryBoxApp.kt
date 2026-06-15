package com.google.ai.edge.gallery.storybox.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.data.ModelDownloadStatus
import com.google.ai.edge.gallery.data.ModelDownloadStatusType
import com.google.ai.edge.gallery.storybox.data.model.AgeRange
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.model.Story
import com.google.ai.edge.gallery.storybox.data.model.StoryLanguage
import com.google.ai.edge.gallery.storybox.data.model.StoryTone
import com.google.ai.edge.gallery.storybox.data.model.StoryType
import com.google.ai.edge.gallery.storybox.domain.prompt.StoryTextCleaner
import com.google.ai.edge.gallery.storybox.ui.create.CreateStoryViewModel
import com.google.ai.edge.gallery.storybox.ui.home.StoryHomeViewModel
import com.google.ai.edge.gallery.storybox.ui.library.StoryLibraryViewModel
import com.google.ai.edge.gallery.storybox.ui.modelcenter.StoryModelCenterViewModel
import com.google.ai.edge.gallery.storybox.ui.parent.ParentCenterViewModel
import com.google.ai.edge.gallery.storybox.ui.player.StoryPlayerViewModel
import com.google.ai.edge.gallery.ui.modelmanager.ModelManagerViewModel
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity
import com.google.gson.Gson

private enum class StoryBoxTab(val label: String) {
  HOME("首页"),
  LIBRARY("故事"),
  CREATE("创作"),
  MODELS("模型"),
  PARENT("家长"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryBoxApp(modelManagerViewModel: ModelManagerViewModel) {
  val homeViewModel: StoryHomeViewModel = hiltViewModel()
  val libraryViewModel: StoryLibraryViewModel = hiltViewModel()
  val createStoryViewModel: CreateStoryViewModel = hiltViewModel()
  val playerViewModel: StoryPlayerViewModel = hiltViewModel()
  val parentCenterViewModel: ParentCenterViewModel = hiltViewModel()
  val modelCenterViewModel: StoryModelCenterViewModel = hiltViewModel()
  modelCenterViewModel.hashCode()

  var selectedTab by rememberSaveable { mutableStateOf(StoryBoxTab.HOME) }
  var selectedStory by remember { mutableStateOf<Story?>(null) }
  val modelManagerState by modelManagerViewModel.uiState.collectAsState()

  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = selectedStory?.title ?: "小星星故事机",
            fontWeight = FontWeight.Bold,
          )
        },
        navigationIcon = {
          if (selectedStory != null) {
            IconButton(onClick = { selectedStory = null }) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
            }
          }
        },
      )
    },
    bottomBar = {
      if (selectedStory == null) {
        NavigationBar {
          StoryBoxTab.entries.forEach { tab ->
            NavigationBarItem(
              selected = selectedTab == tab,
              onClick = { selectedTab = tab },
              icon = {
                Icon(
                  imageVector =
                    when (tab) {
                      StoryBoxTab.HOME -> Icons.Rounded.Home
                      StoryBoxTab.LIBRARY -> Icons.AutoMirrored.Rounded.MenuBook
                      StoryBoxTab.CREATE -> Icons.Rounded.Edit
                      StoryBoxTab.MODELS -> Icons.Rounded.CloudDownload
                      StoryBoxTab.PARENT -> Icons.Rounded.FamilyRestroom
                    },
                  contentDescription = tab.label,
                )
              },
              label = { Text(tab.label) },
            )
          }
        }
      }
    },
  ) { padding ->
    val modifier = Modifier.fillMaxSize().padding(padding)
    if (selectedStory != null) {
      StoryPlayerScreen(
        story = selectedStory!!,
        playerViewModel = playerViewModel,
        onStoryChanged = { selectedStory = it },
        modifier = modifier,
      )
    } else {
      when (selectedTab) {
        StoryBoxTab.HOME ->
          StoryHomeScreen(
            viewModel = homeViewModel,
            downloadedModelCount =
              modelManagerState.modelDownloadStatus.values.count {
                it.status == ModelDownloadStatusType.SUCCEEDED
              },
            onCreate = { selectedTab = StoryBoxTab.CREATE },
            onQuickCreate = {
              createStoryViewModel.prefillQuickTheme(it)
              selectedTab = StoryBoxTab.CREATE
            },
            onOpenLibrary = { selectedTab = StoryBoxTab.LIBRARY },
            onOpenModels = { selectedTab = StoryBoxTab.MODELS },
            onPlayStory = { selectedStory = it },
            modifier = modifier,
          )

        StoryBoxTab.LIBRARY ->
          StoryLibraryScreen(
            viewModel = libraryViewModel,
            onPlayStory = { selectedStory = it },
            onRegenerate = {
              createStoryViewModel.prefillFromStory(it)
              selectedTab = StoryBoxTab.CREATE
            },
            modifier = modifier,
          )

        StoryBoxTab.CREATE ->
          CreateStoryScreen(
            viewModel = createStoryViewModel,
            modelManagerViewModel = modelManagerViewModel,
            onOpenModels = { selectedTab = StoryBoxTab.MODELS },
            onPlayStory = { selectedStory = it },
            modifier = modifier,
          )

        StoryBoxTab.MODELS ->
          StoryModelCenterScreen(
            modelManagerViewModel = modelManagerViewModel,
            parentCenterViewModel = parentCenterViewModel,
            modifier = modifier,
          )

        StoryBoxTab.PARENT ->
          ParentCenterScreen(viewModel = parentCenterViewModel, modifier = modifier)
      }
    }
  }
}

@Composable
private fun StoryHomeScreen(
  viewModel: StoryHomeViewModel,
  downloadedModelCount: Int,
  onCreate: () -> Unit,
  onQuickCreate: (String) -> Unit,
  onOpenLibrary: () -> Unit,
  onOpenModels: () -> Unit,
  onPlayStory: (Story) -> Unit,
  modifier: Modifier = Modifier,
) {
  val stories by viewModel.stories.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val recentUsage by viewModel.recentUsage.collectAsState()
  val todayUsage = recentUsage.firstOrNull()
  val recommended = recommendedStory(stories, settings)
  val latest = stories.firstOrNull()
  val remainingMinutes = (settings.dailyLimitMinutes - (todayUsage?.listeningMinutes ?: 0)).coerceAtLeast(0)
  LazyColumn(
    modifier = modifier.background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(
        text = "今晚听一个温暖的小故事吧",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "故事在本地生成，孩子内容不上传云端",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    item {
      StorySectionCard(title = "今日推荐故事") {
        Text(recommended?.summary ?: "和小星星一起进入故事世界。")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(onClick = { recommended?.let(onPlayStory) ?: onCreate() }) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(if (recommended == null) "开始讲故事" else "今晚听这个")
          }
          OutlinedButton(onClick = onCreate) { Text("换一个故事") }
        }
      }
    }
    item {
      HorizontalChoices(
        title = "今天想去哪里冒险？",
        choices =
          listOf(
            "睡前故事",
            "动物朋友",
            "太空冒险",
            "恐龙世界",
            "公主与骑士",
            "成语故事",
            "科普启蒙",
            "情绪安抚",
            "英语小故事",
            "自定义故事",
          ),
        onChoice = onQuickCreate,
      )
    }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        SmallInfoCard(
          title = "继续播放",
          value = latest?.title ?: "暂无故事",
          modifier = Modifier.weight(1f),
          onClick = { latest?.let(onPlayStory) },
        )
        SmallInfoCard(
          title = "我的收藏",
          value = "${stories.count { it.isFavorite }} 个故事",
          modifier = Modifier.weight(1f),
          onClick = onOpenLibrary,
        )
      }
    }
    item {
      StorySectionCard(title = "今日故事计划") {
        Text("${settings.childAgeRange.label} · 默认 ${settings.defaultDurationMinutes} 分钟 · ${settings.defaultLanguage.label}")
        Text("今日剩余：$remainingMinutes 分钟 · 睡前模式：${if (settings.bedtimeModeEnabled) "已开启" else "未开启"}")
        LinearProgressIndicator(
          progress = {
            if (settings.dailyLimitMinutes <= 0) 0f
            else ((todayUsage?.listeningMinutes ?: 0).toFloat() / settings.dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
    item {
      StorySectionCard(title = "当前模型状态") {
        Text(if (downloadedModelCount > 0) "已下载 $downloadedModelCount 个本地故事模型" else "还没有下载故事模型")
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onOpenModels) { Text("请家长帮忙下载故事模型") }
      }
    }
    item {
      SafetyHintCard()
    }
  }
}

@Composable
private fun StoryLibraryScreen(
  viewModel: StoryLibraryViewModel,
  onPlayStory: (Story) -> Unit,
  onRegenerate: (Story) -> Unit,
  modifier: Modifier = Modifier,
) {
  val stories by viewModel.stories.collectAsState()
  val favorites by viewModel.favorites.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val message by viewModel.message.collectAsState()
  var favoritesOnly by rememberSaveable { mutableStateOf(false) }
  var selectedTheme by rememberSaveable { mutableStateOf("全部主题") }
  var selectedAge by rememberSaveable { mutableStateOf("全部年龄") }
  var selectedDuration by rememberSaveable { mutableStateOf("全部时长") }
  var query by rememberSaveable { mutableStateOf("") }
  var sortMode by rememberSaveable { mutableStateOf("最近更新") }
  val baseStories = if (favoritesOnly) favorites else stories
  val visibleStories =
    baseStories
      .filter { story ->
        (selectedTheme == "全部主题" || story.theme == selectedTheme) &&
          (selectedAge == "全部年龄" || story.ageRange == selectedAge) &&
          (selectedDuration == "全部时长" || "${story.durationMinutes} 分钟" == selectedDuration) &&
          storyMatchesQuery(story, query)
      }
      .let { sortStories(it, sortMode) }
  val themes = listOf("全部主题") + stories.map { it.theme }.distinct().take(16)
  val ages = listOf("全部年龄") + stories.map { it.ageRange }.distinct()
  val durations = listOf("全部时长") + stories.map { "${it.durationMinutes} 分钟" }.distinct()
  val context = LocalContext.current
  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !favoritesOnly, onClick = { favoritesOnly = false }, label = { Text("全部") })
        FilterChip(selected = favoritesOnly, onClick = { favoritesOnly = true }, label = { Text("收藏") })
      }
    }
    if (stories.isNotEmpty()) {
      item {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text("搜索故事") },
          placeholder = { Text("标题、主题、主角、关键词") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
        )
      }
      item {
        StorySectionCard(title = "智能筛选") {
          Text("按主题、年龄和故事长度快速找到适合今晚的内容。")
          OptionChips(choices = themes, selected = selectedTheme, onSelected = { selectedTheme = it })
          OptionChips(choices = ages, selected = selectedAge, onSelected = { selectedAge = it })
          OptionChips(choices = durations, selected = selectedDuration, onSelected = { selectedDuration = it })
          OptionChips(
            choices = listOf("最近更新", "最多播放", "最短优先", "最长优先"),
            selected = sortMode,
            onSelected = { sortMode = it },
          )
        }
      }
    }
    if (message.isNotBlank()) {
      item {
        StorySectionCard(title = "提示") {
          Text(message)
          TextButton(onClick = viewModel::clearMessage) { Text("知道了") }
        }
      }
    }
    if (visibleStories.isEmpty()) {
      item {
        EmptyStoryState("还没有故事，去创作一个温暖的小故事吧。")
      }
    } else {
      items(visibleStories, key = { it.id }) { story ->
        StoryListCard(
          story = story,
          onPlay = { onPlayStory(story) },
          onFavorite = { viewModel.toggleFavorite(story) },
          onDelete = { viewModel.deleteStory(story) },
          onRegenerate = { onRegenerate(story) },
          onExportText = { shareStory(context, story.title, storyExportText(story), "导出故事文本") },
          onExportJson = { shareStory(context, story.title, Gson().toJson(story), "导出故事 JSON") },
          allowDelete = settings.allowStoryDeletion,
        )
      }
    }
  }
}

@Composable
private fun CreateStoryScreen(
  viewModel: CreateStoryViewModel,
  modelManagerViewModel: ModelManagerViewModel,
  onOpenModels: () -> Unit,
  onPlayStory: (Story) -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val modelState by modelManagerViewModel.uiState.collectAsState()
  val downloadedCount =
    modelState.modelDownloadStatus.values.count { it.status == ModelDownloadStatusType.SUCCEEDED }
  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (downloadedCount == 0) {
      item {
        StorySectionCard(title = "还没有故事模型") {
          Text("还没有下载故事模型，请让家长先到模型中心下载一个模型。")
          Spacer(Modifier.height(10.dp))
          Button(onClick = onOpenModels) { Text("去模型中心") }
        }
      }
    }
    item {
      StorySectionCard(title = "家长默认设置") {
        Text("${settings.childAgeRange.label} · ${settings.defaultLanguage.label} · ${settings.defaultDurationMinutes} 分钟")
        Text("自由输入：${if (settings.allowChildFreeInput) "已开启" else "已关闭"} · 安全等级：${settings.contentSafetyLevel}")
        OutlinedButton(onClick = viewModel::applyBedtimePreset) {
          Icon(Icons.Rounded.Nightlight, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("套用睡前预设")
        }
      }
    }
    item {
      OptionRow("年龄段", AgeRange.entries, state.ageRange, { it.label }) { viewModel.setAgeRange(it) }
    }
    item {
      OptionRow("故事类型", StoryType.entries, state.storyType, { it.label }) { viewModel.setStoryType(it) }
    }
    item {
      Text("故事主题", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      OptionChips(
        choices =
          listOf("勇敢", "善良", "分享", "诚实", "友谊", "好奇心", "保护环境", "管理情绪", "克服害怕", "睡前放松")
            .filterNot { choice -> settings.disabledThemes.any { choice.contains(it, ignoreCase = true) } },
        selected = state.theme,
        onSelected = viewModel::setTheme,
      )
    }
    item {
      Text("主角", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      OptionChips(
        choices = listOf("小兔子", "小熊", "小猫", "小狗", "小恐龙", "小机器人", "小宇航员", "小公主", "小骑士"),
        selected = state.protagonist,
        onSelected = viewModel::setProtagonist,
      )
    }
    item {
      OptionRow("故事长度", listOf(1, 3, 5, 10), state.durationMinutes, { "${it} 分钟" }) {
        viewModel.setDuration(it)
      }
    }
    item {
      OptionRow("语言", StoryLanguage.entries, state.language, { it.label }) { viewModel.setLanguage(it) }
    }
    item {
      OptionRow("语气", StoryTone.entries, state.tone, { it.label }) { viewModel.setTone(it) }
    }
    item {
      OutlinedTextField(
        value = state.customRequirement,
        onValueChange = viewModel::setCustomRequirement,
        label = { Text("自定义小愿望") },
        placeholder = { Text("比如：想听有月亮、云朵和小火车的故事") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
        enabled = settings.allowChildFreeInput,
      )
      if (!settings.allowChildFreeInput) {
        Text("家长设置已关闭自由输入，小星星会只使用上面的安全选项生成。")
      }
    }
    item {
      Button(
        enabled = !state.inProgress && downloadedCount > 0,
        onClick = { viewModel.generate(modelManagerViewModel) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.AutoStories, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(if (state.inProgress) "小星星正在讲故事..." else "开始讲故事")
      }
      if (state.inProgress) {
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
      }
    }
    if (state.errorMessage.isNotBlank()) {
      item {
        StorySectionCard(title = "生成失败") { Text(state.errorMessage) }
      }
    }
    state.savedStory?.let { story ->
      item {
        val previewContent = remember(story.id, story.content, story.title) {
          StoryTextCleaner.cleanForStory(story.content, titleToRemove = story.title)
        }
        StorySectionCard(title = state.generatedStory?.title ?: story.title) {
          Text(story.summary)
          Spacer(Modifier.height(8.dp))
          Text(previewContent, maxLines = 8)
          Spacer(Modifier.height(10.dp))
          Button(onClick = { onPlayStory(story) }) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("让小星星读给我听")
          }
        }
      }
    }
  }
}

@Composable
private fun StoryPlayerScreen(
  story: Story,
  playerViewModel: StoryPlayerViewModel,
  onStoryChanged: (Story) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ttsReady by playerViewModel.ttsReady.collectAsState()
  val speaking by playerViewModel.speaking.collectAsState()
  val settings by playerViewModel.settings.collectAsState()
  val recentUsage by playerViewModel.recentUsage.collectAsState()
  val message by playerViewModel.message.collectAsState()
  val todayUsage = recentUsage.firstOrNull()
  val remainingMinutes = (settings.dailyLimitMinutes - (todayUsage?.listeningMinutes ?: 0)).coerceAtLeast(0)
  var speechRate by rememberSaveable(story.id) { mutableFloatStateOf(settings.ttsSpeechRate) }
  var fontSize by rememberSaveable { mutableFloatStateOf(18f) }
  var nightMode by rememberSaveable { mutableStateOf(false) }
  var timer by rememberSaveable { mutableStateOf("故事结束") }
  val storyContent = remember(story.id, story.content, story.title) {
    StoryTextCleaner.cleanForStory(story.content, titleToRemove = story.title)
  }
  val bg = if (nightMode) Color(0xFF111827) else MaterialTheme.colorScheme.background
  val fg = if (nightMode) Color(0xFFF9FAFB) else MaterialTheme.colorScheme.onBackground
  LazyColumn(
    modifier = modifier.background(bg),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(story.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = fg)
      Text(
        "${story.ageRange} · ${story.durationMinutes} 分钟 · ${story.theme} · 今日剩余 $remainingMinutes 分钟",
        color = fg.copy(alpha = 0.78f),
      )
    }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = {
            if (speaking) playerViewModel.stop() else playerViewModel.speak(story, speechRate)
          }
        ) {
          Icon(if (speaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text(if (speaking) "暂停" else "播放")
        }
        OutlinedButton(onClick = playerViewModel::replay) {
          Icon(Icons.Rounded.RestartAlt, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("重新朗读")
        }
        IconButton(
          onClick = {
            playerViewModel.toggleFavorite(story)
            onStoryChanged(story.copy(isFavorite = !story.isFavorite))
          }
        ) {
          Icon(if (story.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder, contentDescription = "收藏")
        }
      }
      if (!ttsReady) {
        Text("朗读功能暂时不可用，请检查系统语音设置。", color = MaterialTheme.colorScheme.error)
      }
      if (message.isNotBlank()) {
        StorySectionCard(title = "播放提示") {
          Text(message)
          TextButton(onClick = playerViewModel::clearMessage) { Text("知道了") }
        }
      }
    }
    item {
      StorySectionCard(title = "朗读设置") {
        Text("语速 %.1f".format(speechRate))
        Slider(value = speechRate, onValueChange = { speechRate = it; playerViewModel.setSpeechRate(it) }, valueRange = 0.5f..1.5f)
        Text("字体 ${fontSize.toInt()}")
        Slider(value = fontSize, onValueChange = { fontSize = it }, valueRange = 16f..26f)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Nightlight, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("夜间模式", modifier = Modifier.weight(1f))
          Switch(checked = nightMode, onCheckedChange = { nightMode = it })
        }
      }
    }
    item {
      Text(storyContent, fontSize = fontSize.sp, lineHeight = (fontSize + 8).sp, color = fg)
    }
    item {
      StorySectionCard(title = "睡眠定时") {
        OptionChips(
          choices = listOf("5 分钟", "10 分钟", "15 分钟", "故事结束"),
          selected = timer,
          onSelected = {
            timer = it
            playerViewModel.setSleepTimer(it)
          },
        )
      }
    }
    item {
      StorySectionCard(title = "亲子互动") {
        story.interactionQuestions.forEach { Text("• $it") }
        Divider(Modifier.padding(vertical = 8.dp))
        Text(story.moral)
      }
    }
  }
}

@Composable
private fun StoryModelCenterScreen(
  modelManagerViewModel: ModelManagerViewModel,
  parentCenterViewModel: ParentCenterViewModel,
  modifier: Modifier = Modifier,
) {
  var verified by rememberSaveable { mutableStateOf(false) }
  val settings by parentCenterViewModel.settings.collectAsState()
  val modelState by modelManagerViewModel.uiState.collectAsState()
  if (!verified) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
      ParentGateCard(title = "模型中心", onVerified = { verified = true })
    }
    return
  }
  val models = modelManagerViewModel.getAllModels().filter { it.isLlm }
  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SafetyHintCard()
    }
    if (modelState.loadingModelAllowlist) {
      item {
        StorySectionCard(title = "正在加载模型列表") {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          Text("如果网络不可用，将自动使用随 App 内置的模型列表。")
        }
      }
    } else if (modelState.loadingModelAllowlistError.isNotBlank()) {
      item {
        StorySectionCard(title = "模型列表加载失败") {
          Text(modelState.loadingModelAllowlistError, color = MaterialTheme.colorScheme.error)
          Spacer(Modifier.height(8.dp))
          Button(onClick = modelManagerViewModel::loadModelAllowlist) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("重新加载")
          }
        }
      }
    } else if (models.isEmpty()) {
      item {
        StorySectionCard(title = "没有可用模型") {
          Text("当前模型列表没有适合故事生成的本地 LLM 模型。")
          Spacer(Modifier.height(8.dp))
          OutlinedButton(onClick = modelManagerViewModel::loadModelAllowlist) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("刷新模型列表")
          }
        }
      }
    } else {
      items(models, key = { it.name }) { model ->
        val status =
          modelState.modelDownloadStatus[model.name]
            ?: ModelDownloadStatus(status = ModelDownloadStatusType.NOT_DOWNLOADED)
        ModelCard(
          model = model,
          status = status,
          isDefault = modelState.selectedModel.name == model.name,
          allowDownload = settings.allowModelDownload,
          onDownload = { modelManagerViewModel.downloadModel(null, model) },
          onDelete = { modelManagerViewModel.deleteModel(model) },
          onDefault = { modelManagerViewModel.selectModel(model) },
        )
      }
    }
  }
}

@Composable
private fun ParentCenterScreen(viewModel: ParentCenterViewModel, modifier: Modifier = Modifier) {
  var verified by rememberSaveable { mutableStateOf(false) }
  var showPrivacy by rememberSaveable { mutableStateOf(false) }
  var showOpenSourceNote by rememberSaveable { mutableStateOf(false) }
  val settings by viewModel.settings.collectAsState()
  val stories by viewModel.stories.collectAsState()
  val history by viewModel.listeningHistory.collectAsState()
  val recentUsage by viewModel.recentUsage.collectAsState()
  val todayUsage = recentUsage.firstOrNull()
  val context = LocalContext.current
  if (showPrivacy) {
    AlertDialog(
      onDismissRequest = { showPrivacy = false },
      confirmButton = { TextButton(onClick = { showPrivacy = false }) { Text("知道了") } },
      title = { Text("隐私说明") },
      text = {
        Text(
          "小星星故事机默认不要求登录，不收集儿童真实姓名、学校、地址、电话、照片等个人信息。故事内容、收藏、家长设置和收听历史保存在本机。故事生成使用已下载的本地模型完成；模型下载和开源许可列表需要联网。当前版本不包含云同步、账号体系或云端生成。"
        )
      },
    )
  }
  if (showOpenSourceNote) {
    AlertDialog(
      onDismissRequest = { showOpenSourceNote = false },
      confirmButton = { TextButton(onClick = { showOpenSourceNote = false }) { Text("知道了") } },
      title = { Text("开源说明") },
      text = {
        Text(
          "本项目基于 google-ai-edge/gallery 的 Apache-2.0 开源代码二次开发，保留原始许可证和版权声明。小星星故事机不是 Google 官方儿童产品，也不使用 Google、AI Edge Gallery、Gemini、Gemma 作为产品品牌。"
        )
      },
    )
  }
  if (!verified) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
      ParentGateCard(title = "家长中心", onVerified = { verified = true })
    }
    return
  }
  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      ParentStatsCard(
        stories = stories,
        historyCount = history.size,
        todayListeningMinutes = todayUsage?.listeningMinutes ?: 0,
        todayGeneratedCount = todayUsage?.storyGeneratedCount ?: 0,
        todayPlayedCount = todayUsage?.storyPlayedCount ?: 0,
        dailyLimitMinutes = settings.dailyLimitMinutes,
      )
    }
    item {
      OptionRow("孩子年龄", AgeRange.entries, settings.childAgeRange, { it.label }, viewModel::updateAgeRange)
    }
    item {
      OptionRow("默认语言", StoryLanguage.entries, settings.defaultLanguage, { it.label }, viewModel::updateLanguage)
    }
    item {
      OptionRow("默认长度", listOf(1, 3, 5, 10), settings.defaultDurationMinutes, { "${it} 分钟" }, viewModel::updateDuration)
    }
    item {
      OptionRow("安全等级", listOf("严格", "标准"), settings.contentSafetyLevel, { it }, viewModel::updateSafetyLevel)
    }
    item {
      SettingsSwitchCard("是否允许孩子自由输入", settings.allowChildFreeInput, viewModel::updateFreeInput)
    }
    item {
      SettingsSwitchCard("是否允许模型中心下载", settings.allowModelDownload, viewModel::updateModelDownloadAllowed)
    }
    item {
      SettingsSwitchCard("是否允许删除故事", settings.allowStoryDeletion, viewModel::updateDeletionAllowed)
    }
    item {
      SettingsSwitchCard("睡前模式", settings.bedtimeModeEnabled, viewModel::updateBedtimeMode)
    }
    item {
      BedtimeWindowCard(
        settings = settings,
        onStartChange = viewModel::updateBedtimeStartTime,
        onEndChange = viewModel::updateBedtimeEndTime,
      )
    }
    item {
      StorySectionCard(title = "每日使用时长") {
        Text("${settings.dailyLimitMinutes} 分钟")
        Slider(
          value = settings.dailyLimitMinutes.toFloat(),
          onValueChange = { viewModel.updateDailyLimit(it.toInt()) },
          valueRange = 5f..120f,
        )
      }
    }
    item {
      SpeechRateCard(settings = settings, onChange = viewModel::updateSpeechRate)
    }
    item {
      BlockedWordsCard(settings = settings, onAdd = viewModel::addBlockedWord, onRemove = viewModel::removeBlockedWord)
    }
    item {
      DisabledThemesCard(
        settings = settings,
        onAdd = viewModel::addDisabledTheme,
        onRemove = viewModel::removeDisabledTheme,
      )
    }
    item {
      StorySectionCard(title = "本地数据") {
        Text("所有故事、收藏和收听历史保存在本机。")
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = viewModel::clearLocalData) {
          Icon(Icons.Rounded.Delete, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("清除本地故事数据")
        }
      }
    }
    item {
      StorySectionCard(title = "关于与许可") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(onClick = { context.startActivity(Intent(context, OssLicensesMenuActivity::class.java)) }) {
            Icon(Icons.Rounded.Info, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("开源许可")
          }
          OutlinedButton(onClick = { showPrivacy = true }) {
            Icon(Icons.Rounded.PrivacyTip, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("隐私说明")
          }
        }
        Spacer(Modifier.height(8.dp))
        Text("本项目基于开源端侧 AI 技术二次开发，不是 Google 官方儿童产品。故事内容默认不上传云端，模型下载需要联网。")
        TextButton(onClick = { showOpenSourceNote = true }) { Text("查看开源二次开发说明") }
      }
    }
  }
}

@Composable
private fun StorySectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
  ElevatedCard(
    shape = MaterialTheme.shapes.small,
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      content()
    }
  }
}

@Composable
private fun SafetyHintCard() {
  StorySectionCard(title = "家长提示") {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFF22C55E))
      Spacer(Modifier.width(8.dp))
      Text("内容经过儿童安全 Prompt 和本地关键词过滤。")
    }
  }
}

@Composable
private fun SmallInfoCard(title: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
  ElevatedCard(
    onClick = onClick,
    shape = MaterialTheme.shapes.small,
    modifier = modifier.height(110.dp),
  ) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
      Text(title, style = MaterialTheme.typography.labelLarge)
      Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun HorizontalChoices(title: String, choices: List<String>, onChoice: (String) -> Unit) {
  Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
  OptionChips(choices = choices, selected = "", onSelected = onChoice)
}

@Composable
private fun <T> OptionRow(
  title: String,
  choices: List<T>,
  selected: T,
  label: (T) -> String,
  onSelected: (T) -> Unit,
) {
  Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
  Row(
    modifier = Modifier.horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    choices.forEach { value ->
      FilterChip(
        selected = value == selected,
        onClick = { onSelected(value) },
        label = { Text(label(value)) },
      )
    }
  }
}

@Composable
private fun OptionChips(choices: List<String>, selected: String, onSelected: (String) -> Unit) {
  Row(
    modifier = Modifier.horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    choices.forEach { choice ->
      AssistChip(
        onClick = { onSelected(choice) },
        label = { Text(choice) },
        leadingIcon =
          if (choice == selected) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
          } else null,
      )
    }
  }
}

@Composable
private fun StoryListCard(
  story: Story,
  onPlay: () -> Unit,
  onFavorite: () -> Unit,
  onDelete: () -> Unit,
  onRegenerate: () -> Unit,
  onExportText: () -> Unit,
  onExportJson: () -> Unit,
  allowDelete: Boolean,
) {
  StorySectionCard(title = story.title) {
    Text("${story.ageRange} · ${story.storyType} · ${story.durationMinutes} 分钟")
    Text(story.summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text("播放 ${story.playCount} 次 · ${if (story.isFavorite) "已收藏" else "未收藏"}")
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
      Button(onClick = onPlay) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("播放")
      }
      OutlinedButton(onClick = onRegenerate) {
        Icon(Icons.Rounded.Refresh, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("再创作")
      }
      IconButton(onClick = onFavorite) {
        Icon(if (story.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder, contentDescription = "收藏")
      }
    }
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
      OutlinedButton(onClick = onExportText) { Text("导出 TXT") }
      OutlinedButton(onClick = onExportJson) { Text("导出 JSON") }
      IconButton(enabled = allowDelete, onClick = onDelete) {
        Icon(Icons.Rounded.Delete, contentDescription = "删除")
      }
    }
  }
}

@Composable
private fun ModelCard(
  model: Model,
  status: ModelDownloadStatus,
  isDefault: Boolean,
  allowDownload: Boolean,
  onDownload: () -> Unit,
  onDelete: () -> Unit,
  onDefault: () -> Unit,
) {
  val downloaded = status.status == ModelDownloadStatusType.SUCCEEDED
  StorySectionCard(title = model.displayName.ifBlank { model.name }) {
    Text(model.info.ifBlank { "适合本地故事生成，可离线运行。" }, maxLines = 3)
    Text("大小：${formatBytes(model.totalBytes.takeIf { it > 0 } ?: model.sizeInBytes)}")
    Text("状态：${modelStatusLabel(status)}")
    if (status.status == ModelDownloadStatusType.IN_PROGRESS && status.totalBytes > 0) {
      LinearProgressIndicator(
        progress = { (status.receivedBytes.toFloat() / status.totalBytes.toFloat()).coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth(),
      )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      if (!downloaded) {
        Button(enabled = allowDownload, onClick = onDownload) {
          Icon(Icons.Rounded.Download, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("下载")
        }
      } else {
        Button(onClick = onDefault) { Text(if (isDefault) "默认模型" else "设为默认") }
        OutlinedButton(onClick = onDelete) { Text("删除") }
      }
    }
    if (!allowDownload) {
      Text("家长设置已关闭模型下载。", color = MaterialTheme.colorScheme.error)
    }
  }
}

@Composable
private fun ParentGateCard(title: String, onVerified: () -> Unit) {
  var answer by rememberSaveable { mutableStateOf("") }
  var error by rememberSaveable { mutableStateOf(false) }
  ElevatedCard(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth().padding(24.dp)) {
    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Lock, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      }
      Text("请输入 8 + 6 的答案")
      OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("答案") })
      if (error) Text("答案不对，请家长再试一次。", color = MaterialTheme.colorScheme.error)
      Button(
        onClick = {
          if (answer.trim() == "14") onVerified() else error = true
        },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("进入")
      }
    }
  }
}

@Composable
private fun SettingsSwitchCard(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  StorySectionCard(title = title) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(if (checked) "已开启" else "已关闭", modifier = Modifier.weight(1f))
      Switch(checked = checked, onCheckedChange = onChange)
    }
  }
}

@Composable
private fun BedtimeWindowCard(
  settings: ParentSettings,
  onStartChange: (String) -> Unit,
  onEndChange: (String) -> Unit,
) {
  StorySectionCard(title = "睡前时段") {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      OutlinedTextField(
        value = settings.bedtimeStartTime,
        onValueChange = onStartChange,
        label = { Text("开始") },
        placeholder = { Text("20:30") },
        modifier = Modifier.weight(1f),
        singleLine = true,
      )
      OutlinedTextField(
        value = settings.bedtimeEndTime,
        onValueChange = onEndChange,
        label = { Text("结束") },
        placeholder = { Text("22:00") },
        modifier = Modifier.weight(1f),
        singleLine = true,
      )
    }
  }
}

@Composable
private fun SpeechRateCard(settings: ParentSettings, onChange: (Float) -> Unit) {
  StorySectionCard(title = "默认朗读语速") {
    Text("%.1f".format(settings.ttsSpeechRate))
    Slider(
      value = settings.ttsSpeechRate,
      onValueChange = onChange,
      valueRange = 0.5f..1.5f,
    )
  }
}

@Composable
private fun BlockedWordsCard(
  settings: ParentSettings,
  onAdd: (String) -> Unit,
  onRemove: (String) -> Unit,
) {
  var word by rememberSaveable { mutableStateOf("") }
  StorySectionCard(title = "禁用词设置") {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(value = word, onValueChange = { word = it }, label = { Text("禁用词") }, modifier = Modifier.weight(1f))
      Button(
        onClick = {
          onAdd(word)
          word = ""
        }
      ) {
        Text("添加")
      }
    }
    OptionChips(choices = settings.blockedWords, selected = "", onSelected = onRemove)
  }
}

@Composable
private fun DisabledThemesCard(
  settings: ParentSettings,
  onAdd: (String) -> Unit,
  onRemove: (String) -> Unit,
) {
  var theme by rememberSaveable { mutableStateOf("") }
  StorySectionCard(title = "禁用主题") {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(value = theme, onValueChange = { theme = it }, label = { Text("主题关键词") }, modifier = Modifier.weight(1f))
      Button(
        onClick = {
          onAdd(theme)
          theme = ""
        }
      ) {
        Text("添加")
      }
    }
    OptionChips(choices = settings.disabledThemes, selected = "", onSelected = onRemove)
  }
}

@Composable
private fun ParentStatsCard(
  stories: List<Story>,
  historyCount: Int,
  todayListeningMinutes: Int,
  todayGeneratedCount: Int,
  todayPlayedCount: Int,
  dailyLimitMinutes: Int,
) {
  val favoriteCount = stories.count { it.isFavorite }
  val progress =
    if (dailyLimitMinutes <= 0) 0f
    else (todayListeningMinutes.toFloat() / dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)
  StorySectionCard(title = "智能使用统计") {
    Text("今日收听 $todayListeningMinutes / $dailyLimitMinutes 分钟")
    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
    Text("今日生成 $todayGeneratedCount 个 · 今日播放 $todayPlayedCount 次")
    Text("本机故事 ${stories.size} 个 · 收藏 $favoriteCount 个 · 历史记录 $historyCount 条")
  }
}

@Composable
private fun EmptyStoryState(message: String) {
  Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
    Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

private fun modelStatusLabel(status: ModelDownloadStatus): String =
  when (status.status) {
    ModelDownloadStatusType.NOT_DOWNLOADED -> "未下载"
    ModelDownloadStatusType.PARTIALLY_DOWNLOADED -> "下载未完成"
    ModelDownloadStatusType.IN_PROGRESS -> "下载中"
    ModelDownloadStatusType.UNZIPPING -> "解压中"
    ModelDownloadStatusType.SUCCEEDED -> "已下载"
    ModelDownloadStatusType.FAILED -> "下载失败"
  }

private fun formatBytes(bytes: Long): String {
  if (bytes <= 0) return "未知"
  val mb = bytes / 1024.0 / 1024.0
  return if (mb > 1024) "%.1f GB".format(mb / 1024.0) else "%.0f MB".format(mb)
}

private fun storyExportText(story: Story): String =
  buildString {
    val content = StoryTextCleaner.cleanForStory(story.content, titleToRemove = story.title)
    appendLine(story.title)
    appendLine()
    appendLine("摘要：${story.summary}")
    appendLine("适龄：${story.ageRange}")
    appendLine("类型：${story.storyType}")
    appendLine("主题：${story.theme}")
    appendLine("主角：${story.protagonist}")
    appendLine("时长：${story.durationMinutes} 分钟")
    appendLine()
    appendLine(content)
    appendLine()
    if (story.interactionQuestions.isNotEmpty()) {
      appendLine("亲子互动：")
      story.interactionQuestions.forEach { appendLine("- $it") }
      appendLine()
    }
    appendLine("成长点：${story.moral}")
  }

private fun shareStory(context: Context, subject: String, body: String, chooserTitle: String) {
  val shareIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, subject)
      putExtra(Intent.EXTRA_TEXT, body)
    }
  context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
}

private fun recommendedStory(stories: List<Story>, settings: ParentSettings): Story? {
  if (stories.isEmpty()) return null
  val ageMatched = stories.filter { it.ageRange == settings.childAgeRange.label }
  val candidates = if (ageMatched.isNotEmpty()) ageMatched else stories
  val bedtimeStory =
    if (settings.bedtimeModeEnabled) {
      candidates.firstOrNull { it.storyType.contains("睡前") || it.theme.contains("睡前") }
    } else {
      null
    }
  return bedtimeStory
    ?: candidates
      .sortedWith(compareByDescending<Story> { it.isFavorite }.thenByDescending { it.playCount }.thenByDescending { it.updatedAt })
      .firstOrNull()
}

private fun storyMatchesQuery(story: Story, query: String): Boolean {
  val clean = query.trim()
  if (clean.isBlank()) return true
  val searchable =
    listOf(
        story.title,
        story.summary,
        story.theme,
        story.protagonist,
        story.storyType,
        story.ageRange,
        story.keywords.joinToString(" "),
      )
      .joinToString(" ")
  return searchable.contains(clean, ignoreCase = true)
}

private fun sortStories(stories: List<Story>, sortMode: String): List<Story> =
  when (sortMode) {
    "最多播放" -> stories.sortedWith(compareByDescending<Story> { it.playCount }.thenByDescending { it.updatedAt })
    "最短优先" -> stories.sortedWith(compareBy<Story> { it.durationMinutes }.thenByDescending { it.updatedAt })
    "最长优先" -> stories.sortedWith(compareByDescending<Story> { it.durationMinutes }.thenByDescending { it.updatedAt })
    else -> stories.sortedByDescending { it.updatedAt }
  }
