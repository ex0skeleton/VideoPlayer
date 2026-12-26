package com.ex0skeleton.vidwiz

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.ex0skeleton.vidwiz.data.VidWizRepository
import com.ex0skeleton.vidwiz.data.local.VidWizDatabase
import com.ex0skeleton.vidwiz.data.prefs.SettingsRepository
import com.ex0skeleton.vidwiz.media.ThumbnailCache

class AppContainer(app: Application) {
  val database = VidWizDatabase.get(app)
  val thumbnailCache = ThumbnailCache(app)
  val repository = VidWizRepository(app, database.dao(), thumbnailCache)
  val settings = SettingsRepository(app)
}

class VidWizApp : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    createNotificationChannel()
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NotificationManager::class.java)
      val channel = NotificationChannel(
        PLAYBACK_CHANNEL_ID,
        getString(R.string.playback_channel_name),
        NotificationManager.IMPORTANCE_LOW,
      ).apply {
        description = getString(R.string.playback_channel_desc)
        setShowBadge(false)
      }
      manager.createNotificationChannel(channel)
    }
  }

  companion object {
    const val PLAYBACK_CHANNEL_ID = "vidwiz_playback_channel"
  }
}
