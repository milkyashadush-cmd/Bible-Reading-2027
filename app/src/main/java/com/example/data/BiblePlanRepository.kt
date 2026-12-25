package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class BiblePlanRepository(
  private val context: Context,
  private val dao: BiblePlanDao,
) {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  @Volatile
  private var cachedPlan: List<ReadingDay>? = null

  @Volatile
  private var cachedDevotionals: Map<String, BookDevotional>? = null

  val allProgressFlow: Flow<List<DayProgressEntity>> = dao.observeAllProgress()
  val allPrayersFlow: Flow<List<PrayerEntryEntity>> = dao.observeAllPrayers()

  suspend fun loadReadingPlan(): List<ReadingDay> = withContext(Dispatchers.IO) {
    cachedPlan?.let { return@withContext it }
    val json = context.assets.open("reading_plan_2027.json").bufferedReader().use { it.readText() }
    val listType = Types.newParameterizedType(List::class.java, ReadingDay::class.java)
    val adapter = moshi.adapter<List<ReadingDay>>(listType)
    val list = adapter.fromJson(json).orEmpty().sortedBy { it.dayNumber }
    cachedPlan = list
    list
  }

  suspend fun loadDevotionals(): Map<String, BookDevotional> = withContext(Dispatchers.IO) {
    cachedDevotionals?.let { return@withContext it }
    val json = context.assets.open("book_devotionals.json").bufferedReader().use { it.readText() }
    val mapType = Types.newParameterizedType(
      Map::class.java,
      String::class.java,
      BookDevotional::class.java,
    )
    val adapter = moshi.adapter<Map<String, BookDevotional>>(mapType)
    val map = adapter.fromJson(json).orEmpty()
    cachedDevotionals = map
    map
  }

  suspend fun toggleChapter(day: ReadingDay, chapter: Int) {
    val existing = dao.getProgress(day.dayNumber) ?: DayProgressEntity(dayNumber = day.dayNumber)
    val updated = existing.checkedChapters.toMutableSet()
    if (!updated.add(chapter)) updated.remove(chapter)
    val allChecked = day.chapters.all { it in updated }
    dao.upsertProgress(
      existing.copy(
        completedChaptersCsv = updated.sorted().joinToString(","),
        isCompleted = allChecked,
        completedAtMillis = if (allChecked) (existing.completedAtMillis ?: System.currentTimeMillis()) else null,
        updatedAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun setDayCompleted(day: ReadingDay, completed: Boolean) {
    val existing = dao.getProgress(day.dayNumber) ?: DayProgressEntity(dayNumber = day.dayNumber)
    val csv = if (completed) day.chapters.joinToString(",") else ""
    dao.upsertProgress(
      existing.copy(
        isCompleted = completed,
        completedChaptersCsv = csv,
        completedAtMillis = if (completed) System.currentTimeMillis() else null,
        updatedAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun saveReflection(dayNumber: Int, touchedVerse: String, personalNote: String) {
    val existing = dao.getProgress(dayNumber) ?: DayProgressEntity(dayNumber = dayNumber)
    dao.upsertProgress(
      existing.copy(
        touchedVerse = touchedVerse.trim(),
        personalNote = personalNote.trim(),
        updatedAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun upsertPrayer(entry: PrayerEntryEntity) {
    dao.upsertPrayer(entry.copy(updatedAtMillis = System.currentTimeMillis()))
  }

  suspend fun togglePrayerAnswered(entry: PrayerEntryEntity) {
    dao.upsertPrayer(
      entry.copy(
        isAnswered = !entry.isAnswered,
        updatedAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deletePrayer(id: Int) {
    dao.deletePrayer(id)
  }

  suspend fun resetAllProgress() {
    dao.clearAllProgress()
  }

  companion object {
    val PLAN_START_DATE: LocalDate = LocalDate.of(2027, 1, 1)
    const val TOTAL_DAYS = 364

    /**
     * Maps the device date to a sequential plan day (1..364).
     * Before Jan 1, 2027 it starts gracefully at Day 1; after Dec 30, 2027 it points to Day 364.
     */
    fun resolveTodayDayNumber(today: LocalDate = LocalDate.now()): Int {
      val diff = ChronoUnit.DAYS.between(PLAN_START_DATE, today).toInt() + 1
      return diff.coerceIn(1, TOTAL_DAYS)
    }

    fun isBeforePlanStart(today: LocalDate = LocalDate.now()): Boolean =
      today.isBefore(PLAN_START_DATE)

    fun computeStats(
      plan: List<ReadingDay>,
      progressMap: Map<Int, DayProgressEntity>,
      referenceDay: Int,
    ): PlanStats {
      if (plan.isEmpty()) return PlanStats()
      val completedSet = progressMap.values.filter { it.isCompleted }.map { it.dayNumber }.toSet()
      val totalCompleted = completedSet.size

      // Streak computed backwards from referenceDay (or referenceDay - 1 if today isn't checked yet)
      var currentStreak = 0
      var cursor = if (referenceDay in completedSet) referenceDay else referenceDay - 1
      while (cursor >= 1 && cursor in completedSet) {
        currentStreak++
        cursor--
      }

      // Longest consecutive streak across all 364 days
      var longestStreak = 0
      var run = 0
      for (day in 1..plan.size) {
        if (day in completedSet) {
          run++
          if (run > longestStreak) longestStreak = run
        } else {
          run = 0
        }
      }

      val currentWeek = ((referenceDay - 1) / 7) + 1
      val currentWeekCompleted = plan
        .filter { it.weekNumber == currentWeek }
        .count { it.dayNumber in completedSet }

      val missedCount = plan.count { it.dayNumber < referenceDay && it.dayNumber !in completedSet }

      val totalChapters = plan.sumOf { it.chapterCount }
      val totalChaptersCompleted = plan.sumOf { day ->
        val prog = progressMap[day.dayNumber]
        when {
          prog == null -> 0
          prog.isCompleted -> day.chapterCount
          else -> day.chapters.count { it in prog.checkedChapters }
        }
      }

      val categories = listOf("epistles", "law", "history", "psalms", "poetry", "prophets", "gospels")
      val categoryProgress = categories.map { key ->
        val items = plan.filter { it.categoryKey == key }
        val sample = items.first()
        CategoryProgress(
          key = key,
          titleEnglish = sample.categoryEnglish,
          titleTigrinya = sample.categoryTigrinya,
          completedDays = items.count { it.dayNumber in completedSet },
          totalDays = items.size,
          color = sample.categoryColor,
        )
      }

      return PlanStats(
        totalCompleted = totalCompleted,
        totalDays = plan.size,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        currentWeekNumber = currentWeek,
        currentWeekCompleted = currentWeekCompleted,
        missedCount = missedCount,
        totalChaptersCompleted = totalChaptersCompleted,
        totalChapters = totalChapters,
        categoryProgress = categoryProgress,
      )
    }

    fun buildWeeks(
      plan: List<ReadingDay>,
      progressMap: Map<Int, DayProgressEntity>,
    ): List<WeekSummary> {
      return plan.groupBy { it.weekNumber }.toSortedMap().map { (weekNum, days) ->
        val sortedDays = days.sortedBy { it.columnIndex }
        val first = sortedDays.first()
        val last = sortedDays.last()
        WeekSummary(
          weekNumber = weekNum,
          ethWeekRange = first.ethWeekRange,
          dateRangeLabel = "${first.shortMonthDay()} – ${last.shortMonthDay()}",
          days = sortedDays,
          completedCount = sortedDays.count { progressMap[it.dayNumber]?.isCompleted == true },
        )
      }
    }
  }
}
