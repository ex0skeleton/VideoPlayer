package com.ex0skeleton.vidwiz.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ex0skeleton.vidwiz.data.prefs.PlayerSettings
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.ui.components.LiquidGlassCard
import com.ex0skeleton.vidwiz.ui.theme.CoolSilver
import com.ex0skeleton.vidwiz.ui.theme.GlassBorderSubtle
import com.ex0skeleton.vidwiz.ui.theme.ObsidianBlack
import com.ex0skeleton.vidwiz.ui.theme.PureWhite
import com.ex0skeleton.vidwiz.ui.theme.SoftWhite
import com.ex0skeleton.vidwiz.ui.theme.VidWizRed

@Composable
fun SettingsScreen(
  settings: PlayerSettings,
  cacheSizeBytes: Long,
  onBack: () -> Unit,
  onBackgroundPlaybackChange: (Boolean) -> Unit,
  onAutoPipChange: (Boolean) -> Unit,
  onResumePlaybackChange: (Boolean) -> Unit,
  onAutoPlayNextChange: (Boolean) -> Unit,
  onKeepScreenOnChange: (Boolean) -> Unit,
  onGesturesChange: (Boolean) -> Unit,
  onIncludeSubfoldersChange: (Boolean) -> Unit,
  onDoubleTapSeekChange: (Int) -> Unit,
  onDefaultSpeedChange: (Float) -> Unit,
  onRescanAll: () -> Unit,
  onClearHistory: () -> Unit,
  onClearThumbnailCache: () -> Unit,
) {
  BackHandler { onBack() }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
      }
      Spacer(Modifier.width(4.dp))
      Text("Settings", color = PureWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }

    SectionLabel("Playback")

    ToggleSettingCard(
      icon = Icons.Rounded.Headphones,
      title = "Background Playback",
      subtitle = "Keep playing even when you close the app or lock screen",
      checked = settings.backgroundPlaybackEnabled,
      onCheckedChange = onBackgroundPlaybackChange,
    )

    ToggleSettingCard(
      icon = Icons.Rounded.PictureInPictureAlt,
      title = "Auto Picture-in-Picture",
      subtitle = "Float video window when leaving the player",
      checked = settings.autoPipEnabled,
      onCheckedChange = onAutoPipChange,
    )

    ToggleSettingCard(
      icon = Icons.Rounded.Restore,
      title = "Resume Playback",
      subtitle = "Continue videos from where you left off",
      checked = settings.resumePlayback,
      onCheckedChange = onResumePlaybackChange,
    )

    ToggleSettingCard(
      icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
      title = "Auto-Play Next",
      subtitle = "Automatically play the next video in the folder/playlist",
      checked = settings.autoPlayNext,
      onCheckedChange = onAutoPlayNextChange,
    )

    ToggleSettingCard(
      icon = Icons.Rounded.LightMode,
      title = "Keep Screen On",
      subtitle = "Prevent display sleep while video is playing",
      checked = settings.keepScreenOn,
      onCheckedChange = onKeepScreenOnChange,
    )

    ToggleSettingCard(
      icon = Icons.Rounded.TouchApp,
      title = "Touch Gestures",
      subtitle = "Swipe for brightness, volume, seek, and double-tap skip",
      checked = settings.gesturesEnabled,
      onCheckedChange = onGesturesChange,
    )

    // Double-Tap Seek Duration Chips
    LiquidGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.FastForward, contentDescription = null, tint = PureWhite)
          Spacer(Modifier.width(12.dp))
          Column {
            Text("Double-Tap Seek", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("Skip backward or forward by ${settings.doubleTapSeekSeconds}s", color = CoolSilver, fontSize = 12.sp)
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(5, 10, 15, 30).forEach { sec ->
            val selected = settings.doubleTapSeekSeconds == sec
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(50))
                .background(if (selected) PureWhite else Color(0x18FFFFFF))
                .border(1.dp, if (selected) PureWhite else GlassBorderSubtle, RoundedCornerShape(50))
                .clickable { onDoubleTapSeekChange(sec) }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${sec}s",
                color = if (selected) ObsidianBlack else SoftWhite,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }

    // Default Playback Speed
    LiquidGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Speed, contentDescription = null, tint = PureWhite)
          Spacer(Modifier.width(12.dp))
          Column {
            Text("Default Speed", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("Starts new videos at ${Formatters.formatSpeed(settings.defaultPlaybackSpeed)}", color = CoolSilver, fontSize = 12.sp)
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
            val selected = kotlin.math.abs(settings.defaultPlaybackSpeed - spd) < 0.03f
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(50))
                .background(if (selected) PureWhite else Color(0x18FFFFFF))
                .border(1.dp, if (selected) PureWhite else GlassBorderSubtle, RoundedCornerShape(50))
                .clickable { onDefaultSpeedChange(spd) }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = Formatters.formatSpeed(spd).removeSuffix("×") + "x",
                color = if (selected) ObsidianBlack else SoftWhite,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }

    SectionLabel("Folders & Storage")

    ToggleSettingCard(
      icon = Icons.Rounded.CreateNewFolder,
      title = "Include Subfolders",
      subtitle = "Scan nested folders when importing or syncing",
      checked = settings.includeSubfolders,
      onCheckedChange = onIncludeSubfoldersChange,
    )

    ActionSettingCard(
      icon = Icons.Rounded.Refresh,
      title = "Sync All Imported Folders",
      subtitle = "Detect newly added or removed video files",
      onClick = onRescanAll,
    )

    ActionSettingCard(
      icon = Icons.Rounded.DeleteSweep,
      title = "Clear Watch History",
      subtitle = "Reset all progress bars and recently played logs",
      accentRed = true,
      onClick = onClearHistory,
    )

    ActionSettingCard(
      icon = Icons.Rounded.CleaningServices,
      title = "Clear Thumbnail Cache",
      subtitle = "Currently using ${Formatters.formatFileSize(cacheSizeBytes)}",
      onClick = onClearThumbnailCache,
    )

    Spacer(Modifier.height(24.dp))
  }
}

@Composable
private fun SectionLabel(text: String) {
  Text(
    text = text,
    color = SoftWhite,
    fontSize = 14.sp,
    fontWeight = FontWeight.SemiBold,
    modifier = Modifier.padding(top = 6.dp, start = 4.dp),
  )
}

@Composable
private fun ToggleSettingCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  LiquidGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Icon(icon, contentDescription = null, tint = PureWhite)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.padding(end = 8.dp)) {
          Text(title, color = PureWhite, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
          Text(subtitle, color = CoolSilver, fontSize = 12.sp)
        }
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
          checkedThumbColor = ObsidianBlack,
          checkedTrackColor = PureWhite,
          uncheckedThumbColor = CoolSilver,
          uncheckedTrackColor = Color(0x28FFFFFF),
        ),
      )
    }
  }
}

@Composable
private fun ActionSettingCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accentRed: Boolean = false,
  onClick: () -> Unit,
) {
  LiquidGlassCard(
    cornerRadius = 20.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = if (accentRed) VidWizRed else PureWhite)
      Spacer(Modifier.width(12.dp))
      Column {
        Text(
          title,
          color = if (accentRed) VidWizRed else PureWhite,
          fontSize = 14.5.sp,
          fontWeight = FontWeight.SemiBold,
        )
        Text(subtitle, color = CoolSilver, fontSize = 12.sp)
      }
    }
  }
}
