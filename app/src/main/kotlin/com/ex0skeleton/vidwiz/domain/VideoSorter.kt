package com.ex0skeleton.vidwiz.domain

import com.ex0skeleton.vidwiz.data.model.FolderSortOption
import com.ex0skeleton.vidwiz.data.model.FolderWithStats
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.data.model.VideoSortOption

object VideoSorter {
  fun sortVideos(videos: List<VideoItemEntity>, sortOption: VideoSortOption): List<VideoItemEntity> {
    return when (sortOption) {
      VideoSortOption.NAME_ASC -> videos.sortedWith { a, b -> Formatters.naturalCompare(a.title, b.title) }
      VideoSortOption.NAME_DESC -> videos.sortedWith { a, b -> Formatters.naturalCompare(b.title, a.title) }
      VideoSortOption.DATE_NEWEST -> videos.sortedByDescending { it.lastModifiedMs.takeIf { d -> d > 0 } ?: it.addedAtMillis }
      VideoSortOption.DATE_OLDEST -> videos.sortedBy { it.lastModifiedMs.takeIf { d -> d > 0 } ?: it.addedAtMillis }
      VideoSortOption.DURATION_LONGEST -> videos.sortedByDescending { it.durationMs }
      VideoSortOption.DURATION_SHORTEST -> videos.sortedBy { if (it.durationMs <= 0L) Long.MAX_VALUE else it.durationMs }
      VideoSortOption.SIZE_LARGEST -> videos.sortedByDescending { it.sizeBytes }
      VideoSortOption.SIZE_SMALLEST -> videos.sortedBy { it.sizeBytes }
      VideoSortOption.PROGRESS_HIGH -> videos.sortedByDescending { it.watchProgressFraction }
      VideoSortOption.RECENTLY_PLAYED -> videos.sortedByDescending { it.lastPlayedAtMillis }
    }
  }

  fun sortFolders(folders: List<FolderWithStats>, sortOption: FolderSortOption): List<FolderWithStats> {
    return when (sortOption) {
      FolderSortOption.NAME_ASC -> folders.sortedWith { a, b ->
        Formatters.naturalCompare(a.folder.displayName, b.folder.displayName)
      }
      FolderSortOption.NAME_DESC -> folders.sortedWith { a, b ->
        Formatters.naturalCompare(b.folder.displayName, a.folder.displayName)
      }
      FolderSortOption.DATE_ADDED -> folders.sortedByDescending { it.folder.addedAtMillis }
      FolderSortOption.VIDEO_COUNT -> folders.sortedByDescending { it.videoCount }
      FolderSortOption.RECENTLY_OPENED -> folders.sortedByDescending { it.folder.lastOpenedAtMillis }
    }
  }
}
