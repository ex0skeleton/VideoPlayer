package com.ex0skeleton.vidwiz.media

import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.ExoPlayer
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * In-process bridge exposing the active MediaSessionService-owned ExoPlayer and queue metadata
 * so Compose UI can bind a PlayerView surface, show the mini-player, toggle audio boost,
 * and manage A-B repeat / sleep timer seamlessly even across Activity recreations.
 */
object VidWizPlaybackBridge {
  const val EXTRA_VIDEO_ID = "vidwiz_video_id"
  const val EXTRA_FOLDER_ID = "vidwiz_folder_id"
  const val EXTRA_FOLDER_NAME = "vidwiz_folder_name"

  private var playerRef: WeakReference<ExoPlayer>? = null
  val activePlayer: ExoPlayer?
    get() = playerRef?.get()

  private val _queue = MutableStateFlow<List<VideoItemEntity>>(emptyList())
  val queue: StateFlow<List<VideoItemEntity>> = _queue.asStateFlow()

  private val _currentVideo = MutableStateFlow<VideoItemEntity?>(null)
  val currentVideo: StateFlow<VideoItemEntity?> = _currentVideo.asStateFlow()

  private val _currentFolderName = MutableStateFlow<String?>(null)
  val currentFolderName: StateFlow<String?> = _currentFolderName.asStateFlow()

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _positionMs = MutableStateFlow(0L)
  val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

  private val _durationMs = MutableStateFlow(0L)
  val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

  private val _playerReady = MutableStateFlow(false)
  val playerReady: StateFlow<Boolean> = _playerReady.asStateFlow()

  private val _volumeBoostEnabled = MutableStateFlow(false)
  val volumeBoostEnabled: StateFlow<Boolean> = _volumeBoostEnabled.asStateFlow()

  private val _sleepTimerEndMillis = MutableStateFlow<Long?>(null)
  val sleepTimerEndMillis: StateFlow<Long?> = _sleepTimerEndMillis.asStateFlow()

  private val _stopAfterCurrent = MutableStateFlow(false)
  val stopAfterCurrent: StateFlow<Boolean> = _stopAfterCurrent.asStateFlow()

  private val _abStartMs = MutableStateFlow<Long?>(null)
  val abStartMs: StateFlow<Long?> = _abStartMs.asStateFlow()

  private val _abEndMs = MutableStateFlow<Long?>(null)
  val abEndMs: StateFlow<Long?> = _abEndMs.asStateFlow()

  private val _backgroundPlaybackEnabled = MutableStateFlow(true)
  val backgroundPlaybackEnabled: StateFlow<Boolean> = _backgroundPlaybackEnabled.asStateFlow()

  private var loudnessEnhancer: LoudnessEnhancer? = null

  fun attachPlayer(player: ExoPlayer) {
    playerRef = WeakReference(player)
    _playerReady.value = true
  }

  fun detachPlayer() {
    releaseEnhancer()
    playerRef = null
    _playerReady.value = false
    _isPlaying.value = false
  }

  fun updateBackgroundPlaybackEnabled(enabled: Boolean) {
    _backgroundPlaybackEnabled.value = enabled
  }

  fun updateQueueAndFolder(queue: List<VideoItemEntity>, folderName: String?) {
    _queue.value = queue
    _currentFolderName.value = folderName
  }

  fun updateCurrentVideoByUri(uri: String?) {
    if (uri == null) {
      _currentVideo.value = null
      return
    }
    _currentVideo.value = _queue.value.firstOrNull { it.uri == uri } ?: _currentVideo.value?.takeIf { it.uri == uri }
  }

  fun updateCurrentVideo(video: VideoItemEntity?) {
    _currentVideo.value = video
  }

  fun updatePlaybackSnapshot(isPlaying: Boolean, positionMs: Long, durationMs: Long) {
    _isPlaying.value = isPlaying
    _positionMs.value = positionMs.coerceAtLeast(0L)
    if (durationMs > 0L) _durationMs.value = durationMs
  }

