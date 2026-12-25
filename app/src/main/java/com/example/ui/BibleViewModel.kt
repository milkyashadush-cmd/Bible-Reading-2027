package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppPreferences
import com.example.data.BiblePlanRepository
import com.example.data.BookDevotional
import com.example.data.DayProgressEntity
import com.example.data.LanguageMode
import com.example.data.PlanFilter
import com.example.data.PlanStats
import com.example.data.PrayerEntryEntity
import com.example.data.PreferencesManager
import com.example.data.ReadingDay
import com.example.data.ThemeMode
import com.example.data.WeekSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val labelEnglish: String, val labelTigrinya: String) {
  TODAY("Today", "ሎሚ"),
  PLAN("Plan", "መደብ"),
  PROGRESS("Progress", "ምዕባለ"),
  JOURNAL("Journal", "ጸሎትን ማስታወሻን"),
}

data class BibleUiState(
  val isLoading: Boolean = true,
  val plan: List<ReadingDay> = emptyList(),
  val devotionals: Map<String, BookDevotional> = emptyMap(),
  val progressMap: Map<Int, DayProgressEntity> = emptyMap(),
  val prayers: List<PrayerEntryEntity> = emptyList(),
  val selectedDayNumber: Int = 1,
  val todayDayNumber: Int = 1,
  val isBeforePlanStart: Boolean = false,
  val stats: PlanStats = PlanStats(),
  val weeks: List<WeekSummary> = emptyList(),
  val preferences: AppPreferences = AppPreferences(),
  val planFilter: PlanFilter = PlanFilter.ALL,
  val planSearchQuery: String = "",
  val toastMessage: String? = null,
) {
  val selectedDay: ReadingDay?
    get() = plan.getOrNull(selectedDayNumber - 1) ?: plan.firstOrNull()

  val selectedProgress: DayProgressEntity?
    get() = progressMap[selectedDayNumber]

  val selectedDevotional: BookDevotional?
    get() = selectedDay?.let { devotionals[it.bookKey] }

  val missedDays: List<ReadingDay>
    get() = plan.filter { day ->
      day.dayNumber < todayDayNumber && progressMap[day.dayNumber]?.isCompleted != true
    }

  val noteEntries: List<Pair<ReadingDay, DayProgressEntity>>
    get() = plan.mapNotNull { day ->
      val p = progressMap[day.dayNumber]
      if (p != null && (p.touchedVerse.isNotBlank() || p.personalNote.isNotBlank())) {
        day to p
      } else {
        null
      }
    }.sortedByDescending { it.second.updatedAtMillis }
}

class BibleViewModel(application: Application) : AndroidViewModel(application) {
  private val db = AppDatabase.getInstance(application)
  private val repository = BiblePlanRepository(application, db.dao())
  private val preferencesManager = PreferencesManager(application)

  private val todayDayNumber = BiblePlanRepository.resolveTodayDayNumber()
  private val beforePlanStart = BiblePlanRepository.isBeforePlanStart()

  private val planData = MutableStateFlow<Pair<List<ReadingDay>, Map<String, BookDevotional>>>(emptyList<ReadingDay>() to emptyMap())
  private val selectedDay = MutableStateFlow(todayDayNumber)
  private val planFilter = MutableStateFlow(PlanFilter.ALL)
  private val planSearch = MutableStateFlow("")
  private val toastMessage = MutableStateFlow<String?>(null)
  private val isLoaded = MutableStateFlow(false)

