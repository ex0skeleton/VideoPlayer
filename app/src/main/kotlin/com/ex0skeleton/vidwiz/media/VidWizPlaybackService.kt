package com.ex0skeleton.vidwiz.media

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.ex0skeleton.vidwiz.MainActivity
import com.ex0skeleton.vidwiz.VidWizApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground MediaSessionService that keeps video audio playing seamlessly even when the
 * app is minimized, screen is locked, or swiped away from Recents (when enabled in Settings).
 */
class VidWizPlaybackService : MediaSessionService() {
  private var mediaSession: MediaSession? = null
  private lateinit var player: ExoPlayer
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var tickJob: Job? = null
  private var lastSaveAt = 0L

  @OptIn(UnstableApi::class)
  override fun onCreate() {
    super.onCreate()
    val appContainer = (application as VidWizApp).container

    // Keep cached background playback flag up to date
    serviceScope.launch {
      appContainer.settings.settingsFlow.collect { s ->
        VidWizPlaybackBridge.updateBackgroundPlaybackEnabled(s.backgroundPlaybackEnabled)
      }
    }

    val audioAttrs = AudioAttributes.Builder()
      .setUsage(C.USAGE_MEDIA)
      .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
      .build()

    player = ExoPlayer.Builder(this)
      .setAudioAttributes(audioAttrs, /* handleAudioFocus = */ true)
      .setHandleAudioBecomingNoisy(true)
      .setWakeMode(C.WAKE_MODE_LOCAL)
      .build()

    player.addListener(object : Player.Listener {
      override fun onIsPlayingChanged(isPlaying: Boolean) {
        updateBridgeSnapshot()
        if (!isPlaying) saveCurrentProgress()
      }

      override fun onAudioSessionIdChanged(audioSessionId: Int) {
        VidWizPlaybackBridge.reapplyBoostIfNeeded()
      }

      override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        if (VidWizPlaybackBridge.stopAfterCurrent.value && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
          player.pause()
          player.seekTo(0L)
          VidWizPlaybackBridge.cancelSleepTimer()
        }
        VidWizPlaybackBridge.clearAbLoop()
        VidWizPlaybackBridge.updateCurrentVideoByUri(mediaItem?.mediaId)
        updateBridgeSnapshot()
        mediaItem?.mediaId?.let { uri ->
          serviceScope.launch {
            appContainer.repository.getVideoByUri(uri)?.let { v ->
              appContainer.repository.markVideoStarted(v.id)
            }
          }
        }
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        if (playbackState == Player.STATE_ENDED) {
          saveCurrentProgress(forceWatched = true)
        }
        updateBridgeSnapshot()
      }
    })

    val openAppIntent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra(EXTRA_OPEN_PLAYER, true)
    }
    val sessionPendingIntent = PendingIntent.getActivity(
      this,
      1001,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    mediaSession = MediaSession.Builder(this, player)
      .setSessionActivity(sessionPendingIntent)
      .build()

    VidWizPlaybackBridge.attachPlayer(player)

    tickJob = serviceScope.launch {
      while (isActive) {
        updateBridgeSnapshot()

        // Enforce A-B Repeat
        val abStart = VidWizPlaybackBridge.abStartMs.value
        val abEnd = VidWizPlaybackBridge.abEndMs.value
        if (abStart != null && abEnd != null && player.isPlaying && player.currentPosition >= abEnd) {
          player.seekTo(abStart)
        }

        // Enforce Sleep Timer
        val timerEnd = VidWizPlaybackBridge.sleepTimerEndMillis.value
        if (timerEnd != null && System.currentTimeMillis() >= timerEnd) {
          player.pause()
          VidWizPlaybackBridge.cancelSleepTimer()
          saveCurrentProgress()
        }

        // Save watch progress every 5s while playing
        val now = System.currentTimeMillis()
        if (player.isPlaying && now - lastSaveAt >= 5_000L) {
          lastSaveAt = now
          saveCurrentProgress()
        }
        delay(400L)
      }
    }
  }

  private fun updateBridgeSnapshot() {
    val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
    VidWizPlaybackBridge.updatePlaybackSnapshot(
      isPlaying = player.isPlaying,
      positionMs = player.currentPosition.coerceAtLeast(0L),
      durationMs = dur,
    )
  }

  private fun saveCurrentProgress(forceWatched: Boolean = false) {
    val uri = player.currentMediaItem?.mediaId ?: return
    val pos = if (forceWatched) player.duration.coerceAtLeast(0L) else player.currentPosition.coerceAtLeast(0L)
    val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
    val appContainer = (application as VidWizApp).container
    serviceScope.launch(Dispatchers.IO) {
      appContainer.repository.saveProgressByUri(uri, pos, dur)
    }
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

  override fun onTaskRemoved(rootIntent: Intent?) {
    val player = mediaSession?.player
    val keepPlaying = VidWizPlaybackBridge.backgroundPlaybackEnabled.value
    if (player == null || !keepPlaying || !player.playWhenReady || player.mediaItemCount == 0 ||
      player.playbackState == Player.STATE_ENDED
    ) {
      saveCurrentProgress()
      stopSelf()
    }
    // Otherwise leave the foreground MediaSessionService running so playback continues after closing the app!
  }

  override fun onDestroy() {
    saveCurrentProgress()
    tickJob?.cancel()
    VidWizPlaybackBridge.detachPlayer()
    mediaSession?.run {
      player.release()
      release()
      mediaSession = null
    }
    serviceScope.cancel()
    super.onDestroy()
  }

  companion object {
    const val EXTRA_OPEN_PLAYER = "extra_open_player"
  }
}
