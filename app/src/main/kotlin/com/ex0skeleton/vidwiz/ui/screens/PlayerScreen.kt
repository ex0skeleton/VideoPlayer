package com.ex0skeleton.vidwiz.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.ex0skeleton.vidwiz.data.model.AppResizeMode
import com.ex0skeleton.vidwiz.data.model.PlaylistEntity
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.data.prefs.PlayerSettings
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.media.ExtractedVideoMeta
import com.ex0skeleton.vidwiz.media.ThumbnailCache
import com.ex0skeleton.vidwiz.media.VidWizPlaybackBridge
import com.ex0skeleton.vidwiz.ui.components.AddToPlaylistDialog
import com.ex0skeleton.vidwiz.ui.components.CompactQueueVideoRow
import com.ex0skeleton.vidwiz.ui.components.LiquidGlassCard
import com.ex0skeleton.vidwiz.ui.components.VideoInfoDialog
import com.ex0skeleton.vidwiz.ui.components.shareVideo
import com.ex0skeleton.vidwiz.ui.theme.CoolSilver
import com.ex0skeleton.vidwiz.ui.theme.GlassBorderBright
import com.ex0skeleton.vidwiz.ui.theme.GlassBorderSubtle
import com.ex0skeleton.vidwiz.ui.theme.GlassDialogFill
import com.ex0skeleton.vidwiz.ui.theme.MutedGrey
import com.ex0skeleton.vidwiz.ui.theme.ObsidianBlack
import com.ex0skeleton.vidwiz.ui.theme.PureWhite
import com.ex0skeleton.vidwiz.ui.theme.SoftWhite
import com.ex0skeleton.vidwiz.ui.theme.VidWizRed
import com.ex0skeleton.vidwiz.ui.theme.VidWizRedTrack
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
  settings: PlayerSettings,
  playlists: List<PlaylistEntity>,
  thumbnailCache: ThumbnailCache,
  isInPipMode: Boolean,
  onEnterPip: () -> Unit,
  onCollapse: () -> Unit,
  onJumpToIndex: (Int) -> Unit,
  onToggleFavorite: (VideoItemEntity) -> Unit,
  onAddToPlaylist: (Long, Long) -> Unit,
  onCreatePlaylistAndAdd: (String, Long) -> Unit,
  onLoadExternalSubtitle: (android.net.Uri) -> Unit,
  onMetaExtracted: (Long, ExtractedVideoMeta) -> Unit,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val activity = context as? Activity

  val queue by VidWizPlaybackBridge.queue.collectAsStateWithLifecycle()
  val currentVideo by VidWizPlaybackBridge.currentVideo.collectAsStateWithLifecycle()
  val folderName by VidWizPlaybackBridge.currentFolderName.collectAsStateWithLifecycle()
  val isPlaying by VidWizPlaybackBridge.isPlaying.collectAsStateWithLifecycle()
  val positionMs by VidWizPlaybackBridge.positionMs.collectAsStateWithLifecycle()
  val durationMs by VidWizPlaybackBridge.durationMs.collectAsStateWithLifecycle()
  val volumeBoost by VidWizPlaybackBridge.volumeBoostEnabled.collectAsStateWithLifecycle()
  val sleepTimerEnd by VidWizPlaybackBridge.sleepTimerEndMillis.collectAsStateWithLifecycle()
  val stopAfterCurrent by VidWizPlaybackBridge.stopAfterCurrent.collectAsStateWithLifecycle()
  val abStartMs by VidWizPlaybackBridge.abStartMs.collectAsStateWithLifecycle()
  val abEndMs by VidWizPlaybackBridge.abEndMs.collectAsStateWithLifecycle()

  val player = VidWizPlaybackBridge.activePlayer

  var isFullscreen by remember { mutableStateOf(false) }
  var controlsVisible by remember { mutableStateOf(true) }
  var isLocked by remember { mutableStateOf(false) }
  var interactionToken by remember { mutableIntStateOf(0) }
  var resizeMode by remember(settings.defaultResizeMode) { mutableStateOf(settings.defaultResizeMode) }
  var playbackSpeed by remember { mutableFloatStateOf(player?.playbackParameters?.speed ?: settings.defaultPlaybackSpeed) }
  var isMuted by remember { mutableStateOf((player?.volume ?: 1f) == 0f) }
  var repeatMode by remember { mutableIntStateOf(player?.repeatMode ?: Player.REPEAT_MODE_OFF) }
  var shuffleEnabled by remember { mutableStateOf(player?.shuffleModeEnabled ?: false) }

  var isScrubbing by remember { mutableStateOf(false) }
  var scrubPositionMs by remember { mutableLongStateOf(0L) }

  // Gesture HUD states
  var doubleTapFeedback by remember { mutableStateOf<String?>(null) }
  var hudLabel by remember { mutableStateOf<String?>(null) }
  var hudIcon by remember { mutableStateOf<ImageVector?>(null) }
  var hudFraction by remember { mutableStateOf<Float?>(null) }
  var showAbBar by remember { mutableStateOf(false) }

  // Dialogs
  var showSpeedDialog by remember { mutableStateOf(false) }
  var showTracksDialog by remember { mutableStateOf(false) }
  var showSleepDialog by remember { mutableStateOf(false) }
  var showPlaylistDialog by remember { mutableStateOf(false) }
  var showInfoDialog by remember { mutableStateOf(false) }

  val subtitlePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      onLoadExternalSubtitle(uri)
    }
  }

  // Keep screen on while watching
  DisposableEffect(settings.keepScreenOn, isPlaying) {
    view.keepScreenOn = settings.keepScreenOn && isPlaying
    onDispose { view.keepScreenOn = false }
  }

  // Handle landscape fullscreen orientation + immersive system bars
  DisposableEffect(isFullscreen) {
    if (activity != null) {
      val insetsController = WindowCompat.getInsetsController(activity.window, view)
      if (isFullscreen) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        insetsController.show(WindowInsetsCompat.Type.systemBars())
      }
    }
    onDispose {
      if (activity != null) {
        val insetsController = WindowCompat.getInsetsController(activity.window, view)
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        insetsController.show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  // Back exits fullscreen first, otherwise collapses to mini-player (keeps playing!)
  BackHandler {
    when {
      isLocked -> Unit
      isFullscreen -> isFullscreen = false
      else -> onCollapse()
    }
  }

  // Auto-hide controls after 3.5s of inactivity while playing
  LaunchedEffect(controlsVisible, isPlaying, interactionToken, isScrubbing, isInPipMode) {
    if (isInPipMode) {
      controlsVisible = false
      return@LaunchedEffect
    }
    if (controlsVisible && isPlaying && !isScrubbing) {
      delay(3500L)
      controlsVisible = false
    }
  }

  // Auto-clear transient double-tap & HUD pills
  LaunchedEffect(doubleTapFeedback) {
    if (doubleTapFeedback != null) {
      delay(700L)
      doubleTapFeedback = null
    }
  }
  LaunchedEffect(hudLabel) {
    if (hudLabel != null) {
      delay(900L)
      hudLabel = null
      hudFraction = null
    }
  }

  val video = currentVideo ?: run {
    LaunchedEffect(Unit) { onCollapse() }
    return
  }

  val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
  val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

  fun bumpControlsTimer() {
    interactionToken++
  }

  val displayedPos = if (isScrubbing) scrubPositionMs else positionMs
  val effectiveDur = durationMs.coerceAtLeast(video.durationMs).coerceAtLeast(1L)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianBlack)
      .let { if (isFullscreen || isInPipMode) it else it.statusBarsPadding().navigationBarsPadding() },
  ) {
    // Video viewport (16:9 top in portrait, full screen in landscape or PiP)
    Box(
      modifier = Modifier
        .then(
          if (isFullscreen || isInPipMode) {
            Modifier.fillMaxSize()
          } else {
            Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 9f)
          }
        )
        .background(Color.Black)
        .pointerInput(isLocked, settings.gesturesEnabled, settings.doubleTapSeekSeconds, effectiveDur) {
          detectTapGestures(
            onTap = {
              controlsVisible = !controlsVisible
              if (controlsVisible) bumpControlsTimer()
            },
            onDoubleTap = { offset ->
              if (isLocked || !settings.gesturesEnabled) return@detectTapGestures
              val p = VidWizPlaybackBridge.activePlayer ?: return@detectTapGestures
              val deltaMs = settings.doubleTapSeekSeconds * 1000L
              if (offset.x < size.width * 0.42f) {
                p.seekTo((p.currentPosition - deltaMs).coerceAtLeast(0L))
                doubleTapFeedback = "-${settings.doubleTapSeekSeconds}s"
              } else if (offset.x > size.width * 0.58f) {
                p.seekTo((p.currentPosition + deltaMs).coerceAtMost(effectiveDur))
                doubleTapFeedback = "+${settings.doubleTapSeekSeconds}s"
              } else {
                if (p.isPlaying) p.pause() else p.play()
              }
              bumpControlsTimer()
            },
          )
        }
        .pointerInput(isLocked, settings.gesturesEnabled, isInPipMode) {
          if (isLocked || !settings.gesturesEnabled || isInPipMode) return@pointerInput
          var accumBrightness = -1f
          var startVol = 0f
          var isLeftSide = false
          detectVerticalDragGestures(
            onDragStart = { start ->
              isLeftSide = start.x < size.width / 2f
              accumBrightness = activity?.window?.attributes?.screenBrightness ?: 0.5f
              if (accumBrightness < 0f) accumBrightness = 0.5f
              startVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume
            },
            onVerticalDrag = { change, dragAmount ->
              change.consume()
              val delta = -dragAmount / size.height.coerceAtLeast(1).toFloat()
              if (isLeftSide) {
                accumBrightness = (accumBrightness + delta * 1.3f).coerceIn(0.05f, 1.0f)
                activity?.window?.let { win ->
                  val lp = win.attributes
                  lp.screenBrightness = accumBrightness
                  win.attributes = lp
                }
                hudIcon = Icons.Rounded.BrightnessHigh
                hudLabel = "Brightness ${(accumBrightness * 100).roundToInt()}%"
                hudFraction = accumBrightness
              } else {
                startVol = (startVol + delta * 1.3f).coerceIn(0f, 1f)
                val targetVol = (startVol * maxVolume).roundToInt()
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                hudIcon = if (targetVol == 0) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp
                hudLabel = "Volume ${(startVol * 100).roundToInt()}%"
                hudFraction = startVol
              }
            },
          )
        }
        .pointerInput(isLocked, settings.gesturesEnabled, effectiveDur, isInPipMode) {
          if (isLocked || !settings.gesturesEnabled || isInPipMode) return@pointerInput
          var dragStartPos = 0L
          var dragDeltaMs = 0L
          detectHorizontalDragGestures(
            onDragStart = {
              dragStartPos = VidWizPlaybackBridge.activePlayer?.currentPosition ?: 0L
              dragDeltaMs = 0L
              isScrubbing = true
              scrubPositionMs = dragStartPos
            },
            onHorizontalDrag = { change, dragAmount ->
              change.consume()
              val spanMs = 90_000L.coerceAtMost(effectiveDur)
              dragDeltaMs += ((dragAmount / size.width.coerceAtLeast(1)) * spanMs).toLong()
              val nextPos = (dragStartPos + dragDeltaMs).coerceIn(0L, effectiveDur)
              scrubPositionMs = nextPos
              val sec = dragDeltaMs / 1000L
              hudLabel = "${Formatters.formatDuration(nextPos)} (${if (sec >= 0) "+" else ""}${sec}s)"
              hudFraction = nextPos.toFloat() / effectiveDur.toFloat()
            },
            onDragEnd = {
              VidWizPlaybackBridge.activePlayer?.seekTo(scrubPositionMs)
              isScrubbing = false
              bumpControlsTimer()
            },
            onDragCancel = {
              isScrubbing = false
            },
          )
        },
    ) {
      // Actual ExoPlayer rendering surface
      AndroidView(
        factory = { ctx ->
          PlayerView(ctx).apply {
            useController = false
            layoutParams = FrameLayout.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
            setBackgroundColor(android.graphics.Color.BLACK)
            this.player = VidWizPlaybackBridge.activePlayer
          }
        },
        update = { playerView ->
          if (playerView.player !== VidWizPlaybackBridge.activePlayer) {
            playerView.player = VidWizPlaybackBridge.activePlayer
          }
          playerView.resizeMode = when (resizeMode) {
            AppResizeMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            AppResizeMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            AppResizeMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            AppResizeMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
          }
        },
        modifier = Modifier.fillMaxSize(),
      )

      // Double-tap seek feedback pill
      androidx.compose.animation.AnimatedVisibility(
        visible = doubleTapFeedback != null && !isInPipMode,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(
          if (doubleTapFeedback?.startsWith("-") == true) Alignment.CenterStart else Alignment.CenterEnd
        ),
      ) {
        val rewind = doubleTapFeedback?.startsWith("-") == true
        Box(
          modifier = Modifier
            .padding(horizontal = 28.dp)
            .clip(CircleShape)
            .background(Color(0xAA0A0A0D))
            .border(1.dp, GlassBorderBright, CircleShape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
              if (rewind) Icons.Rounded.FastRewind else Icons.Rounded.FastForward,
              contentDescription = null,
              tint = PureWhite,
              modifier = Modifier.size(18.dp),
            )
            Text(doubleTapFeedback.orEmpty(), color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

      // Brightness / Volume / Seek HUD
      androidx.compose.animation.AnimatedVisibility(
        visible = hudLabel != null && !isInPipMode,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = if (isFullscreen) 26.dp else 14.dp),
      ) {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xCC0D0D11))
            .border(1.dp, GlassBorderBright.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          hudIcon?.let { Icon(it, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp)) }
          Text(hudLabel.orEmpty(), color = PureWhite, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
      }

      // Auto-hiding YouTube-style controls overlay
      androidx.compose.animation.AnimatedVisibility(
        visible = controlsVisible && !isInPipMode,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.fillMaxSize(),
      ) {
        if (isLocked) {
          Box(modifier = Modifier.fillMaxSize()) {
            Box(
              modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xCC111115))
                .border(1.dp, VidWizRed.copy(alpha = 0.7f), RoundedCornerShape(50))
                .clickable {
                  isLocked = false
                  bumpControlsTimer()
                }
                .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.LockOpen, contentDescription = "Unlock", tint = PureWhite, modifier = Modifier.size(18.dp))
                Text("Tap to Unlock", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        } else {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0x99000000), Color(0x33000000), Color(0xCC000000)),
                )
              ),
          ) {
            // Top controls row
            Row(
              modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = if (isFullscreen) 12.dp else 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(onClick = { if (isFullscreen) isFullscreen = false else onCollapse() }) {
                Icon(
                  imageVector = Icons.Rounded.KeyboardArrowDown,
                  contentDescription = "Minimize",
                  tint = PureWhite,
                  modifier = Modifier.size(28.dp),
                )
              }
              if (isFullscreen) {
                Text(
                  text = video.title,
                  color = PureWhite,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
              } else {
                Spacer(Modifier.weight(1f))
              }
              IconButton(onClick = {
                isLocked = true
                bumpControlsTimer()
              }) {
                Icon(Icons.Rounded.Lock, contentDescription = "Lock Screen", tint = PureWhite, modifier = Modifier.size(20.dp))
              }
              IconButton(onClick = {
                showTracksDialog = true
                bumpControlsTimer()
              }) {
                Icon(Icons.Rounded.Subtitles, contentDescription = "Subtitles & Audio", tint = PureWhite, modifier = Modifier.size(21.dp))
              }
              IconButton(onClick = {
                showSpeedDialog = true
                bumpControlsTimer()
              }) {
                Icon(Icons.Rounded.Speed, contentDescription = "Playback Speed", tint = PureWhite, modifier = Modifier.size(21.dp))
              }
              IconButton(onClick = onEnterPip) {
                Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = "Picture in Picture", tint = PureWhite, modifier = Modifier.size(20.dp))
              }
            }

            // Center Play / Pause + Prev / Next Arrows (auto-hide with overlay!)
            Row(
              modifier = Modifier.align(Alignment.Center),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(if (isFullscreen) 36.dp else 22.dp),
            ) {
              IconButton(
                onClick = {
                  val p = VidWizPlaybackBridge.activePlayer
                  if (p != null) {
                    if (p.currentPosition > 4_000L || !p.hasPreviousMediaItem()) p.seekTo(0L)
                    else p.seekToPreviousMediaItem()
                  }
                  bumpControlsTimer()
                },
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(Color(0x66000000)),
              ) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = PureWhite, modifier = Modifier.size(28.dp))
              }

              Box(
                modifier = Modifier
                  .size(62.dp)
                  .clip(CircleShape)
                  .background(Color(0x9908080A))
                  .border(1.5.dp, PureWhite.copy(alpha = 0.7f), CircleShape)
                  .clickable {
                    val p = VidWizPlaybackBridge.activePlayer
                    if (p != null) {
                      if (p.isPlaying) p.pause()
                      else {
                        if (p.playbackState == Player.STATE_ENDED) p.seekTo(0L)
                        p.play()
                      }
                    }
                    bumpControlsTimer()
                  },
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription = if (isPlaying) "Pause" else "Play",
                  tint = PureWhite,
                  modifier = Modifier.size(34.dp),
                )
              }

              IconButton(
                onClick = {
                  val p = VidWizPlaybackBridge.activePlayer
                  if (p != null && p.hasNextMediaItem()) p.seekToNextMediaItem()
                  bumpControlsTimer()
                },
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(Color(0x66000000)),
              ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = PureWhite, modifier = Modifier.size(28.dp))
              }
            }

            // Bottom scrubber + timestamps + bottom-right horizontal fullscreen button
            Column(
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (isFullscreen) 12.dp else 4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = Formatters.formatDuration(displayedPos),
                    color = PureWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = " / ${Formatters.formatDuration(effectiveDur)}",
                    color = CoolSilver,
                    fontSize = 12.sp,
                  )
                  if (playbackSpeed != 1.0f) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = Formatters.formatSpeed(playbackSpeed),
                      color = VidWizRed,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                  if (isFullscreen) {
                    IconButton(
                      onClick = {
                        val next = AppResizeMode.entries[(resizeMode.ordinal + 1) % AppResizeMode.entries.size]
                        resizeMode = next
                        hudIcon = Icons.Rounded.AspectRatio
                        hudLabel = "Aspect: ${next.label}"
                        bumpControlsTimer()
                      },
                      modifier = Modifier.size(34.dp),
                    ) {
                      Icon(Icons.Rounded.AspectRatio, contentDescription = "Aspect Ratio", tint = PureWhite, modifier = Modifier.size(19.dp))
                    }
                  }
                  IconButton(
                    onClick = {
                      isFullscreen = !isFullscreen
                      bumpControlsTimer()
                    },
                    modifier = Modifier.size(36.dp),
                  ) {
                    Icon(
                      imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                      contentDescription = if (isFullscreen) "Exit Fullscreen" else "Horizontal Fullscreen",
                      tint = PureWhite,
                      modifier = Modifier.size(25.dp),
                    )
                  }
                }
              }

              Slider(
                value = displayedPos.toFloat().coerceIn(0f, effectiveDur.toFloat()),
                valueRange = 0f..effectiveDur.toFloat(),
                onValueChange = { value ->
                  isScrubbing = true
                  scrubPositionMs = value.toLong()
                  bumpControlsTimer()
                },
                onValueChangeFinished = {
                  VidWizPlaybackBridge.activePlayer?.seekTo(scrubPositionMs)
                  isScrubbing = false
                  bumpControlsTimer()
                },
                colors = SliderDefaults.colors(
                  thumbColor = VidWizRed,
                  activeTrackColor = VidWizRed,
                  inactiveTrackColor = VidWizRedTrack,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(22.dp),
              )
            }
          }
        }
      }
    }

    // Portrait YouTube-style below-player section: Title, Quick Actions, and Playlist
    if (!isFullscreen && !isInPipMode) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Video title & metadata
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
          Text(
            text = video.title,
            color = PureWhite,
            fontSize = 17.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 23.sp,
          )
          Spacer(Modifier.height(4.dp))
          val metaParts = buildList {
            if (!folderName.isNullOrBlank()) add(folderName!!)
            Formatters.formatResolution(video.width, video.height)?.let { add(it) }
            if (video.sizeBytes > 0L) add(Formatters.formatFileSize(video.sizeBytes))
            if (video.playCount > 0) add("${video.playCount} plays")
          }
          Text(
            text = metaParts.joinToString(" • "),
            color = CoolSilver,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Scrollable action pills strip (every pro player feature cleanly organized!)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PlayerActionPill(
            icon = if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            label = "Favorite",
            active = video.isFavorite,
            accentRed = video.isFavorite,
            onClick = { onToggleFavorite(video) },
          )
          PlayerActionPill(
            icon = Icons.Rounded.PlaylistAdd,
            label = "Playlist",
            onClick = { showPlaylistDialog = true },
          )
          PlayerActionPill(
            icon = Icons.Rounded.Speed,
            label = Formatters.formatSpeed(playbackSpeed),
            active = playbackSpeed != 1.0f,
            onClick = { showSpeedDialog = true },
          )
          PlayerActionPill(
            icon = Icons.Rounded.ClosedCaption,
            label = "Tracks",
            onClick = { showTracksDialog = true },
          )
          PlayerActionPill(
            icon = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
            label = when (repeatMode) {
              Player.REPEAT_MODE_ONE -> "Repeat 1"
              Player.REPEAT_MODE_ALL -> "Repeat All"
              else -> "Repeat"
            },
            active = repeatMode != Player.REPEAT_MODE_OFF,
            onClick = {
              val next = when (repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
              }
              repeatMode = next
              VidWizPlaybackBridge.activePlayer?.repeatMode = next
            },
          )
          PlayerActionPill(
            icon = Icons.Rounded.Shuffle,
            label = "Shuffle",
            active = shuffleEnabled,
            onClick = {
              shuffleEnabled = !shuffleEnabled
              VidWizPlaybackBridge.activePlayer?.shuffleModeEnabled = shuffleEnabled
            },
          )
          PlayerActionPill(
            icon = Icons.Rounded.Loop,
            label = "A–B Loop",
            active = showAbBar || abStartMs != null,
            accentRed = abStartMs != null && abEndMs != null,
            onClick = { showAbBar = !showAbBar },
          )
          PlayerActionPill(
            icon = Icons.Rounded.Bedtime,
            label = if (sleepTimerEnd != null || stopAfterCurrent) "Sleep On" else "Sleep",
            active = sleepTimerEnd != null || stopAfterCurrent,
            onClick = { showSleepDialog = true },
          )
          PlayerActionPill(
            icon = Icons.Rounded.GraphicEq,
            label = if (volumeBoost) "Boost +9dB" else "Boost",
            active = volumeBoost,
            accentRed = volumeBoost,
            onClick = { VidWizPlaybackBridge.setVolumeBoost(!volumeBoost) },
          )
          PlayerActionPill(
            icon = Icons.Rounded.AspectRatio,
            label = resizeMode.label,
            onClick = {
              resizeMode = AppResizeMode.entries[(resizeMode.ordinal + 1) % AppResizeMode.entries.size]
            },
          )
          PlayerActionPill(
            icon = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
            label = if (isMuted) "Unmute" else "Mute",
            active = isMuted,
            onClick = {
              isMuted = !isMuted
              VidWizPlaybackBridge.activePlayer?.volume = if (isMuted) 0f else 1f
            },
          )
          PlayerActionPill(
            icon = Icons.Rounded.Headphones,
            label = "Background",
            onClick = {
              // Keeps playing in MediaSessionService when collapsed or app is closed!
              onCollapse()
            },
          )
          PlayerActionPill(
            icon = Icons.Rounded.PictureInPictureAlt,
            label = "PiP",
            onClick = onEnterPip,
          )
          PlayerActionPill(
            icon = Icons.Rounded.Share,
            label = "Share",
            onClick = { shareVideo(context, video) },
          )
          PlayerActionPill(
            icon = Icons.Rounded.Info,
            label = "Details",
            onClick = { showInfoDialog = true },
          )
        }

        // Optional A-B Repeat Control Strip
        AnimatedVisibility(visible = showAbBar) {
          LiquidGlassCard(
            cornerRadius = 16.dp,
            elevation = 4.dp,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 6.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "A: ${abStartMs?.let(Formatters::formatDuration) ?: "--"}   B: ${abEndMs?.let(Formatters::formatDuration) ?: "--"}",
                color = SoftWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniChip("Set A") { VidWizPlaybackBridge.setAbStart(positionMs) }
                MiniChip("Set B") { VidWizPlaybackBridge.setAbEnd(positionMs) }
                MiniChip("Clear") { VidWizPlaybackBridge.clearAbLoop() }
              }
            }
          }
        }

        Spacer(Modifier.height(10.dp))

        // Playlist / Up Next Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Playlist • ${folderName ?: "Queue"}",
            color = PureWhite,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
          )
          val idx = queue.indexOfFirst { it.uri == video.uri }
          Text(
            text = if (idx >= 0) "${idx + 1} / ${queue.size}" else "${queue.size} videos",
            color = CoolSilver,
            fontSize = 12.sp,
          )
        }

        // Scrollable Playlist Below
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          itemsIndexed(queue, key = { index, item -> "${item.id}_${item.uri}_$index" }) { idx, item ->
            CompactQueueVideoRow(
              video = item,
              thumbnailCache = thumbnailCache,
              onMetaExtracted = onMetaExtracted,
              isPlayingNow = item.uri == video.uri,
              onClick = { onJumpToIndex(idx) },
            )
          }
        }
      }
    }
  }

  // Speed Dialog
  if (showSpeedDialog) {
    SpeedPickerDialog(
      currentSpeed = playbackSpeed,
      onDismiss = { showSpeedDialog = false },
      onSelectSpeed = { speed ->
        playbackSpeed = speed
        VidWizPlaybackBridge.activePlayer?.setPlaybackSpeed(speed)
      },
    )
  }

  // Audio & Subtitles Dialog
  if (showTracksDialog) {
    TracksSelectorDialog(
      player = VidWizPlaybackBridge.activePlayer,
      onDismiss = { showTracksDialog = false },
      onLoadExternalSubtitle = {
        showTracksDialog = false
        subtitlePicker.launch(arrayOf("*/*"))
      },
    )
  }

  // Sleep Timer Dialog
  if (showSleepDialog) {
    SleepTimerDialog(
      activeEndMillis = sleepTimerEnd,
      stopAfterCurrent = stopAfterCurrent,
      onDismiss = { showSleepDialog = false },
      onSelectMinutes = { mins ->
        VidWizPlaybackBridge.setSleepTimerMinutes(mins)
        showSleepDialog = false
      },
      onSelectEndOfVideo = {
        VidWizPlaybackBridge.setStopAfterCurrent(true)
        showSleepDialog = false
      },
      onCancelTimer = {
        VidWizPlaybackBridge.cancelSleepTimer()
        showSleepDialog = false
      },
    )
  }

  if (showPlaylistDialog) {
    AddToPlaylistDialog(
      video = video,
      playlists = playlists,
      onDismiss = { showPlaylistDialog = false },
      onSelectPlaylist = { plId -> onAddToPlaylist(plId, video.id) },
      onCreateAndAdd = { name -> onCreatePlaylistAndAdd(name, video.id) },
    )
  }

  if (showInfoDialog) {
    VideoInfoDialog(
      video = video,
      folderName = folderName,
      onDismiss = { showInfoDialog = false },
    )
  }
}