  fun clearSession() {
    _queue.value = emptyList()
    _currentVideo.value = null
    _currentFolderName.value = null
    _isPlaying.value = false
    _positionMs.value = 0L
    _durationMs.value = 0L
    clearAbLoop()
    cancelSleepTimer()
  }

  fun setVolumeBoost(enabled: Boolean) {
    _volumeBoostEnabled.value = enabled
    val player = activePlayer ?: return
    if (enabled) {
      runCatching {
        val sessionId = player.audioSessionId
        if (sessionId != C.AUDIO_SESSION_ID_UNSET) {
          releaseEnhancer()
          loudnessEnhancer = LoudnessEnhancer(sessionId).apply {
            setTargetGain(900) // +9 dB clean boost
            setEnabled(true)
          }
        }
      }
    } else {
      releaseEnhancer()
    }
  }

  fun reapplyBoostIfNeeded() {
    if (_volumeBoostEnabled.value) {
      setVolumeBoost(true)
    }
  }

  private fun releaseEnhancer() {
    runCatching {
      loudnessEnhancer?.enabled = false
      loudnessEnhancer?.release()
    }
    loudnessEnhancer = null
  }

  fun setSleepTimerMinutes(minutes: Int?) {
    _stopAfterCurrent.value = false
    _sleepTimerEndMillis.value = minutes?.takeIf { it > 0 }?.let {
      System.currentTimeMillis() + it * 60_000L
    }
  }

  fun setStopAfterCurrent(enabled: Boolean) {
    _sleepTimerEndMillis.value = null
    _stopAfterCurrent.value = enabled
  }

  fun cancelSleepTimer() {
    _sleepTimerEndMillis.value = null
    _stopAfterCurrent.value = false
  }

  fun setAbStart(ms: Long) {
    _abStartMs.value = ms.coerceAtLeast(0L)
    val end = _abEndMs.value
    if (end != null && end <= ms) _abEndMs.value = null
  }

  fun setAbEnd(ms: Long) {
    val start = _abStartMs.value ?: 0L
    if (ms > start + 500L) _abEndMs.value = ms
  }

  fun clearAbLoop() {
    _abStartMs.value = null
    _abEndMs.value = null
  }

  fun toMediaItem(video: VideoItemEntity, folderName: String?): MediaItem {
    val extras = Bundle().apply {
      putLong(EXTRA_VIDEO_ID, video.id)
      putLong(EXTRA_FOLDER_ID, video.folderId)
      if (!folderName.isNullOrBlank()) putString(EXTRA_FOLDER_NAME, folderName)
    }
    val artworkUri = video.thumbnailPath?.let { path ->
      Uri.parse("file://$path")
    }
    val metadata = MediaMetadata.Builder()
      .setTitle(video.title)
      .setArtist(folderName ?: "VidWiz")
      .setArtworkUri(artworkUri)
      .setExtras(extras)
      .build()
    return MediaItem.Builder()
      .setMediaId(video.uri)
      .setUri(Uri.parse(video.uri))
      .setMimeType(video.mimeType.takeIf { it.startsWith("video/") })
      .setMediaMetadata(metadata)
      .build()
  }

  fun attachExternalSubtitle(video: VideoItemEntity, subtitleUri: Uri, label: String): MediaItem {
    val mime = when {
      label.lowercase().endsWith(".vtt") -> MimeTypes.TEXT_VTT
      label.lowercase().endsWith(".ass") || label.lowercase().endsWith(".ssa") -> MimeTypes.TEXT_SSA
      else -> MimeTypes.APPLICATION_SUBRIP
    }
    val subConfig = MediaItem.SubtitleConfiguration.Builder(subtitleUri)
      .setMimeType(mime)
      .setLanguage("en")
      .setLabel(label)
      .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
      .build()
    val base = toMediaItem(video, _currentFolderName.value)
    return base.buildUpon()
      .setSubtitleConfigurations(listOf(subConfig))
      .build()
  }
}
