package com.northfield.beatweave.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NovelEntity::class,
        BeatCardEntity::class,
        CharacterNodeEntity::class,
        CharacterEdgeEntity::class,
        WordSprintEntity::class,
        ProjectSnapshotEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BeatWeaveDatabase : RoomDatabase() {
    abstract fun beatWeaveDao(): BeatWeaveDao

    companion object {
        @Volatile
        private var instance: BeatWeaveDatabase? = null

        fun getInstance(context: Context): BeatWeaveDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BeatWeaveDatabase::class.java,
                    "beatweave.db",
                ).build().also { instance = it }
            }
    }
}