@Composable
private fun PlayerActionPill(
  icon: ImageVector,
  label: String,
  active: Boolean = false,
  accentRed: Boolean = false,
  onClick: () -> Unit,
) {
  val bg = when {
    active && accentRed -> Color(0x30E53935)
    active -> PureWhite
    else -> Color(0x18FFFFFF)
  }
  val border = when {
    active && accentRed -> VidWizRed.copy(alpha = 0.7f)
    active -> PureWhite
    else -> GlassBorderSubtle
  }
  val tint = when {
    active && accentRed -> VidWizRed
    active -> ObsidianBlack
    else -> PureWhite
  }

  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(bg)
      .border(1.dp, border, RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    Text(label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
private fun MiniChip(label: String, onClick: () -> Unit) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(Color(0x22FFFFFF))
      .border(1.dp, GlassBorderSubtle, RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 5.dp),
  ) {
    Text(label, color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
private fun SpeedPickerDialog(
  currentSpeed: Float,
  onDismiss: () -> Unit,
  onSelectSpeed: (Float) -> Unit,
) {
  var sliderSpeed by remember { mutableFloatStateOf(currentSpeed) }
  val presets = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

  Dialog(onDismissRequest = onDismiss) {
    LiquidGlassCard(
      cornerRadius = 24.dp,
      fillColor = GlassDialogFill,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text("Playback Speed", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
          text = Formatters.formatSpeed(sliderSpeed),
          color = VidWizRed,
          fontSize = 26.sp,
          fontWeight = FontWeight.ExtraBold,
        )
        Slider(
          value = sliderSpeed,
          valueRange = 0.25f..3.0f,
          onValueChange = {
            val snapped = (it * 20f).roundToInt() / 20f
            sliderSpeed = snapped
            onSelectSpeed(snapped)
          },
          colors = SliderDefaults.colors(
            thumbColor = VidWizRed,
            activeTrackColor = VidWizRed,
            inactiveTrackColor = VidWizRedTrack,
          ),
        )
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          presets.forEach { speed ->
            val selected = kotlin.math.abs(sliderSpeed - speed) < 0.03f
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(50))
                .background(if (selected) PureWhite else Color(0x18FFFFFF))
                .clickable {
                  sliderSpeed = speed
                  onSelectSpeed(speed)
                }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = Formatters.formatSpeed(speed).removeSuffix("×") + "x",
                color = if (selected) ObsidianBlack else SoftWhite,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
        Spacer(Modifier.height(14.dp))
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = ObsidianBlack),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Done", color = ObsidianBlack, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
private fun TracksSelectorDialog(
  player: Player?,
  onDismiss: () -> Unit,
  onLoadExternalSubtitle: () -> Unit,
) {
  val tracks: Tracks? = player?.currentTracks

  Dialog(onDismissRequest = onDismiss) {
    LiquidGlassCard(
      cornerRadius = 24.dp,
      fillColor = GlassDialogFill,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Audio & Subtitles", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)

        Text("Audio Tracks", color = CoolSilver, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        val audioGroups = tracks?.groups?.filter { it.type == C.TRACK_TYPE_AUDIO }.orEmpty()
        if (audioGroups.isEmpty()) {
          Text("Default audio track", color = MutedGrey, fontSize = 12.5.sp)
        } else {
          audioGroups.forEachIndexed { gIdx, group ->
            for (tIdx in 0 until group.length) {
              val fmt = group.getTrackFormat(tIdx)
              val label = listOfNotNull(fmt.label, fmt.language?.uppercase()).joinToString(" • ")
                .ifBlank { "Audio ${gIdx + 1}.${tIdx + 1}" }
              val selected = group.isTrackSelected(tIdx)
              SelectableTrackRow(label = label, selected = selected) {
                val p = player ?: return@SelectableTrackRow
                p.trackSelectionParameters = p.trackSelectionParameters.buildUpon()
                  .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, tIdx))
                  .build()
                onDismiss()
              }
            }
          }
        }

        Spacer(Modifier.height(4.dp))
        Text("Subtitle Tracks", color = CoolSilver, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        val textGroups = tracks?.groups?.filter { it.type == C.TRACK_TYPE_TEXT }.orEmpty()
        val subsDisabled = player?.trackSelectionParameters?.disabledTrackTypes?.contains(C.TRACK_TYPE_TEXT) == true
        SelectableTrackRow(label = "Off", selected = subsDisabled || textGroups.none { it.isSelected }) {
          val p = player ?: return@SelectableTrackRow
          p.trackSelectionParameters = p.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
          onDismiss()
        }
        textGroups.forEachIndexed { gIdx, group ->
          for (tIdx in 0 until group.length) {
            val fmt = group.getTrackFormat(tIdx)
            val label = listOfNotNull(fmt.label, fmt.language?.uppercase()).joinToString(" • ")
              .ifBlank { "Subtitle ${gIdx + 1}.${tIdx + 1}" }
            val selected = !subsDisabled && group.isTrackSelected(tIdx)
            SelectableTrackRow(label = label, selected = selected) {
              val p = player ?: return@SelectableTrackRow
              p.trackSelectionParameters = p.trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, tIdx))
                .build()
              onDismiss()
            }
          }
        }

        Spacer(Modifier.height(6.dp))
        Button(
          onClick = onLoadExternalSubtitle,
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0x26FFFFFF), contentColor = PureWhite),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Load External Subtitle (.srt / .vtt)", color = PureWhite, fontSize = 12.5.sp)
        }
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = ObsidianBlack),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Close", color = ObsidianBlack, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun SelectableTrackRow(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(if (selected) Color(0x28E53935) else Color(0x14FFFFFF))
      .border(1.dp, if (selected) VidWizRed.copy(alpha = 0.7f) else GlassBorderSubtle, RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, color = PureWhite, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    if (selected) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(VidWizRed),
      )
    }
  }
}

@Composable
private fun SleepTimerDialog(
  activeEndMillis: Long?,
  stopAfterCurrent: Boolean,
  onDismiss: () -> Unit,
  onSelectMinutes: (Int) -> Unit,
  onSelectEndOfVideo: () -> Unit,
  onCancelTimer: () -> Unit,
) {
  val presets = listOf(5, 15, 30, 45, 60)
  Dialog(onDismissRequest = onDismiss) {
    LiquidGlassCard(
      cornerRadius = 24.dp,
      fillColor = GlassDialogFill,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Sleep Timer", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (activeEndMillis != null) {
          val minsLeft = ((activeEndMillis - System.currentTimeMillis()) / 60_000L).coerceAtLeast(0L) + 1
          Text("Active • stops in ~${minsLeft}m", color = VidWizRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        } else if (stopAfterCurrent) {
          Text("Active • stops at end of video", color = VidWizRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        presets.forEach { m ->
          SelectableTrackRow(label = "$m minutes", selected = false) { onSelectMinutes(m) }
        }
        SelectableTrackRow(label = "End of current video", selected = stopAfterCurrent) { onSelectEndOfVideo() }
        if (activeEndMillis != null || stopAfterCurrent) {
          Button(
            onClick = onCancelTimer,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0x30E53935), contentColor = PureWhite),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("Turn Off Timer", color = PureWhite, fontWeight = FontWeight.SemiBold)
          }
        }
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = ObsidianBlack),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Close", color = ObsidianBlack, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
