package com.ex0skeleton.vidwiz.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ex0skeleton.vidwiz.data.model.AppResizeMode
import com.ex0skeleton.vidwiz.data.model.FolderSortOption
import com.ex0skeleton.vidwiz.data.model.VideoSortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vidWizDataStore by preferencesDataStore(name = "vidwiz_settings")

data class PlayerSettings(
  val backgroundPlaybackEnabled: Boolean = true,
  val autoPipEnabled: Boolean = true,
  val resumePlayback: Boolean = true,
  val autoPlayNext: Boolean = true,
  val keepScreenOn: Boolean = true,
  val gesturesEnabled: Boolean = true,
  val doubleTapSeekSeconds: Int = 10,
  val defaultPlaybackSpeed: Float = 1.0f,
  val defaultResizeMode: AppResizeMode = AppResizeMode.FIT,
  val defaultVideoSort: VideoSortOption = VideoSortOption.NAME_ASC,
  val defaultFolderSort: FolderSortOption = FolderSortOption.NAME_ASC,
  val includeSubfolders: Boolean = true,
)

class SettingsRepository(private val context: Context) {
  private object Keys {
    val BACKGROUND_PLAY = booleanPreferencesKey("background_play")
    val AUTO_PIP = booleanPreferencesKey("auto_pip")
    val RESUME_PLAYBACK = booleanPreferencesKey("resume_playback")
    val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val GESTURES = booleanPreferencesKey("gestures_enabled")
    val SEEK_SECONDS = intPreferencesKey("seek_seconds")
    val SPEED = floatPreferencesKey("default_speed")
    val RESIZE_MODE = stringPreferencesKey("resize_mode")
    val VIDEO_SORT = stringPreferencesKey("video_sort")
    val FOLDER_SORT = stringPreferencesKey("folder_sort")
    val INCLUDE_SUBFOLDERS = booleanPreferencesKey("include_subfolders")
  }

  val settingsFlow: Flow<PlayerSettings> = context.vidWizDataStore.data.map { p ->
    PlayerSettings(
      backgroundPlaybackEnabled = p[Keys.BACKGROUND_PLAY] ?: true,
      autoPipEnabled = p[Keys.AUTO_PIP] ?: true,
      resumePlayback = p[Keys.RESUME_PLAYBACK] ?: true,
      autoPlayNext = p[Keys.AUTO_PLAY_NEXT] ?: true,
      keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
      gesturesEnabled = p[Keys.GESTURES] ?: true,
      doubleTapSeekSeconds = p[Keys.SEEK_SECONDS] ?: 10,
      defaultPlaybackSpeed = p[Keys.SPEED] ?: 1.0f,
      defaultResizeMode = p[Keys.RESIZE_MODE]?.let { name ->
        AppResizeMode.entries.firstOrNull { it.name == name }
      } ?: AppResizeMode.FIT,
      defaultVideoSort = p[Keys.VIDEO_SORT]?.let { name ->
        VideoSortOption.entries.firstOrNull { it.name == name }
      } ?: VideoSortOption.NAME_ASC,
      defaultFolderSort = p[Keys.FOLDER_SORT]?.let { name ->
        FolderSortOption.entries.firstOrNull { it.name == name }
      } ?: FolderSortOption.NAME_ASC,
      includeSubfolders = p[Keys.INCLUDE_SUBFOLDERS] ?: true,
    )
  }

  suspend fun setBackgroundPlayback(enabled: Boolean) =
    context.vidWizDataStore.edit { it[Keys.BACKGROUND_PLAY] = enabled }

  suspend fun setAutoPip(enabled: Boolean) =
    context.vidWizDataStore.edit { it[Keys.AUTO_PIP] = enabled }

  suspend fun setResumePlayback(enabled: Boolean) =
    context.vidWizDataStore.edit { it[Keys.RESUME_PLAYBACK] = enabled }

  suspend fun setAutoPlayNext(enabled: Boolean) =
    context.vidWizDataStore.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }

  suspend fun setKeepScreenOn(enabled: Boolean) =
    context.vidWizDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }

  suspend fun setGesturesEnabled(enabled: Boolean) =
    context.vidWizDataStore.edit { it[Keys.GESTURES] = enabled }

  suspend fun setDoubleTapSeekSeconds(seconds: Int) =
    context.vidWizDataStore.edit { it[Keys.SEEK_SECONDS] = seconds.coerceIn(5, 60) }

  suspend fun setDefaultSpeed(speed: Float) =
    context.vidWizDataStore.edit { it[Keys.SPEED] = speed.coerceIn(0.25f, 3.0f) }

  suspend fun setDefaultResizeMode(mode: AppResizeMode) =
    context.vidWizDataStore.edit { it[Keys.RESIZE_MODE] = mode.name }

  suspend fun setDefaultVideoSort(sort: VideoSortOption) =
    context.vidWizDataStore.edit { it[Keys.VIDEO_SORT] = sort.name }

  suspend fun setDefaultFolderSort(sort: FolderSortOption) =
    context.vidWizDataStore.edit { it[Keys.FOLDER_SORT] = sort.name }

  suspend fun setIncludeSubfolders(enabled: Boolean) =
    context.vidWizDataStore.edit { it[Keys.INCLUDE_SUBFOLDERS] = enabled }
}
