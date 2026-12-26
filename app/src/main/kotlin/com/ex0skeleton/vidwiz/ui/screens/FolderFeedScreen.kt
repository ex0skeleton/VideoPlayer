package com.ex0skeleton.vidwiz.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ex0skeleton.vidwiz.data.model.FolderWithStats
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.data.model.VideoSortOption
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.domain.VideoSorter
import com.ex0skeleton.vidwiz.media.ExtractedVideoMeta
import com.ex0skeleton.vidwiz.media.ThumbnailCache
import com.ex0skeleton.vidwiz.ui.components.LiquidGlassCard
import com.ex0skeleton.vidwiz.ui.components.YouTubeVideoCard
import com.ex0skeleton.vidwiz.ui.theme.CoolSilver
import com.ex0skeleton.vidwiz.ui.theme.GlassBorderSubtle
import com.ex0skeleton.vidwiz.ui.theme.GlassDialogFill
import com.ex0skeleton.vidwiz.ui.theme.MutedGrey
import com.ex0skeleton.vidwiz.ui.theme.ObsidianBlack
import com.ex0skeleton.vidwiz.ui.theme.PureWhite
import com.ex0skeleton.vidwiz.ui.theme.SoftWhite
import com.ex0skeleton.vidwiz.ui.theme.VidWizRed
import com.ex0skeleton.vidwiz.ui.theme.VidWizRedTrack

/**
 * YouTube-style feed for an opened imported folder:
 * big 16:9 thumbnails, red watch progress bars, duration badges, natural name sort default,
 * Play All / Shuffle pills, search, and rescan.
 */
