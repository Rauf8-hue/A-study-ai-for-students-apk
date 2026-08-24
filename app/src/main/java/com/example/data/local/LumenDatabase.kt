package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.ChatDao
import com.example.data.local.dao.FlashcardDao
import com.example.data.local.dao.QuizDao
import com.example.data.local.dao.StudyNoteDao
import com.example.data.local.dao.StudyPlanDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.entities.ChatMessageEntity
import com.example.data.local.entities.ConversationEntity
import com.example.data.local.entities.FlashcardDeckEntity
import com.example.data.local.entities.FlashcardEntity
import com.example.data.local.entities.QuizResultEntity
import com.example.data.local.entities.StudyNoteEntity
import com.example.data.local.entities.StudyPlanEntity
import com.example.data.local.entities.UserProfileEntity

@Database(
    entities = [
        ChatMessageEntity::class,
        ConversationEntity::class,
        StudyNoteEntity::class,
        FlashcardDeckEntity::class,
        FlashcardEntity::class,
        QuizResultEntity::class,
        StudyPlanEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LumenDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun studyNoteDao(): StudyNoteDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun quizDao(): QuizDao
    abstract fun studyPlanDao(): StudyPlanDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: LumenDatabase? = null

        fun getDatabase(context: Context): LumenDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LumenDatabase::class.java,
                    "lumen_study_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
