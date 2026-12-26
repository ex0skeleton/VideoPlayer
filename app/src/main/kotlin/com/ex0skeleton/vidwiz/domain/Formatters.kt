package com.ex0skeleton.vidwiz.domain

import java.text.DecimalFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object Formatters {
  private val sizeFormat = DecimalFormat("#,##0.#")

  fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
      String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
      String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
  }

  fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
      gb >= 1.0 -> "${sizeFormat.format(gb)} GB"
      mb >= 1.0 -> "${sizeFormat.format(mb)} MB"
      kb >= 1.0 -> "${sizeFormat.format(kb)} KB"
      else -> "$bytes B"
    }
  }

  fun formatResolution(width: Int, height: Int): String? {
    if (width <= 0 || height <= 0) return null
    val maxDim = maxOf(width, height)
    val minDim = minOf(width, height)
    return when {
      maxDim >= 3800 || minDim >= 2100 -> "4K"
      maxDim >= 2500 || minDim >= 1400 -> "1440p"
      maxDim >= 1900 || minDim >= 1060 -> "1080p"
      maxDim >= 1260 || minDim >= 700 -> "720p"
      minDim >= 460 -> "480p"
      else -> "${width}×${height}"
    }
  }

  fun formatRelativeDate(millis: Long): String {
    if (millis <= 0L) return "Unknown date"
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    val days = ChronoUnit.DAYS.between(date, today)
    return when {
      days <= 0L -> "Today"
      days == 1L -> "Yesterday"
      days < 7L -> "$days days ago"
      days < 30L -> {
        val weeks = days / 7L
        if (weeks == 1L) "1 week ago" else "$weeks weeks ago"
      }
      date.year == today.year -> date.format(DateTimeFormatter.ofPattern("MMM d"))
      else -> date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    }
  }

  fun stripExtension(fileName: String): String {
    val dot = fileName.lastIndexOf('.')
    return if (dot > 0) fileName.substring(0, dot) else fileName
  }

  fun formatSpeed(speed: Float): String {
    return if (speed % 1f == 0f) {
      "${speed.toInt()}.0×"
    } else {
      val trimmed = String.format(Locale.US, "%.2f", speed).trimEnd('0').trimEnd('.')
      "${trimmed}×"
    }
  }

  /**
   * Natural alphanumeric comparator so "Episode 2" sorts before "Episode 10".
   */
  fun naturalCompare(a: String, b: String): Int {
    var i = 0
    var j = 0
    val la = a.length
    val lb = b.length
    while (i < la && j < lb) {
      val ca = a[i]
      val cb = b[j]
      if (ca.isDigit() && cb.isDigit()) {
        val startA = i
        val startB = j
        while (i < la && a[i].isDigit()) i++
        while (j < lb && b[j].isDigit()) j++
        val numA = a.substring(startA, i).trimStart('0').ifEmpty { "0" }
        val numB = b.substring(startB, j).trimStart('0').ifEmpty { "0" }
        if (numA.length != numB.length) return numA.length.compareTo(numB.length)
        val cmp = numA.compareTo(numB)
        if (cmp != 0) return cmp
      } else {
        val lcA = ca.lowercaseChar()
        val lcB = cb.lowercaseChar()
        if (lcA != lcB) return lcA.compareTo(lcB)
        i++
        j++
      }
    }
    return la.compareTo(lb)
  }
}
