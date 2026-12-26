package com.ex0skeleton.vidwiz

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.ex0skeleton.vidwiz.media.VidWizPlaybackBridge
import com.ex0skeleton.vidwiz.media.VidWizPlaybackService
import com.ex0skeleton.vidwiz.ui.screens.VidWizRootScreen
import com.ex0skeleton.vidwiz.ui.theme.ObsidianBlack
import com.ex0skeleton.vidwiz.ui.theme.VidWizTheme

class MainActivity : ComponentActivity() {

  private val viewModel: VidWizViewModel by viewModels {
    VidWizViewModel.Factory(application, (application as VidWizApp).container)
  }

  private var isInPipMode by mutableStateOf(false)

  private val notifPermissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) {}

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
      ) {
        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }

    handleIncomingIntent(intent)

    setContent {
      VidWizTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = ObsidianBlack,
        ) {
          VidWizRootScreen(
            viewModel = viewModel,
            isInPipMode = isInPipMode,
            onEnterPip = { enterVidWizPip() },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleIncomingIntent(intent)
  }

  private fun handleIncomingIntent(intent: Intent?) {
    if (intent == null) return
    if (intent.getBooleanExtra(VidWizPlaybackService.EXTRA_OPEN_PLAYER, false)) {
      viewModel.openPlayerScreen()
      return
    }
    if (intent.action == Intent.ACTION_VIEW) {
      intent.data?.let { uri ->
        viewModel.playExternalUri(uri)
      }
    }
  }

  private fun enterVidWizPip() {
    val video = VidWizPlaybackBridge.currentVideo.value ?: return
    val ratio = if (video.width > 0 && video.height > 0) {
      Rational(video.width.coerceIn(1, 2390), video.height.coerceIn(1, 2390))
    } else {
      Rational(16, 9)
    }
    runCatching {
      enterPictureInPictureMode(
        PictureInPictureParams.Builder()
          .setAspectRatio(ratio)
          .build()
      )
    }
  }

  override fun onUserLeaveHint() {
    super.onUserLeaveHint()
    if (viewModel.settings.value.autoPipEnabled &&
      viewModel.showPlayerScreen.value &&
      VidWizPlaybackBridge.isPlaying.value
    ) {
      enterVidWizPip()
    }
  }

  override fun onPictureInPictureModeChanged(
    isInPictureInPictureMode: Boolean,
    newConfig: Configuration,
  ) {
    super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
    isInPipMode = isInPictureInPictureMode
  }
}
