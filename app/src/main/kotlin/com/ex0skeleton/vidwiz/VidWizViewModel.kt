package com.ex0skeleton.vidwiz

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.ex0skeleton.vidwiz.data.model.AppResizeMode
import com.ex0skeleton.vidwiz.data.model.FolderSortOption
import com.ex0skeleton.vidwiz.data.model.FolderWithStats
import com.ex0skeleton.vidwiz.data.model.PlaylistEntity
import com.ex0skeleton.vidwiz.data.model.PlaylistVideoCrossRef
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.data.model.VideoSortOption
import com.ex0skeleton.vidwiz.data.prefs.PlayerSettings
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.media.ThumbnailCache
import com.ex0skeleton.vidwiz.media.VidWizPlaybackBridge
import com.ex0skeleton.vidwiz.media.VidWizPlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch

class VidWizViewModel(
  app: Application,
  private val container: AppContainer,
) : AndroidViewModel(app) {

  val repository = container.repository
  val thumbnailCache: ThumbnailCache = container.thumbnailCache

  val folders: StateFlow<List<FolderWithStats>> = repository.foldersWithStatsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allVideos: StateFlow<List<VideoItemEntity>> = repository.allVideosFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val favorites: StateFlow<List<VideoItemEntity>> = repository.favoritesFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val history: StateFlow<List<VideoItemEntity>> = repository.historyFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val playlists: StateFlow<List<PlaylistEntity>> = repository.playlistsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val playlistRefs: StateFlow<List<PlaylistVideoCrossRef>> = repository.allPlaylistRefsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val settings: StateFlow<PlayerSettings> = container.settings.settingsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerSettings())

  private val _isScanning = MutableStateFlow(false)
  val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _showPlayerScreen = MutableStateFlow(false)
  val showPlayerScreen: StateFlow<Boolean> = _showPlayerScreen.asStateFlow()

  private val _cacheSizeBytes = MutableStateFlow(thumbnailCache.cacheSizeBytes())
  val cacheSizeBytes: StateFlow<Long> = _cacheSizeBytes.asStateFlow()

  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var mediaController: MediaController? = null

  init {
    connectController()
    // Warm metadata lazily in background so folder totals & thumbnails populate smoothly
    viewModelScope.launch {
      delay(600L)
      val currentSettings = container.settings.settingsFlow.first()
      repository.rescanAllFolders(currentSettings.includeSubfolders)
      _cacheSizeBytes.value = thumbnailCache.cacheSizeBytes()
    }
  }

  private fun connectController() {
    val context = getApplication<Application>()
    val token = SessionToken(context, ComponentName(context, VidWizPlaybackService::class.java))
    val future = MediaController.Builder(context, token).buildAsync()
    controllerFuture = future
    viewModelScope.launch {
      runCatching {
        mediaController = future.await()
      }
    }
  }

  private suspend fun ensurePlayerReady() = VidWizPlaybackBridge.activePlayer ?: run {
    val context = getApplication<Application>()
    val serviceIntent = Intent(context, VidWizPlaybackService::class.java)
    runCatching { ContextCompat.startForegroundService(context, serviceIntent) }
    if (controllerFuture == null) {
      connectController()
    }
    var waited = 0
    while (VidWizPlaybackBridge.activePlayer == null && waited < 40) {
      delay(50L)
      waited++
    }
    VidWizPlaybackBridge.activePlayer
  }

  fun openPlayerScreen() {
    if (VidWizPlaybackBridge.currentVideo.value != null) {
      _showPlayerScreen.value = true
    }
  }

  fun closePlayerScreen() {
    _showPlayerScreen.value = false
  }

  fun dismissMiniPlayer() {
    VidWizPlaybackBridge.activePlayer?.let { p ->
      val uri = p.currentMediaItem?.mediaId
      val pos = p.currentPosition.coerceAtLeast(0L)
      val dur = p.duration.takeIf { it > 0L } ?: 0L
      if (uri != null) {
        viewModelScope.launch { repository.saveProgressByUri(uri, pos, dur) }
      }
      p.stop()
      p.clearMediaItems()
    }
    VidWizPlaybackBridge.clearSession()
    _showPlayerScreen.value = false
    getApplication<Application>().stopService(Intent(getApplication(), VidWizPlaybackService::class.java))
  }

  fun togglePlayPause() {
    val player = VidWizPlaybackBridge.activePlayer ?: return
    if (player.isPlaying) {
      player.pause()
    } else {
      if (player.playbackState == Player.STATE_ENDED) {
        player.seekTo(0L)
      }
      player.play()
    }
  }

  fun playNext() {
    val player = VidWizPlaybackBridge.activePlayer ?: return
    if (player.hasNextMediaItem()) player.seekToNextMediaItem()
  }

  fun playPrevious() {
    val player = VidWizPlaybackBridge.activePlayer ?: return
    if (player.currentPosition > 4_000L || !player.hasPreviousMediaItem()) {
      player.seekTo(0L)
    } else {
      player.seekToPreviousMediaItem()
    }
  }

  fun observeVideosInFolder(folderId: Long): Flow<List<VideoItemEntity>> =
    repository.observeVideosInFolder(folderId)

  fun observeVideosInPlaylist(playlistId: Long): Flow<List<VideoItemEntity>> =
    repository.observeVideosInPlaylist(playlistId)

  fun touchFolderOpened(folderId: Long) {
    viewModelScope.launch { repository.touchFolderOpened(folderId) }
  }

  fun importFolder(treeUri: Uri) {
    viewModelScope.launch {
      _isScanning.value = true
      val res = repository.importFolder(treeUri, settings.value.includeSubfolders)
      _isScanning.value = false
      res.onSuccess { folder ->
        _statusMessage.value = "Imported \"${folder.displayName}\" (${folder.videoCount} videos)"
      }.onFailure { err ->
        _statusMessage.value = err.message ?: "Failed to import folder"
      }
    }
  }

  fun rescanFolder(folderId: Long) {
    viewModelScope.launch {
      _isScanning.value = true
      val res = repository.rescanFolder(folderId, settings.value.includeSubfolders)
      _isScanning.value = false
      res.onSuccess { count ->
        _statusMessage.value = "Synced folder ($count videos)"
      }.onFailure { err ->
        _statusMessage.value = err.message ?: "Could not rescan folder"
      }
    }
  }

  fun rescanAllFolders() {
    viewModelScope.launch {
      _isScanning.value = true
      repository.rescanAllFolders(settings.value.includeSubfolders)
      _isScanning.value = false
      _statusMessage.value = "All folders synced"
    }
  }

  fun removeFolder(folderId: Long) {
    viewModelScope.launch {
      repository.removeFolder(folderId)
      _statusMessage.value = "Folder removed from VidWiz"
    }
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun playVideos(
    queue: List<VideoItemEntity>,
    startIndex: Int,
    folderName: String?,
    shuffle: Boolean = false,
  ) {
    if (queue.isEmpty()) return
    val safeQueue = if (shuffle) queue.shuffled() else queue
    val targetIdx = if (shuffle) 0 else startIndex.coerceIn(0, safeQueue.lastIndex)
    val targetVideo = safeQueue[targetIdx]

    VidWizPlaybackBridge.updateQueueAndFolder(safeQueue, folderName)
    VidWizPlaybackBridge.updateCurrentVideo(targetVideo)
    _showPlayerScreen.value = true

    viewModelScope.launch {
      val player = ensurePlayerReady() ?: run {
        _statusMessage.value = "Playback service unavailable"
        return@launch
      }
      val s = settings.value
      val items = safeQueue.map { VidWizPlaybackBridge.toMediaItem(it, folderName) }
      val startPos = if (s.resumePlayback && !targetVideo.isWatched && targetVideo.lastPositionMs > 1_500L) {
        targetVideo.lastPositionMs
      } else {
        0L
      }
      player.setMediaItems(items, targetIdx, startPos)
      player.setPlaybackSpeed(s.defaultPlaybackSpeed)
      player.repeatMode = if (s.autoPlayNext) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_OFF
      player.prepare()
      player.play()
      repository.markVideoStarted(targetVideo.id)
    }
  }

  fun playExternalUri(uri: Uri) {
    val context = getApplication<Application>()
    val fileName = runCatching {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
      }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Video"

    val synthetic = VideoItemEntity(
      id = -1L,
      folderId = -1L,
      uri = uri.toString(),
      fileName = fileName,
      title = Formatters.stripExtension(fileName),
      mimeType = context.contentResolver.getType(uri) ?: "video/*",
    )
    playVideos(listOf(synthetic), 0, "External Video")
  }

  fun jumpToQueueIndex(index: Int) {
    val player = VidWizPlaybackBridge.activePlayer ?: return
    val list = VidWizPlaybackBridge.queue.value
    if (index !in list.indices) return
    val video = list[index]
    val s = settings.value
    val startPos = if (s.resumePlayback && !video.isWatched && video.lastPositionMs > 1_500L) {
      video.lastPositionMs
    } else 0L
    player.seekTo(index, startPos)
    player.play()
    VidWizPlaybackBridge.updateCurrentVideo(video)
    if (video.id > 0L) {
      viewModelScope.launch { repository.markVideoStarted(video.id) }
    }
  }

  fun playNextInQueue(video: VideoItemEntity) {
    val player = VidWizPlaybackBridge.activePlayer
    if (player == null || player.mediaItemCount == 0) {
      playVideos(listOf(video), 0, "Queue")
      return
    }
    val nextIdx = (player.currentMediaItemIndex + 1).coerceAtMost(player.mediaItemCount)
    val item = VidWizPlaybackBridge.toMediaItem(video, VidWizPlaybackBridge.currentFolderName.value)
    player.addMediaItem(nextIdx, item)
    val updated = VidWizPlaybackBridge.queue.value.toMutableList()
    updated.add(nextIdx.coerceAtMost(updated.size), video)
    VidWizPlaybackBridge.updateQueueAndFolder(updated, VidWizPlaybackBridge.currentFolderName.value)
    _statusMessage.value = "Queued next: ${video.title}"
  }

  fun loadExternalSubtitle(subtitleUri: Uri) {
    val video = VidWizPlaybackBridge.currentVideo.value ?: return
    val player = VidWizPlaybackBridge.activePlayer ?: return
    val context = getApplication<Application>()
    val label = runCatching {
      context.contentResolver.query(subtitleUri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
      }
    }.getOrNull() ?: "External Subtitle"
    val idx = player.currentMediaItemIndex
    val pos = player.currentPosition
    val wasPlaying = player.isPlaying
    val newItem = VidWizPlaybackBridge.attachExternalSubtitle(video, subtitleUri, label)
    player.replaceMediaItem(idx, newItem)
    player.seekTo(idx, pos)
    if (wasPlaying) player.play()
    _statusMessage.value = "Loaded subtitle: $label"
  }

  fun toggleFavorite(video: VideoItemEntity) {
    if (video.id <= 0L) return
    val next = !video.isFavorite
    viewModelScope.launch {
      repository.toggleFavorite(video.id, next)
      if (VidWizPlaybackBridge.currentVideo.value?.id == video.id) {
        VidWizPlaybackBridge.updateCurrentVideo(video.copy(isFavorite = next))
      }
    }
  }

  fun setWatched(video: VideoItemEntity, watched: Boolean) {
    if (video.id <= 0L) return
    viewModelScope.launch { repository.setWatched(video.id, watched) }
  }

  fun resetProgress(video: VideoItemEntity) {
    if (video.id <= 0L) return
    viewModelScope.launch { repository.resetProgress(video.id) }
  }

  fun createPlaylist(name: String, initialVideoId: Long? = null) {
    if (name.isBlank()) return
    viewModelScope.launch {
      val id = repository.createPlaylist(name)
      if (initialVideoId != null && initialVideoId > 0L) {
        repository.addVideoToPlaylist(id, initialVideoId)
      }
      _statusMessage.value = "Created playlist \"$name\""
    }
  }

  fun renamePlaylist(id: Long, name: String) {
    if (name.isBlank()) return
    viewModelScope.launch { repository.renamePlaylist(id, name) }
  }

  fun deletePlaylist(id: Long) {
    viewModelScope.launch { repository.deletePlaylist(id) }
  }

  fun addVideoToPlaylist(playlistId: Long, videoId: Long) {
    if (videoId <= 0L) return
    viewModelScope.launch {
      repository.addVideoToPlaylist(playlistId, videoId)
      _statusMessage.value = "Added to playlist"
    }
  }

  fun removeVideoFromPlaylist(playlistId: Long, videoId: Long) {
    viewModelScope.launch { repository.removeVideoFromPlaylist(playlistId, videoId) }
  }

  fun saveThumbnailAndMeta(videoId: Long, meta: com.ex0skeleton.vidwiz.media.ExtractedVideoMeta) {
    if (videoId <= 0L) return
    viewModelScope.launch { repository.saveThumbnailAndMeta(videoId, meta) }
  }

  // Settings updates
  fun setBackgroundPlayback(enabled: Boolean) {
    viewModelScope.launch { container.settings.setBackgroundPlayback(enabled) }
  }

  fun setAutoPip(enabled: Boolean) {
    viewModelScope.launch { container.settings.setAutoPip(enabled) }
  }

  fun setResumePlayback(enabled: Boolean) {
    viewModelScope.launch { container.settings.setResumePlayback(enabled) }
  }

  fun setAutoPlayNext(enabled: Boolean) {
    viewModelScope.launch { container.settings.setAutoPlayNext(enabled) }
  }

  fun setKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { container.settings.setKeepScreenOn(enabled) }
  }

  fun setGesturesEnabled(enabled: Boolean) {
    viewModelScope.launch { container.settings.setGesturesEnabled(enabled) }
  }

  fun setDoubleTapSeekSeconds(seconds: Int) {
    viewModelScope.launch { container.settings.setDoubleTapSeekSeconds(seconds) }
  }

  fun setDefaultSpeed(speed: Float) {
    viewModelScope.launch { container.settings.setDefaultSpeed(speed) }
  }

  fun setDefaultResizeMode(mode: AppResizeMode) {
    viewModelScope.launch { container.settings.setDefaultResizeMode(mode) }
  }

  fun setDefaultVideoSort(sort: VideoSortOption) {
    viewModelScope.launch { container.settings.setDefaultVideoSort(sort) }
  }

  fun setDefaultFolderSort(sort: FolderSortOption) {
    viewModelScope.launch { container.settings.setDefaultFolderSort(sort) }
  }

  fun setIncludeSubfolders(enabled: Boolean) {
    viewModelScope.launch { container.settings.setIncludeSubfolders(enabled) }
  }

  fun clearWatchHistory() {
    viewModelScope.launch {
      repository.clearWatchHistory()
      _statusMessage.value = "Watch history cleared"
    }
  }

  fun clearThumbnailCache() {
    viewModelScope.launch {
      repository.clearThumbnailCache()
      _cacheSizeBytes.value = thumbnailCache.cacheSizeBytes()
      _statusMessage.value = "Thumbnail cache cleared"
    }
  }

  override fun onCleared() {
    controllerFuture?.let { MediaController.releaseFuture(it) }
    super.onCleared()
  }

  class Factory(private val app: Application, private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return VidWizViewModel(app, container) as T
    }
  }
}
