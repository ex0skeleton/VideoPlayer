package com.ex0skeleton.vidwiz.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ex0skeleton.vidwiz.data.model.ImportedFolderEntity
import com.ex0skeleton.vidwiz.data.model.PlaylistEntity
import com.ex0skeleton.vidwiz.data.model.PlaylistVideoCrossRef
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity

@Database(
  entities = [
    ImportedFolderEntity::class,
    VideoItemEntity::class,
    PlaylistEntity::class,
    PlaylistVideoCrossRef::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class VidWizDatabase : RoomDatabase() {
  abstract fun dao(): VidWizDao

  companion object {
    @Volatile
    private var INSTANCE: VidWizDatabase? = null

    fun get(context: Context): VidWizDatabase = INSTANCE ?: synchronized(this) {
      INSTANCE ?: Room.databaseBuilder(
        context.applicationContext,
        VidWizDatabase::class.java,
        "vidwiz.db",
      )
        .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
        .also { INSTANCE = it }
    }
  }
}
