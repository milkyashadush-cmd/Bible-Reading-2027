package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CatEpistles
import com.example.ui.theme.CatGospels
import com.example.ui.theme.CatHistory
import com.example.ui.theme.CatLaw
import com.example.ui.theme.CatPoetry
import com.example.ui.theme.CatProphets
import com.example.ui.theme.CatPsalms
import com.squareup.moshi.JsonClass
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@JsonClass(generateAdapter = true)
data class ReadingDay(
  val dayNumber: Int,
  val dateIso: String,
  val weekNumber: Int,
  val columnIndex: Int,
  val categoryKey: String,
  val categoryTigrinya: String,
  val categoryEnglish: String,
  val pdfWeekdayTigrinya: String,
  val ethWeekRange: String,
  val pdfDayLabel: String,
  val tigrinyaRef: String,
  val englishRef: String,
  val englishBook: String,
  val bookKey: String,
  val startChapter: Int,
  val endChapter: Int,
  val isWholeBook: Boolean,
) {
  val chapterCount: Int get() = (endChapter - startChapter + 1).coerceAtLeast(1)

  val chapters: List<Int> get() = (startChapter..endChapter).toList()

  val categoryColor: Color
    get() = when (categoryKey) {
      "epistles" -> CatEpistles
      "law" -> CatLaw
      "history" -> CatHistory
      "psalms" -> CatPsalms
      "poetry" -> CatPoetry
      "prophets" -> CatProphets
      "gospels" -> CatGospels
      else -> CatEpistles
    }

  fun formattedDate(short: Boolean = false): String {
    return try {
      val date = LocalDate.parse(dateIso)
      val pattern = if (short) "MMM d, yyyy" else "EEEE, MMMM d, yyyy"
      date.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
    } catch (_: Exception) {
      dateIso
    }
  }

  fun shortMonthDay(): String {
    return try {
      val date = LocalDate.parse(dateIso)
      date.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH))
    } catch (_: Exception) {
      dateIso
    }
  }

  fun chapterLabelEnglish(chapter: Int): String =
    if (isWholeBook && chapterCount == 1) englishBook else "$englishBook $chapter"

  fun chapterLabelTigrinya(chapter: Int): String {
    if (isWholeBook && chapterCount == 1) return tigrinyaRef
    val base = tigrinyaRef.replace(Regex("\\s+\\d+(?:-\\d+)?$"), "").trim()
    return "$base $chapter"
  }
}

@JsonClass(generateAdapter = true)
data class BookDevotional(
  val bookKey: String,
  val bookNameTigrinya: String,
  val themeEnglish: String,
  val themeTigrinya: String,
  val summaryEnglish: String,
  val summaryTigrinya: String,
  val reflectionEnglish: String,
  val reflectionTigrinya: String,
  val prayerEnglish: String,
  val prayerTigrinya: String,
)

enum class ThemeMode(val label: String, val tigrinyaLabel: String) {
  SYSTEM("System", "ስርዓት"),
  LIGHT("Light", "ብሩህ"),
  DARK("Dark", "ጸልማት"),
}

enum class LanguageMode(val label: String) {
  BILINGUAL("ትግርኛ + English"),
  TIGRINYA("ትግርኛ"),
  ENGLISH("English"),
}

data class CategoryProgress(
  val key: String,
  val titleEnglish: String,
  val titleTigrinya: String,
  val completedDays: Int,
  val totalDays: Int,
  val color: Color,
) {
  val fraction: Float get() = if (totalDays > 0) completedDays.toFloat() / totalDays else 0f
}

data class WeekSummary(
  val weekNumber: Int,
  val ethWeekRange: String,
  val dateRangeLabel: String,
  val days: List<ReadingDay>,
  val completedCount: Int,
) {
  val isComplete: Boolean get() = completedCount == days.size && days.isNotEmpty()
  val fraction: Float get() = if (days.isNotEmpty()) completedCount.toFloat() / days.size else 0f
}

data class PlanStats(
  val totalCompleted: Int = 0,
  val totalDays: Int = 364,
  val currentStreak: Int = 0,
  val longestStreak: Int = 0,
  val currentWeekNumber: Int = 1,
  val currentWeekCompleted: Int = 0,
  val missedCount: Int = 0,
  val totalChaptersCompleted: Int = 0,
  val totalChapters: Int = 1189,
  val categoryProgress: List<CategoryProgress> = emptyList(),
) {
  val remainingDays: Int get() = (totalDays - totalCompleted).coerceAtLeast(0)
  val completionPercent: Int get() = if (totalDays > 0) ((totalCompleted * 100f) / totalDays).toInt() else 0
  val completionFraction: Float get() = if (totalDays > 0) totalCompleted.toFloat() / totalDays else 0f
}

enum class PlanFilter(val labelEnglish: String, val labelTigrinya: String) {
  ALL("All", "ኩሉ"),
  REMAINING("Remaining", "ዝተረፈ"),
  COMPLETED("Done", "ዝተዛዘመ"),
  CATCH_UP("Catch-Up", "ክትድግሞ"),
}
