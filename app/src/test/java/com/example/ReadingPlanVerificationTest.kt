package com.example

import com.example.data.BiblePlanRepository
import com.example.data.BookDevotional
import com.example.data.DayProgressEntity
import com.example.data.ReadingDay
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class ReadingPlanVerificationTest {
  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private fun loadPlanFromAssets(): List<ReadingDay> {
    val file = File("src/main/assets/reading_plan_2027.json")
    val json = file.readText()
    val type = Types.newParameterizedType(List::class.java, ReadingDay::class.java)
    return moshi.adapter<List<ReadingDay>>(type).fromJson(json).orEmpty()
  }

  private fun loadDevotionalsFromAssets(): Map<String, BookDevotional> {
    val file = File("src/main/assets/book_devotionals.json")
    val json = file.readText()
    val type = Types.newParameterizedType(Map::class.java, String::class.java, BookDevotional::class.java)
    return moshi.adapter<Map<String, BookDevotional>>(type).fromJson(json).orEmpty()
  }

  @Test
  fun readingPlanHasExact364DaysInPdfOrder() {
    val plan = loadPlanFromAssets()
    assertEquals(364, plan.size)
    assertEquals(52, plan.map { it.weekNumber }.toSet().size)

    // Day 1: Romans 1–2 on January 1, 2027
    val day1 = plan.first()
    assertEquals(1, day1.dayNumber)
    assertEquals("2027-01-01", day1.dateIso)
    assertEquals("ሮሜ 1-2", day1.tigrinyaRef)
    assertEquals("Romans 1–2", day1.englishRef)
    assertEquals(listOf(1, 2), day1.chapters)

    // Week 52 Epistles (Day 358): Jude
    val day358 = plan[357]
    assertEquals(52, day358.weekNumber)
    assertEquals("epistles", day358.categoryKey)
    assertEquals("ይሁ", day358.tigrinyaRef)
    assertEquals("Jude", day358.englishRef)

    // Final reading (Day 364): Acts 27–28 on December 30, 2027
    val day364 = plan.last()
    assertEquals(364, day364.dayNumber)
    assertEquals("2027-12-30", day364.dateIso)
    assertEquals("ግብ 27-28", day364.tigrinyaRef)
    assertEquals("Acts 27–28", day364.englishRef)

    // Verify all 66 books and 1,189 chapters
    assertEquals(66, plan.map { it.bookKey }.toSet().size)
    assertEquals(1189, plan.sumOf { it.chapterCount })

    // Verify exact left-to-right column order every week
    val expectedCategories = listOf("epistles", "law", "history", "psalms", "poetry", "prophets", "gospels")
    for (week in 1..52) {
      val weekDays = plan.filter { it.weekNumber == week }
      assertEquals(7, weekDays.size)
      assertEquals(expectedCategories, weekDays.map { it.categoryKey })
    }

    // Verify devotionals exist for every single bookKey
    val devotionals = loadDevotionalsFromAssets()
    assertEquals(66, devotionals.size)
    for (day in plan) {
      assertTrue("Missing devotional for ${day.bookKey}", devotionals.containsKey(day.bookKey))
    }
  }

  @Test
  fun statsAndStreakCalculationWorks() {
    val plan = loadPlanFromAssets()
    val progressMap = mapOf(
      1 to DayProgressEntity(dayNumber = 1, isCompleted = true, completedChaptersCsv = "1,2"),
      2 to DayProgressEntity(dayNumber = 2, isCompleted = true, completedChaptersCsv = "1,2,3"),
      4 to DayProgressEntity(dayNumber = 4, isCompleted = true, completedChaptersCsv = "1,2"),
    )
    val stats = BiblePlanRepository.computeStats(plan, progressMap, referenceDay = 4)
    assertEquals(3, stats.totalCompleted)
    assertEquals(361, stats.remainingDays)
    assertEquals(1, stats.currentStreak)
    assertEquals(2, stats.longestStreak)
    assertEquals(1, stats.missedCount) // Day 3 missed before Day 4
    assertEquals(3, stats.currentWeekCompleted)

    // Date resolution checks
    assertEquals(1, BiblePlanRepository.resolveTodayDayNumber(LocalDate.of(2027, 1, 1)))
    assertEquals(364, BiblePlanRepository.resolveTodayDayNumber(LocalDate.of(2027, 12, 30)))
    assertEquals(1, BiblePlanRepository.resolveTodayDayNumber(LocalDate.of(2026, 12, 25)))
  }
}
