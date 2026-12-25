package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "day_progress")
data class DayProgressEntity(
  @PrimaryKey val dayNumber: Int,
  val isCompleted: Boolean = false,
  val completedChaptersCsv: String = "",
  val touchedVerse: String = "",
  val personalNote: String = "",
  val completedAtMillis: Long? = null,
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  val checkedChapters: Set<Int>
    get() = if (completedChaptersCsv.isBlank()) {
      emptySet()
    } else {
      completedChaptersCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
}

@Entity(tableName = "prayer_entries")
data class PrayerEntryEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val body: String,
  val category: String = "Prayer",
  val isAnswered: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface BiblePlanDao {
  @Query("SELECT * FROM day_progress ORDER BY dayNumber ASC")
  fun observeAllProgress(): Flow<List<DayProgressEntity>>

  @Query("SELECT * FROM day_progress WHERE dayNumber = :dayNumber LIMIT 1")
  fun observeProgress(dayNumber: Int): Flow<DayProgressEntity?>

  @Query("SELECT * FROM day_progress WHERE dayNumber = :dayNumber LIMIT 1")
  suspend fun getProgress(dayNumber: Int): DayProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgress(entity: DayProgressEntity)

  @Query("DELETE FROM day_progress")
  suspend fun clearAllProgress()

  @Query("SELECT * FROM prayer_entries ORDER BY isAnswered ASC, updatedAtMillis DESC")
  fun observeAllPrayers(): Flow<List<PrayerEntryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPrayer(entry: PrayerEntryEntity)

  @Query("DELETE FROM prayer_entries WHERE id = :id")
  suspend fun deletePrayer(id: Int)

  @Query("DELETE FROM prayer_entries")
  suspend fun clearAllPrayers()
}

@Database(
  entities = [DayProgressEntity::class, PrayerEntryEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun dao(): BiblePlanDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "daily_bible_2027.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
