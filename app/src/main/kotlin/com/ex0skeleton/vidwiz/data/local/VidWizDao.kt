package com.ex0skeleton.vidwiz.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ex0skeleton.vidwiz.data.model.ImportedFolderEntity
import com.ex0skeleton.vidwiz.data.model.PlaylistEntity
import com.ex0skeleton.vidwiz.data.model.PlaylistVideoCrossRef
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VidWizDao {

  // Folders
  @Query("SELECT * FROM imported_folders ORDER BY displayName COLLATE NOCASE ASC")
  fun observeFolders(): Flow<List<ImportedFolderEntity>>

  @Query("SELECT * FROM imported_folders ORDER BY displayName COLLATE NOCASE ASC")
  suspend fun getAllFolders(): List<ImportedFolderEntity>

  @Query("SELECT * FROM imported_folders WHERE id = :id LIMIT 1")
  suspend fun getFolderById(id: Long): ImportedFolderEntity?

  @Query("SELECT * FROM imported_folders WHERE treeUri = :treeUri LIMIT 1")
  suspend fun getFolderByUri(treeUri: String): ImportedFolderEntity?

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertFolder(folder: ImportedFolderEntity): Long

  @Query("UPDATE imported_folders SET videoCount = :count, totalDurationMs = :totalDurationMs WHERE id = :folderId")
  suspend fun updateFolderStats(folderId: Long, count: Int, totalDurationMs: Long)

  @Query("UPDATE imported_folders SET lastOpenedAtMillis = :timestamp WHERE id = :folderId")
  suspend fun touchFolderOpened(folderId: Long, timestamp: Long = System.currentTimeMillis())

  @Delete
  suspend fun deleteFolder(folder: ImportedFolderEntity)

  @Query("DELETE FROM imported_folders WHERE id = :folderId")
  suspend fun deleteFolderById(folderId: Long)

  // Videos
  @Query("SELECT * FROM videos ORDER BY title COLLATE NOCASE ASC")
  fun observeAllVideos(): Flow<List<VideoItemEntity>>

  @Query("SELECT * FROM videos WHERE folderId = :folderId ORDER BY title COLLATE NOCASE ASC")
  fun observeVideosInFolder(folderId: Long): Flow<List<VideoItemEntity>>

  @Query("SELECT * FROM videos WHERE folderId = :folderId")
  suspend fun getVideosInFolder(folderId: Long): List<VideoItemEntity>

  @Query("SELECT * FROM videos WHERE id = :videoId LIMIT 1")
  suspend fun getVideoById(videoId: Long): VideoItemEntity?

  @Query("SELECT * FROM videos WHERE uri = :uri LIMIT 1")
  suspend fun getVideoByUri(uri: String): VideoItemEntity?

  @Query("SELECT * FROM videos WHERE isFavorite = 1 ORDER BY title COLLATE NOCASE ASC")
  fun observeFavorites(): Flow<List<VideoItemEntity>>

  @Query("SELECT * FROM videos WHERE lastPlayedAtMillis > 0 ORDER BY lastPlayedAtMillis DESC")
  fun observeHistory(): Flow<List<VideoItemEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertVideo(video: VideoItemEntity): Long

  @Query(
    """
    UPDATE videos SET
      title = :title,
      fileName = :fileName,
      sizeBytes = :sizeBytes,
      lastModifiedMs = :lastModifiedMs,
      mimeType = :mimeType,
      durationMs = CASE WHEN :durationMs > 0 THEN :durationMs ELSE durationMs END,
      width = CASE WHEN :width > 0 THEN :width ELSE width END,
      height = CASE WHEN :height > 0 THEN :height ELSE height END
    WHERE id = :id
    """
  )
  suspend fun updateVideoMetadata(
    id: Long,
    title: String,
    fileName: String,
    sizeBytes: Long,
    lastModifiedMs: Long,
    mimeType: String,
    durationMs: Long,
    width: Int,
    height: Int,
  )

  @Query("UPDATE videos SET durationMs = :durationMs, width = :width, height = :height, thumbnailPath = :thumbnailPath WHERE id = :id")
  suspend fun updateVideoThumbnailAndInfo(id: Long, durationMs: Long, width: Int, height: Int, thumbnailPath: String?)

  @Query("UPDATE videos SET lastPositionMs = :positionMs, lastPlayedAtMillis = :playedAt, isWatched = :isWatched WHERE id = :id")
  suspend fun updatePlaybackProgress(id: Long, positionMs: Long, playedAt: Long, isWatched: Boolean)

  @Query("UPDATE videos SET lastPositionMs = :positionMs, lastPlayedAtMillis = :playedAt, isWatched = :isWatched WHERE uri = :uri")
  suspend fun updatePlaybackProgressByUri(uri: String, positionMs: Long, playedAt: Long, isWatched: Boolean)

  @Query("UPDATE videos SET playCount = playCount + 1, lastPlayedAtMillis = :playedAt WHERE id = :id")
  suspend fun incrementPlayCount(id: Long, playedAt: Long = System.currentTimeMillis())

  @Query("UPDATE videos SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun setFavorite(id: Long, isFavorite: Boolean)

  @Query("UPDATE videos SET isWatched = :isWatched, lastPositionMs = CASE WHEN :isWatched = 1 THEN 0 ELSE lastPositionMs END WHERE id = :id")
  suspend fun setWatched(id: Long, isWatched: Boolean)

  @Query("UPDATE videos SET isWatched = 0, lastPositionMs = 0 WHERE id = :id")
  suspend fun resetProgress(id: Long)

  @Query("UPDATE videos SET lastPlayedAtMillis = 0, lastPositionMs = 0, isWatched = 0")
  suspend fun clearWatchHistory()

  @Query("UPDATE videos SET thumbnailPath = NULL")
  suspend fun clearThumbnailPaths()

  @Query("DELETE FROM videos WHERE id = :id")
  suspend fun deleteVideoById(id: Long)

  @Query("DELETE FROM videos WHERE folderId = :folderId AND uri NOT IN (:keptUris)")
  suspend fun pruneMissingVideos(folderId: Long, keptUris: List<String>)

  // Playlists
  @Query("SELECT * FROM playlists ORDER BY createdAtMillis DESC")
  fun observePlaylists(): Flow<List<PlaylistEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlaylist(playlist: PlaylistEntity): Long

  @Query("UPDATE playlists SET name = :name WHERE id = :id")
  suspend fun renamePlaylist(id: Long, name: String)

  @Query("DELETE FROM playlists WHERE id = :id")
  suspend fun deletePlaylistById(id: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun addVideoToPlaylist(crossRef: PlaylistVideoCrossRef)

  @Query("DELETE FROM playlist_videos WHERE playlistId = :playlistId AND videoId = :videoId")
  suspend fun removeVideoFromPlaylist(playlistId: Long, videoId: Long)

  @Query(
    """
    SELECT v.* FROM videos v
    INNER JOIN playlist_videos pv ON pv.videoId = v.id
    WHERE pv.playlistId = :playlistId
    ORDER BY pv.position ASC, pv.addedAtMillis ASC
    """
  )
  fun observeVideosInPlaylist(playlistId: Long): Flow<List<VideoItemEntity>>

  @Query("SELECT * FROM playlist_videos")
  fun observeAllPlaylistRefs(): Flow<List<PlaylistVideoCrossRef>>

  @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM playlist_videos WHERE playlistId = :playlistId")
  suspend fun nextPlaylistPosition(playlistId: Long): Int
}