@Composable
fun FolderFeedScreen(
  folderStats: FolderWithStats,
  videos: List<VideoItemEntity>,
  defaultSort: VideoSortOption,
  currentlyPlayingUri: String?,
  thumbnailCache: ThumbnailCache,
  bottomPaddingDp: Int,
  onBack: () -> Unit,
  onRescan: () -> Unit,
  onPlayQueue: (List<VideoItemEntity>, Int, Boolean) -> Unit,
  onPlayNext: (VideoItemEntity) -> Unit,
  onToggleFavorite: (VideoItemEntity) -> Unit,
  onAddToPlaylist: (VideoItemEntity) -> Unit,
  onToggleWatched: (VideoItemEntity) -> Unit,
  onShowInfo: (VideoItemEntity) -> Unit,
  onMetaExtracted: (Long, ExtractedVideoMeta) -> Unit,
) {
  var sortOption by remember(defaultSort) { mutableStateOf(defaultSort) }
  var showSortMenu by remember { mutableStateOf(false) }
  var showSearch by remember { mutableStateOf(false) }
  var searchQuery by remember { mutableStateOf("") }

  BackHandler { onBack() }

  val filteredAndSorted = remember(videos, sortOption, searchQuery) {
    val filtered = if (searchQuery.isBlank()) {
      videos
    } else {
      val q = searchQuery.trim().lowercase()
      videos.filter { it.title.lowercase().contains(q) || it.fileName.lowercase().contains(q) }
    }
    VideoSorter.sortVideos(filtered, sortOption)
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Top Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = folderStats.folder.displayName,
          color = PureWhite,
          fontSize = 19.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        val totalDur = if (folderStats.totalDurationMs > 0L) {
          " • ${Formatters.formatDuration(folderStats.totalDurationMs)}"
        } else ""
        Text(
          text = "${folderStats.videoCount} videos • ${folderStats.watchedCount} watched$totalDur",
          color = CoolSilver,
          fontSize = 11.5.sp,
          maxLines = 1,
        )
      }
      IconButton(onClick = { showSearch = !showSearch; if (!showSearch) searchQuery = "" }) {
        Icon(
          if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
          contentDescription = "Search",
          tint = PureWhite,
        )
      }
      IconButton(onClick = onRescan) {
        Icon(Icons.Rounded.Refresh, contentDescription = "Rescan folder", tint = CoolSilver)
      }
    }

    // Overall folder progress hairline (red 5% accent)
    if (folderStats.overallProgress > 0f) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .height(3.dp)
          .clip(RoundedCornerShape(50))
          .background(VidWizRedTrack),
      ) {
        Box(
          modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(folderStats.overallProgress)
            .background(VidWizRed),
        )
      }
      Spacer(Modifier.height(8.dp))
    }

    // Expandable search bar
    AnimatedVisibility(visible = showSearch) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search in ${folderStats.folder.displayName}...", color = MutedGrey, fontSize = 13.sp) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = Color(0xFF1D1D22),
          unfocusedContainerColor = Color(0xFF18181C),
          focusedBorderColor = PureWhite,
          unfocusedBorderColor = GlassBorderSubtle,
          focusedTextColor = PureWhite,
          unfocusedTextColor = PureWhite,
          cursorColor = PureWhite,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp),
      )
    }

    // Play All / Shuffle / Sort bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(PureWhite)
          .clickable(enabled = filteredAndSorted.isNotEmpty()) {
            onPlayQueue(filteredAndSorted, 0, false)
          }
          .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(Icons.Rounded.PlayArrow, null, tint = ObsidianBlack, modifier = Modifier.size(17.dp))
        Text("Play All", color = ObsidianBlack, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
      }

      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(Color(0x1CFFFFFF))
          .border(1.dp, GlassBorderSubtle, RoundedCornerShape(50))
          .clickable(enabled = filteredAndSorted.isNotEmpty()) {
            onPlayQueue(filteredAndSorted, 0, true)
          }
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(Icons.Rounded.Shuffle, null, tint = PureWhite, modifier = Modifier.size(16.dp))
        Text("Shuffle", color = PureWhite, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
      }

      Spacer(Modifier.weight(1f))

      Box {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x18FFFFFF))
            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(50))
            .clickable { showSortMenu = true }
            .padding(horizontal = 11.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(Icons.AutoMirrored.Rounded.Sort, null, tint = VidWizRed, modifier = Modifier.size(16.dp))
          Text(
            text = sortOption.label.substringBefore(" ("),
            color = SoftWhite,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }

        DropdownMenu(
          expanded = showSortMenu,
          onDismissRequest = { showSortMenu = false },
          containerColor = GlassDialogFill,
        ) {
          VideoSortOption.entries.forEach { opt ->
            DropdownMenuItem(
              text = {
                Text(
                  text = opt.label,
                  color = if (opt == sortOption) VidWizRed else PureWhite,
                  fontWeight = if (opt == sortOption) FontWeight.Bold else FontWeight.Normal,
                )
              },
              onClick = {
                sortOption = opt
                showSortMenu = false
              },
            )
          }
        }
      }
    }

    // YouTube-style big thumbnail video feed
    if (filteredAndSorted.isEmpty()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
      ) {
        LiquidGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = CoolSilver, modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(10.dp))
            Text("No Videos Found", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
              text = if (searchQuery.isNotBlank()) "No video matches \"$searchQuery\"." else "Tap refresh to rescan this folder.",
              color = CoolSilver,
              fontSize = 12.5.sp,
            )
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = bottomPaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        itemsIndexed(filteredAndSorted, key = { _, v -> v.id }) { idx, video ->
          YouTubeVideoCard(
            video = video,
            thumbnailCache = thumbnailCache,
            onMetaExtracted = onMetaExtracted,
            isPlayingNow = video.uri == currentlyPlayingUri,
            onClick = { onPlayQueue(filteredAndSorted, idx, false) },
            onPlayNext = { onPlayNext(video) },
            onToggleFavorite = { onToggleFavorite(video) },
            onAddToPlaylist = { onAddToPlaylist(video) },
            onToggleWatched = { onToggleWatched(video) },
            onShowInfo = { onShowInfo(video) },
          )
        }
      }
    }
  }
}
