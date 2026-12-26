package com.ex0skeleton.vidwiz.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

data class ExtractedVideoMeta(
  val durationMs: Long,
  val width: Int,
  val height: Int,
  val thumbnailPath: String?,
)

class ThumbnailCache(private val context: Context) {
  private val thumbDir = File(context.cacheDir, "thumbnails").apply { mkdirs() }
  private val extractLimiter = Semaphore(2)

  private val maxMemKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
  private val memoryCache = object : LruCache<String, Bitmap>(maxMemKb / 8) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
  }

  private fun cacheFileFor(uri: String): File {
    val digest = MessageDigest.getInstance("SHA-256").digest(uri.toByteArray())
    val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
    return File(thumbDir, "$hex.jpg")
  }

  suspend fun getOrCreateThumbnail(
    uriString: String,
    existingPath: String? = null,
    onMetaExtracted: (suspend (ExtractedVideoMeta) -> Unit)? = null,
  ): Bitmap? {
    memoryCache.get(uriString)?.let { return it }

    return withContext(Dispatchers.IO) {
      val diskFile = existingPath?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
        ?: cacheFileFor(uriString).takeIf { it.exists() && it.length() > 0L }

      if (diskFile != null) {
        val decoded = runCatching { BitmapFactory.decodeFile(diskFile.absolutePath) }.getOrNull()
        if (decoded != null) {
          memoryCache.put(uriString, decoded)
          return@withContext decoded
        }
      }

      extractLimiter.withPermit {
        memoryCache.get(uriString)?.let { return@withPermit it }
        val meta = extractMetadataAndSaveThumb(uriString)
        if (meta != null) {
          onMetaExtracted?.invoke(meta)
          val path = meta.thumbnailPath
          if (path != null) {
            val bmp = runCatching { BitmapFactory.decodeFile(path) }.getOrNull()
            if (bmp != null) {
              memoryCache.put(uriString, bmp)
              return@withPermit bmp
            }
          }
        }
        null
      }
    }
  }

  suspend fun extractMetadataAndSaveThumb(uriString: String): ExtractedVideoMeta? = withContext(Dispatchers.IO) {
    val retriever = MediaMetadataRetriever()
    try {
      retriever.setDataSource(context, Uri.parse(uriString))
      val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
      val rawW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
      val rawH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
      val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
      val width = if (rotation == 90 || rotation == 270) rawH else rawW
      val height = if (rotation == 90 || rotation == 270) rawW else rawH

      // Grab frame around 12% into the video (avoiding pure black intro frames)
      val frameTimeUs = when {
        duration > 10_000L -> (duration * 120L).coerceAtMost(30_000_000L) // ~12% in us, max 30s
        duration > 2_000L -> duration * 500L
        else -> 0L
      }
      val rawFrame = runCatching {
        retriever.getFrameAtTime(frameTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
          ?: retriever.frameAtTime
      }.getOrNull()

      var savedPath: String? = null
      if (rawFrame != null) {
        val targetW = 640
        val scale = if (rawFrame.width > targetW) targetW.toFloat() / rawFrame.width else 1f
        val scaled = if (scale < 1f) {
          Bitmap.createScaledBitmap(
            rawFrame,
            targetW,
            (rawFrame.height * scale).toInt().coerceAtLeast(1),
            true,
          ).also {
            if (it !== rawFrame) rawFrame.recycle()
          }
        } else {
          rawFrame
        }
        val outFile = cacheFileFor(uriString)
        runCatching {
          FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
          }
          savedPath = outFile.absolutePath
          memoryCache.put(uriString, scaled)
        }
      }

      ExtractedVideoMeta(
        durationMs = duration,
        width = width,
        height = height,
        thumbnailPath = savedPath,
      )
    } catch (_: Throwable) {
      null
    } finally {
      runCatching { retriever.release() }
    }
  }

  suspend fun probeDurationAndDimensions(uriString: String): ExtractedVideoMeta? = withContext(Dispatchers.IO) {
    val retriever = MediaMetadataRetriever()
    try {
      retriever.setDataSource(context, Uri.parse(uriString))
      val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
      val rawW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
      val rawH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
      val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
      ExtractedVideoMeta(
        durationMs = duration,
        width = if (rotation == 90 || rotation == 270) rawH else rawW,
        height = if (rotation == 90 || rotation == 270) rawW else rawH,
        thumbnailPath = null,
      )
    } catch (_: Throwable) {
      null
    } finally {
      runCatching { retriever.release() }
    }
  }

  fun clearAll() {
    memoryCache.evictAll()
    runCatching {
      thumbDir.listFiles()?.forEach { it.delete() }
    }
  }

  fun cacheSizeBytes(): Long {
    return runCatching {
      thumbDir.listFiles()?.sumOf { it.length() } ?: 0L
    }.getOrDefault(0L)
  }
}
