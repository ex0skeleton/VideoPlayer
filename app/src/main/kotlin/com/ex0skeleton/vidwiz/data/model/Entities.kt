package com.ex0skeleton.vidwiz.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "imported_folders",
  indices = [Index(value = ["treeUri"], unique = true)],
)
data class ImportedFolderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val treeUri: String,
  val displayName: String,
  val addedAtMillis: Long = System.currentTimeMillis(),
  val lastOpenedAtMillis: Long = 0L,
  val videoCount: Int = 0,
  val totalDurationMs: Long = 0L,
)

@Entity(
  tableName = "videos",
  foreignKeys = [
    ForeignKey(
      entity = ImportedFolderEntity::class,
      parentColumns = ["id"],
      childColumns = ["folderId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [
    Index(value = ["folderId"]),
    Index(value = ["uri"], unique = true),
  ],
)
data class VideoItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val folderId: Long,
  val uri: String,
  val fileName: String,
  val title: String,
  val mimeType: String = "video/*",
  val sizeBytes: Long = 0L,
  val durationMs: Long = 0L,
  val width: Int = 0,
  val height: Int = 0,
  val lastModifiedMs: Long = 0L,
  val addedAtMillis: Long = System.currentTimeMillis(),
  val lastPositionMs: Long = 0L,
  val lastPlayedAtMillis: Long = 0L,
  val playCount: Int = 0,
  val isFavorite: Boolean = false,
  val isWatched: Boolean = false,
  val thumbnailPath: String? = null,
) {
  val watchProgressFraction: Float
    get() = when {
      isWatched -> 1f
      durationMs <= 0L || lastPositionMs <= 0L -> 0f
      else -> (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "playlist_videos",
  primaryKeys = ["playlistId", "videoId"],
  foreignKeys = [
    ForeignKey(
      entity = PlaylistEntity::class,
      parentColumns = ["id"],
      childColumns = ["playlistId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = VideoItemEntity::class,
      parentColumns = ["id"],
      childColumns = ["videoId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index("videoId")],
)
data class PlaylistVideoCrossRef(
  val playlistId: Long,
  val videoId: Long,
  val position: Int = 0,
  val addedAtMillis: Long = System.currentTimeMillis(),
)

data class FolderWithStats(
  val folder: ImportedFolderEntity,
  val videoCount: Int,
  val watchedCount: Int,
  val totalDurationMs: Long,
  val totalWatchedMs: Long,
) {
  val overallProgress: Float
    get() = if (totalDurationMs <= 0L) 0f else (totalWatchedMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
}

enum class VideoSortOption(val label: String) {
  NAME_ASC("Name (A–Z)"),
  NAME_DESC("Name (Z–A)"),
  DATE_NEWEST("Date (Newest)"),
  DATE_OLDEST("Date (Oldest)"),
  DURATION_LONGEST("Duration (Longest)"),
  DURATION_SHORTEST("Duration (Shortest)"),
  SIZE_LARGEST("Size (Largest)"),
  SIZE_SMALLEST("Size (Smallest)"),
  PROGRESS_HIGH("Most Watched"),
  RECENTLY_PLAYED("Recently Played"),
}

enum class FolderSortOption(val label: String) {
  NAME_ASC("Name (A–Z)"),
  NAME_DESC("Name (Z–A)"),
  DATE_ADDED("Recently Imported"),
  VIDEO_COUNT("Most Videos"),
  RECENTLY_OPENED("Recently Opened"),
}

enum class AppResizeMode(val label: String) {
  FIT("Fit"),
  FILL("Crop"),
  ZOOM("Zoom"),
  STRETCH("Stretch"),
}

enum class RepeatQueueMode(val label: String) {
  OFF("Off"),
  ONE("Repeat One"),
  ALL("Repeat All"),
}