  val uiState: StateFlow<BibleUiState> = combine(
    combine(planData, isLoaded, selectedDay) { data, loaded, day -> Triple(data, loaded, day) },
    combine(repository.allProgressFlow, repository.allPrayersFlow) { prog, prayers -> prog to prayers },
    preferencesManager.preferencesFlow,
    combine(planFilter, planSearch, toastMessage) { f, q, t -> Triple(f, q, t) },
  ) { (data, loaded, dayNum), (progressList, prayers), prefs, (filter, query, toast) ->
    val (plan, devotionals) = data
    val progressMap = progressList.associateBy { it.dayNumber }
    val stats = BiblePlanRepository.computeStats(plan, progressMap, todayDayNumber)
    val weeks = BiblePlanRepository.buildWeeks(plan, progressMap)
    BibleUiState(
      isLoading = !loaded,
      plan = plan,
      devotionals = devotionals,
      progressMap = progressMap,
      prayers = prayers,
      selectedDayNumber = dayNum,
      todayDayNumber = todayDayNumber,
      isBeforePlanStart = beforePlanStart,
      stats = stats,
      weeks = weeks,
      preferences = prefs,
      planFilter = filter,
      planSearchQuery = query,
      toastMessage = toast,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = BibleUiState(selectedDayNumber = todayDayNumber, todayDayNumber = todayDayNumber),
  )

  init {
    viewModelScope.launch {
      val plan = repository.loadReadingPlan()
      val devotionals = repository.loadDevotionals()
      planData.value = plan to devotionals
      isLoaded.value = true
    }
  }

  fun selectDay(dayNumber: Int) {
    selectedDay.value = dayNumber.coerceIn(1, BiblePlanRepository.TOTAL_DAYS)
  }

  fun nextDay() {
    if (selectedDay.value < BiblePlanRepository.TOTAL_DAYS) {
      selectedDay.value += 1
    }
  }

  fun previousDay() {
    if (selectedDay.value > 1) {
      selectedDay.value -= 1
    }
  }

  fun jumpToToday() {
    selectedDay.value = todayDayNumber
  }

  fun toggleChapter(day: ReadingDay, chapter: Int) {
    viewModelScope.launch {
      repository.toggleChapter(day, chapter)
    }
  }

  fun toggleDayCompleted(day: ReadingDay) {
    viewModelScope.launch {
      val current = uiState.value.progressMap[day.dayNumber]?.isCompleted == true
      repository.setDayCompleted(day, !current)
      toastMessage.value = if (!current) {
        "Day ${day.dayNumber} completed · ሰናይ ንባብ!"
      } else {
        "Day ${day.dayNumber} unmarked"
      }
    }
  }

  fun markDayCompleted(day: ReadingDay) {
    viewModelScope.launch {
      repository.setDayCompleted(day, true)
      toastMessage.value = "Day ${day.dayNumber} completed · ተዛዚሙ!"
    }
  }

  fun saveReflection(dayNumber: Int, touchedVerse: String, personalNote: String) {
    viewModelScope.launch {
      repository.saveReflection(dayNumber, touchedVerse, personalNote)
      toastMessage.value = "Reflection saved offline · ተቐሚጡ ኣሎ"
    }
  }

  fun upsertPrayer(entry: PrayerEntryEntity) {
    viewModelScope.launch {
      repository.upsertPrayer(entry)
      toastMessage.value = "Prayer saved · ጸሎት ተቐሚጡ"
    }
  }

  fun togglePrayerAnswered(entry: PrayerEntryEntity) {
    viewModelScope.launch {
      repository.togglePrayerAnswered(entry)
    }
  }

  fun deletePrayer(id: Int) {
    viewModelScope.launch {
      repository.deletePrayer(id)
    }
  }

  fun setPlanFilter(filter: PlanFilter) {
    planFilter.value = filter
  }

  fun setPlanSearch(query: String) {
    planSearch.value = query
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { preferencesManager.setThemeMode(mode) }
  }

  fun setLanguageMode(mode: LanguageMode) {
    viewModelScope.launch { preferencesManager.setLanguageMode(mode) }
  }

  fun setTextScale(scale: Float) {
    viewModelScope.launch { preferencesManager.setTextScale(scale) }
  }

  fun resetAllProgress() {
    viewModelScope.launch {
      repository.resetAllProgress()
      toastMessage.value = "Reading progress cleared"
    }
  }

  fun clearToast() {
    toastMessage.value = null
  }
}
