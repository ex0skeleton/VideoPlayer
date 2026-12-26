package com.ex0skeleton.vidwiz.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.ex0skeleton.vidwiz.data.local.VidWizDao
import com.ex0skeleton.vidwiz.data.model.FolderWithStats
import com.ex0skeleton.vidwiz.data.model.ImportedFolderEntity
import com.ex0skeleton.vidwiz.data.model.PlaylistEntity
import com.ex0skeleton.vidwiz.data.model.PlaylistVideoCrossRef
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.media.ExtractedVideoMeta
import com.ex0skeleton.vidwiz.media.ThumbnailCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

private val VIDEO_EXTENSIONS = setOf(
  "mp4", "mkv", "webm", "avi", "mov", "m4v", "3gp", "flv", "wmv", "ts", "mts", "m2ts", "mpg", "mpeg", "ogv", "vob"
)

class VidWizRepository(
  private val context: Context,
  private val dao: VidWizDao,
  val thumbnailCache: ThumbnailCache,
) {
  val foldersWithStatsFlow: Flow<List<FolderWithStats>> = combine(
    dao.observeFolders(),
    dao.observeAllVideos(),
  ) { folders, videos ->
    val grouped = videos.groupBy { it.folderId }
    folders.map { folder ->
      val list = grouped[folder.id].orEmpty()
      val totalDur = list.sumOf { it.durationMs.coerceAtLeast(0L) }
      val totalWatched = list.sumOf { v ->
        when {
          v.isWatched -> v.durationMs.coerceAtLeast(0L)
          v.durationMs > 0L -> v.lastPositionMs.coerceIn(0L, v.durationMs)
          else -> 0L
        }
      }
      FolderWithStats(
        folder = folder,
        videoCount = list.size,
        watchedCount = list.count { it.isWatched },
        totalDurationMs = totalDur,
        totalWatchedMs = totalWatched,
      )
    }
  }

  val allVideosFlow: Flow<List<VideoItemEntity>> = dao.observeAllVideos()
  val favoritesFlow: Flow<List<VideoItemEntity>> = dao.observeFavorites()
  val historyFlow: Flow<List<VideoItemEntity>> = dao.observeHistory()
  val playlistsFlow: Flow<List<PlaylistEntity>> = dao.observePlaylists()
  val allPlaylistRefsFlow: Flow<List<PlaylistVideoCrossRef>> = dao.observeAllPlaylistRefs()

  fun observeVideosInFolder(folderId: Long): Flow<List<VideoItemEntity>> =
    dao.observeVideosInFolder(folderId)

  fun observeVideosInPlaylist(playlistId: Long): Flow<List<VideoItemEntity>> =
    dao.observeVideosInPlaylist(playlistId)

  suspend fun importFolder(treeUri: Uri, includeSubfolders: Boolean = true): Result<ImportedFolderEntity> =
    withContext(Dispatchers.IO) {
      runCatching {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            treeUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        val rootDoc = DocumentFile.fromTreeUri(context, treeUri)
          ?: error("Could not access selected folder.")
        val displayName = rootDoc.name?.takeIf { it.isNotBlank() }
          ?: treeUri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/')
          ?: "Imported Folder"

        val existing = dao.getFolderByUri(treeUri.toString())
        val folderId = existing?.id ?: dao.insertFolder(
          ImportedFolderEntity(
            treeUri = treeUri.toString(),
            displayName = displayName,
          )
        ).let { if (it > 0L) it else dao.getFolderByUri(treeUri.toString())!!.id }

        scanFolderInternal(folderId, rootDoc, includeSubfolders)
        dao.getFolderById(folderId)!!
      }
    }

  suspend fun rescanFolder(folderId: Long, includeSubfolders: Boolean = true): Result<Int> =
    withContext(Dispatchers.IO) {
      runCatching {
        val folder = dao.getFolderById(folderId) ?: error("Folder not found")
        val rootDoc = DocumentFile.fromTreeUri(context, Uri.parse(folder.treeUri))
          ?: error("Folder access expired. Please re-import.")
        scanFolderInternal(folderId, rootDoc, includeSubfolders)
      }
    }

  suspend fun rescanAllFolders(includeSubfolders: Boolean = true) = withContext(Dispatchers.IO) {
    dao.getAllFolders().forEach { folder ->
      runCatching {
        val rootDoc = DocumentFile.fromTreeUri(context, Uri.parse(folder.treeUri)) ?: return@runCatching
        scanFolderInternal(folder.id, rootDoc, includeSubfolders)
      }
    }
  }

  private suspend fun scanFolderInternal(
    folderId: Long,
    rootDoc: DocumentFile,
    includeSubfolders: Boolean,
  ): Int {
    val foundDocs = mutableListOf<DocumentFile>()
    fun walk(dir: DocumentFile, depth: Int) {
      if (depth > 4) return
      dir.listFiles().forEach { child ->
        if (child.isDirectory && includeSubfolders) {
          walk(child, depth + 1)
        } else if (child.isFile && isVideoDocument(child)) {
          foundDocs += child
        }
      }
    }
    walk(rootDoc, 0)

    val keptUris = mutableListOf<String>()
    val existingByUri = dao.getVideosInFolder(folderId).associateBy { it.uri }

    for (doc in foundDocs) {
      val uriStr = doc.uri.toString()
      keptUris += uriStr
      val fileName = doc.name ?: resolveFileName(doc.uri) ?: "Video"
      val title = Formatters.stripExtension(fileName)
      val size = doc.length().coerceAtLeast(0L)
      val modified = doc.lastModified().coerceAtLeast(0L)
      val mime = doc.type ?: "video/*"

      val prev = existingByUri[uriStr]
      if (prev == null) {
        dao.insertVideo(
          VideoItemEntity(
            folderId = folderId,
            uri = uriStr,
            fileName = fileName,
            title = title,
            mimeType = mime,
            sizeBytes = size,
            lastModifiedMs = modified,
          )
        )
      } else if (prev.sizeBytes != size || prev.lastModifiedMs != modified || prev.fileName != fileName) {
        dao.updateVideoMetadata(
          id = prev.id,
          title = title,
          fileName = fileName,
          sizeBytes = size,
          lastModifiedMs = modified,
          mimeType = mime,
          durationMs = prev.durationMs,
          width = prev.width,
          height = prev.height,
        )
      }
    }

    if (keptUris.isNotEmpty()) {
      dao.pruneMissingVideos(folderId, keptUris)
    } else {
      dao.getVideosInFolder(folderId).forEach { dao.deleteVideoById(it.id) }
    }

    val updatedList = dao.getVideosInFolder(folderId)
    dao.updateFolderStats(
      folderId = folderId,
      count = updatedList.size,
      totalDurationMs = updatedList.sumOf { it.durationMs.coerceAtLeast(0L) },
    )
    return updatedList.size
  }

  private fun isVideoDocument(doc: DocumentFile): Boolean {
    val mime = doc.type.orEmpty().lowercase()
    if (mime.startsWith("video/")) return true
    val name = doc.name.orEmpty().lowercase()
    val ext = name.substringAfterLast('.', "")
    return ext in VIDEO_EXTENSIONS
  }

  private fun resolveFileName(uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
      if (c.moveToFirst()) {
        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0) c.getString(idx) else null
      } else null
    }
  }.getOrNull()

  suspend fun saveThumbnailAndMeta(videoId: Long, meta: ExtractedVideoMeta) {
    val existing = dao.getVideoById(videoId) ?: return
    dao.updateVideoThumbnailAndInfo(
      id = videoId,
      durationMs = if (meta.durationMs > 0L) meta.durationMs else existing.durationMs,
      width = if (meta.width > 0) meta.width else existing.width,
      height = if (meta.height > 0) meta.height else existing.height,
      thumbnailPath = meta.thumbnailPath ?: existing.thumbnailPath,
    )
    // Refresh folder duration sum lazily
    val all = dao.getVideosInFolder(existing.folderId)
    dao.updateFolderStats(
      folderId = existing.folderId,
      count = all.size,
      totalDurationMs = all.sumOf { it.durationMs.coerceAtLeast(0L) },
    )
  }

  suspend fun removeFolder(folderId: Long) = withContext(Dispatchers.IO) {
    val folder = dao.getFolderById(folderId) ?: return@withContext
    runCatching {
      context.contentResolver.releasePersistableUriPermission(
        Uri.parse(folder.treeUri),
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    }
    dao.deleteFolderById(folderId)
  }

  suspend fun touchFolderOpened(folderId: Long) = dao.touchFolderOpened(folderId)

  suspend fun saveProgressByUri(uri: String, positionMs: Long, durationMs: Long) {
    val isWatched = durationMs > 5_000L && positionMs >= (durationMs * 0.94f).toLong()
    val savedPos = if (isWatched) 0L else positionMs.coerceAtLeast(0L)
    dao.updatePlaybackProgressByUri(
      uri = uri,
      positionMs = savedPos,
      playedAt = System.currentTimeMillis(),
      isWatched = isWatched,
    )
  }

  suspend fun markVideoStarted(videoId: Long) = dao.incrementPlayCount(videoId)

  suspend fun toggleFavorite(videoId: Long, isFavorite: Boolean) = dao.setFavorite(videoId, isFavorite)

  suspend fun setWatched(videoId: Long, watched: Boolean) = dao.setWatched(videoId, watched)

  suspend fun resetProgress(videoId: Long) = dao.resetProgress(videoId)

  suspend fun clearWatchHistory() = dao.clearWatchHistory()

  suspend fun clearThumbnailCache() = withContext(Dispatchers.IO) {
    thumbnailCache.clearAll()
    dao.clearThumbnailPaths()
  }

  suspend fun createPlaylist(name: String): Long =
    dao.insertPlaylist(PlaylistEntity(name = name.trim()))

  suspend fun renamePlaylist(id: Long, name: String) =
    dao.renamePlaylist(id, name.trim())

  suspend fun deletePlaylist(id: Long) = dao.deletePlaylistById(id)

  suspend fun addVideoToPlaylist(playlistId: Long, videoId: Long) {
    val nextPos = dao.nextPlaylistPosition(playlistId)
    dao.addVideoToPlaylist(
      PlaylistVideoCrossRef(playlistId = playlistId, videoId = videoId, position = nextPos)
    )
  }

  suspend fun removeVideoFromPlaylist(playlistId: Long, videoId: Long) =
    dao.removeVideoFromPlaylist(playlistId, videoId)

  suspend fun getVideoByUri(uri: String): VideoItemEntity? = dao.getVideoByUri(uri)
}
