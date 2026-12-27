package com.dayora.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class DayoraConverters {
    @TypeConverter fun fromPriority(v: TaskPriority): String = v.name
    @TypeConverter fun toPriority(v: String): TaskPriority = runCatching { TaskPriority.valueOf(v) }.getOrDefault(TaskPriority.NORMAL)
    @TypeConverter fun fromCategory(v: TaskCategory): String = v.name
    @TypeConverter fun toCategory(v: String): TaskCategory = runCatching { TaskCategory.valueOf(v) }.getOrDefault(TaskCategory.OTHER)
    @TypeConverter fun fromRecurrence(v: RecurrenceType): String = v.name
    @TypeConverter fun toRecurrence(v: String): RecurrenceType = runCatching { RecurrenceType.valueOf(v) }.getOrDefault(RecurrenceType.NONE)
    @TypeConverter fun fromGoalLevel(v: GoalLevel): String = v.name
    @TypeConverter fun toGoalLevel(v: String): GoalLevel = runCatching { GoalLevel.valueOf(v) }.getOrDefault(GoalLevel.DAILY)
    @TypeConverter fun fromEventType(v: EventType): String = v.name
    @TypeConverter fun toEventType(v: String): EventType = runCatching { EventType.valueOf(v) }.getOrDefault(EventType.PERSONAL)
}

@Database(
    entities = [
        TaskEntity::class,
        GoalEntity::class,
        MilestoneEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        FocusSessionEntity::class,
        JournalEntryEntity::class,
        ImportantEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DayoraConverters::class)
abstract class DayoraDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun goalDao(): GoalDao
    abstract fun habitDao(): HabitDao
    abstract fun focusDao(): FocusDao
    abstract fun journalDao(): JournalDao
    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: DayoraDatabase? = null

        fun getInstance(context: Context): DayoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DayoraDatabase::class.java,
                    "dayora_db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
