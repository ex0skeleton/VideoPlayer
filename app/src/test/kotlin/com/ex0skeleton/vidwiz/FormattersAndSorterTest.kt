package com.ex0skeleton.vidwiz

import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.data.model.VideoSortOption
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.domain.VideoSorter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattersAndSorterTest {

  @Test
  fun formatDuration_handlesMinutesAndHours() {
    assertEquals("0:00", Formatters.formatDuration(0L))
    assertEquals("1:05", Formatters.formatDuration(65_000L))
    assertEquals("1:02:03", Formatters.formatDuration(3_723_000L))
  }

  @Test
  fun naturalCompare_sortsNumbersNaturally() {
    assertTrue(Formatters.naturalCompare("Episode 2", "Episode 10") < 0)
    assertTrue(Formatters.naturalCompare("Video 10", "Video 2") > 0)
    assertEquals(0, Formatters.naturalCompare("intro", "INTRO"))
  }

  @Test
  fun sortVideos_defaultNameAsc_isNaturalOrder() {
    val list = listOf(
      VideoItemEntity(id = 1, folderId = 1, uri = "u1", fileName = "Ep 10.mp4", title = "Ep 10"),
      VideoItemEntity(id = 2, folderId = 1, uri = "u2", fileName = "Ep 2.mp4", title = "Ep 2"),
      VideoItemEntity(id = 3, folderId = 1, uri = "u3", fileName = "Ep 1.mp4", title = "Ep 1"),
    )
    val sorted = VideoSorter.sortVideos(list, VideoSortOption.NAME_ASC)
    assertEquals(listOf("Ep 1", "Ep 2", "Ep 10"), sorted.map { it.title })
  }

  @Test
  fun sortVideos_byDurationLongest() {
    val list = listOf(
      VideoItemEntity(id = 1, folderId = 1, uri = "u1", fileName = "a.mp4", title = "A", durationMs = 5_000L),
      VideoItemEntity(id = 2, folderId = 1, uri = "u2", fileName = "b.mp4", title = "B", durationMs = 90_000L),
      VideoItemEntity(id = 3, folderId = 1, uri = "u3", fileName = "c.mp4", title = "C", durationMs = 30_000L),
    )
    val sorted = VideoSorter.sortVideos(list, VideoSortOption.DURATION_LONGEST)
    assertEquals(listOf("B", "C", "A"), sorted.map { it.title })
  }

  @Test
  fun stripExtension_removesLastExtensionOnly() {
    assertEquals("my.movie.2026", Formatters.stripExtension("my.movie.2026.mkv"))
    assertEquals("clip", Formatters.stripExtension("clip"))
  }
}
