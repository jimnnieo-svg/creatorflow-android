package com.jimin.creatorflow.data

import android.content.Context
import androidx.room.*

@Database(entities = [ChannelEntity::class, ContentEntity::class, ChecklistEntity::class,
    MediaEntity::class, ReminderEntity::class, MetricEntity::class, OcrImportEntity::class, OcrEvidenceEntity::class], version = 2, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workspace(): WorkspaceDao
    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java,
                "creatorflow_database").addMigrations(Migrations.FROM_1_TO_2).build().also { instance = it }
        }
    }
}
