package com.ex0skeleton.vidwiz.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueuePlayNext
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ex0skeleton.vidwiz.data.model.PlaylistEntity
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.media.ExtractedVideoMeta
import com.ex0skeleton.vidwiz.media.ThumbnailCache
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

/**
 * RemWiz-style round-sided gliding pill tab bar supporting N tabs.
 */
@Composable
fun SlidingPillTabBar(
  tabs: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  LiquidGlassCard(
    shape = RoundedCornerShape(50),
    elevation = 6.dp,
    modifier = modifier.height(46.dp),
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(4.dp),
    ) {
      val pillWidth = maxWidth / tabs.size.coerceAtLeast(1)
      val pillOffset by animateDpAsState(
        targetValue = pillWidth * selectedIndex,
        animationSpec = spring(
          dampingRatio = 0.78f,
          stiffness = Spring.StiffnessMedium,
        ),
        label = "sliding_tab_pill",
      )

      Box(
        modifier = Modifier
          .offset(x = pillOffset)
          .width(pillWidth)
          .fillMaxHeight()
          .clip(RoundedCornerShape(50))
          .background(PureWhite),
      )

      Row(modifier = Modifier.fillMaxSize()) {
        tabs.forEachIndexed { idx, label ->
          val selected = idx == selectedIndex
          val textColor by animateColorAsState(
            targetValue = if (selected) ObsidianBlack else CoolSilver,
            animationSpec = tween(160),
            label = "tab_text_$idx",
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(50))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) { onSelect(idx) },
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = textColor,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun VideoThumbnailBox(
  video: VideoItemEntity,
  thumbnailCache: ThumbnailCache,
  onMetaExtracted: (Long, ExtractedVideoMeta) -> Unit,
  modifier: Modifier = Modifier,
  isPlayingNow: Boolean = false,
  showDurationBadge: Boolean = true,
  showProgressBar: Boolean = true,
) {
  val bitmap by produceState<Bitmap?>(initialValue = null, key1 = video.uri, key2 = video.thumbnailPath) {
    value = thumbnailCache.getOrCreateThumbnail(
      uriString = video.uri,
      existingPath = video.thumbnailPath,
      onMetaExtracted = { meta -> onMetaExtracted(video.id, meta) },
    )
  }

  val progress = video.watchProgressFraction

  Box(
    modifier = modifier
      .background(Color(0xFF1A1A20)),
  ) {
    val bmp = bitmap
    if (bmp != null) {
      Image(
        bitmap = bmp.asImageBitmap(),
        contentDescription = video.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.linearGradient(
              colors = listOf(Color(0xFF1E1E24), Color(0xFF121216)),
            )
          ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Movie,
          contentDescription = null,
          tint = MutedGrey,
          modifier = Modifier.size(34.dp),
        )
      }
    }

    // Subtle bottom scrim for duration legibility
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(34.dp)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0x99000000)),
          )
        ),
    )

    if (isPlayingNow) {
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(VidWizRed)
          .padding(horizontal = 7.dp, vertical = 3.dp),
      ) {
        Text(
          text = "NOW PLAYING",
          color = PureWhite,
          fontSize = 9.5.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.5.sp,
        )
      }
    } else if (video.isWatched) {
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0xB80B0B0E))
          .padding(horizontal = 6.dp, vertical = 3.dp),
      ) {
        Text(
          text = "WATCHED",
          color = SoftWhite,
          fontSize = 9.5.sp,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    if (showDurationBadge && video.durationMs > 0L) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(horizontal = 8.dp, vertical = if (progress > 0f && showProgressBar) 9.dp else 7.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0xCC060608))
          .padding(horizontal = 6.dp, vertical = 2.dp),
      ) {
        Text(
          text = Formatters.formatDuration(video.durationMs),
          color = PureWhite,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }

    // YouTube-style red watch progress bar along bottom edge
    if (showProgressBar && progress > 0f) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .height(3.5.dp)
          .background(VidWizRedTrack),
      ) {
        Box(
          modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(progress)
            .background(VidWizRed),
        )
      }
    }
  }
}

/**
 * Big YouTube-style feed card used inside imported folders and All Videos.
 */
@Composable
fun YouTubeVideoCard(
  video: VideoItemEntity,
  thumbnailCache: ThumbnailCache,
  onMetaExtracted: (Long, ExtractedVideoMeta) -> Unit,
  onClick: () -> Unit,
  onPlayNext: () -> Unit,
  onToggleFavorite: () -> Unit,
  onAddToPlaylist: () -> Unit,
  onToggleWatched: () -> Unit,
  onShowInfo: () -> Unit,
  isPlayingNow: Boolean = false,
  subtitlePrefix: String? = null,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var menuExpanded by remember { mutableStateOf(false) }

  LiquidGlassCard(
    cornerRadius = 20.dp,
    elevation = 8.dp,
    borderColor = if (isPlayingNow) VidWizRed.copy(alpha = 0.55f) else Color(0x24FFFFFF),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Big 16:9 thumbnail
      VideoThumbnailBox(
        video = video,
        thumbnailCache = thumbnailCache,
        onMetaExtracted = onMetaExtracted,
        isPlayingNow = isPlayingNow,
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f),
      )

      // Title + meta row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 14.dp, end = 4.dp, top = 11.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = video.title,
            color = PureWhite,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 20.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(4.dp))
          val metaParts = buildList {
            if (!subtitlePrefix.isNullOrBlank()) add(subtitlePrefix)
            Formatters.formatResolution(video.width, video.height)?.let { add(it) }
            if (video.sizeBytes > 0L) add(Formatters.formatFileSize(video.sizeBytes))
            if (video.lastModifiedMs > 0L) add(Formatters.formatRelativeDate(video.lastModifiedMs))
            if (!video.isWatched && video.watchProgressFraction > 0.02f) {
              add("${(video.watchProgressFraction * 100).toInt()}% watched")
            }
          }
          Text(
            text = metaParts.joinToString(" • "),
            color = CoolSilver,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (video.isFavorite) {
          Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = "Favorite",
            tint = VidWizRed,
            modifier = Modifier
              .padding(top = 8.dp, end = 2.dp)
              .size(16.dp),
          )
        }

        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = "More options",
              tint = CoolSilver,
              modifier = Modifier.size(20.dp),
            )
          }

          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = GlassDialogFill,
          ) {
            DropdownMenuItem(
              text = { Text("Play Next", color = PureWhite) },
              leadingIcon = { Icon(Icons.Rounded.QueuePlayNext, null, tint = CoolSilver) },
              onClick = {
                menuExpanded = false
                onPlayNext()
              },
            )
            DropdownMenuItem(
              text = { Text(if (video.isFavorite) "Remove Favorite" else "Add to Favorites", color = PureWhite) },
              leadingIcon = {
                Icon(
                  if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                  null,
                  tint = if (video.isFavorite) VidWizRed else CoolSilver,
                )
              },
              onClick = {
                menuExpanded = false
                onToggleFavorite()
              },
            )
            DropdownMenuItem(
              text = { Text("Add to Playlist", color = PureWhite) },
              leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null, tint = CoolSilver) },
              onClick = {
                menuExpanded = false
                onAddToPlaylist()
              },
            )
            DropdownMenuItem(
              text = { Text(if (video.isWatched) "Mark Unwatched" else "Mark Watched", color = PureWhite) },
              leadingIcon = {
                Icon(
                  if (video.isWatched) Icons.Rounded.Replay else Icons.Rounded.CheckCircle,
                  null,
                  tint = CoolSilver,
                )
              },
              onClick = {
                menuExpanded = false
                onToggleWatched()
              },
            )
            DropdownMenuItem(
              text = { Text("Share Video", color = PureWhite) },
              leadingIcon = { Icon(Icons.Rounded.Share, null, tint = CoolSilver) },
              onClick = {
                menuExpanded = false
                shareVideo(context, video)
              },
            )
            DropdownMenuItem(
              text = { Text("Details", color = PureWhite) },
              leadingIcon = { Icon(Icons.Rounded.Info, null, tint = CoolSilver) },
              onClick = {
                menuExpanded = false
                onShowInfo()
              },
            )
          }
        }
      }
    }
  }
}

/**
 * Compact horizontal row used in the YouTube-style Up Next playlist beneath the player
 * and inside custom playlists/history.
 */
@Composable
fun CompactQueueVideoRow(
  video: VideoItemEntity,
  thumbnailCache: ThumbnailCache,
  onMetaExtracted: (Long, ExtractedVideoMeta) -> Unit,
  onClick: () -> Unit,
  isPlayingNow: Boolean = false,
  trailingAction: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(if (isPlayingNow) Color(0xFF211618) else Color(0x0DFFFFFF))
      .border(
        width = 1.dp,
        color = if (isPlayingNow) VidWizRed.copy(alpha = 0.5f) else Color(0x14FFFFFF),
        shape = RoundedCornerShape(14.dp),
      )
      .clickable(onClick = onClick)
      .padding(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    VideoThumbnailBox(
      video = video,
      thumbnailCache = thumbnailCache,
      onMetaExtracted = onMetaExtracted,
      isPlayingNow = isPlayingNow,
      modifier = Modifier
        .width(124.dp)
        .aspectRatio(16f / 9f)
        .clip(RoundedCornerShape(10.dp)),
    )

    Spacer(Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = video.title,
        color = if (isPlayingNow) PureWhite else SoftWhite,
        fontSize = 13.5.sp,
        fontWeight = if (isPlayingNow) FontWeight.Bold else FontWeight.Medium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = 18.sp,
      )
      Spacer(Modifier.height(3.dp))
      val meta = buildList {
        if (video.durationMs > 0L) add(Formatters.formatDuration(video.durationMs))
        if (video.sizeBytes > 0L) add(Formatters.formatFileSize(video.sizeBytes))
        if (video.isWatched) add("Watched")
      }.joinToString(" • ")
      Text(
        text = meta.ifBlank { video.fileName },
        color = if (isPlayingNow) VidWizRed else CoolSilver,
        fontSize = 11.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    trailingAction?.invoke()
  }
}

/**
 * Floating matte-glass mini player docked at the bottom when playing in the background.
 */
@Composable
fun MiniPlayerBar(
  video: VideoItemEntity,
  isPlaying: Boolean,
  positionMs: Long,
  durationMs: Long,
  thumbnailCache: ThumbnailCache,
  onMetaExtracted: (Long, ExtractedVideoMeta) -> Unit,
  onOpenPlayer: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
  LiquidGlassCard(
    cornerRadius = 18.dp,
    fillColor = Color(0xF017171B),
    borderColor = GlassBorderBright.copy(alpha = 0.25f),
    elevation = 14.dp,
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onOpenPlayer),
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 8.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        VideoThumbnailBox(
          video = video,
          thumbnailCache = thumbnailCache,
          onMetaExtracted = onMetaExtracted,
          showDurationBadge = false,
          showProgressBar = false,
          modifier = Modifier
            .width(64.dp)
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(9.dp)),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = video.title,
            color = PureWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${Formatters.formatDuration(positionMs)} / ${Formatters.formatDuration(durationMs)}",
            color = CoolSilver,
            fontSize = 11.sp,
            maxLines = 1,
          )
        }
        IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(38.dp)) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = PureWhite,
          )
        }
        IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
          Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = CoolSilver)
        }
        IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
          Icon(Icons.Rounded.Close, contentDescription = "Close player", tint = CoolSilver, modifier = Modifier.size(18.dp))
        }
      }
      // Subtle 2.5dp red progress line along bottom edge
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(2.5.dp)
          .background(VidWizRedTrack),
      ) {
        Box(
          modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(progress)
            .background(VidWizRed),
        )
      }
    }
  }
}

@Composable
fun AddToPlaylistDialog(
  video: VideoItemEntity,
  playlists: List<PlaylistEntity>,
  onDismiss: () -> Unit,
  onSelectPlaylist: (Long) -> Unit,
  onCreateAndAdd: (String) -> Unit,
) {
  var newName by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    LiquidGlassCard(
      cornerRadius = 24.dp,
      fillColor = GlassDialogFill,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text("Add to Playlist", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
          text = video.title,
          color = CoolSilver,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            placeholder = { Text("New playlist name", color = MutedGrey, fontSize = 13.sp) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = PureWhite,
              unfocusedBorderColor = GlassBorderSubtle,
              focusedTextColor = PureWhite,
              unfocusedTextColor = PureWhite,
              cursorColor = PureWhite,
            ),
            modifier = Modifier.weight(1f),
          )
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(if (newName.isNotBlank()) PureWhite else Color(0x22FFFFFF))
              .clickable(enabled = newName.isNotBlank()) {
                onCreateAndAdd(newName.trim())
                onDismiss()
              },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              Icons.Rounded.Add,
              contentDescription = "Create",
              tint = if (newName.isNotBlank()) ObsidianBlack else MutedGrey,
            )
          }
        }

        if (playlists.isNotEmpty()) {
          Spacer(Modifier.height(14.dp))
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            playlists.forEach { pl ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color(0x16FFFFFF))
                  .border(1.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                  .clickable {
                    onSelectPlaylist(pl.id)
                    onDismiss()
                  }
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.PlaylistAdd, contentDescription = null, tint = VidWizRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(pl.name, color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
              }
            }
          }
        }

        Spacer(Modifier.height(14.dp))
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF), contentColor = PureWhite),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Done", color = PureWhite)
        }
      }
    }
  }
}

@Composable
fun VideoInfoDialog(
  video: VideoItemEntity,
  folderName: String? = null,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    LiquidGlassCard(
      cornerRadius = 24.dp,
      fillColor = GlassDialogFill,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Video Details", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        InfoRow("Title", video.title)
        InfoRow("File Name", video.fileName)
        if (!folderName.isNullOrBlank()) InfoRow("Folder", folderName)
        InfoRow("Duration", Formatters.formatDuration(video.durationMs))
        InfoRow("Size", Formatters.formatFileSize(video.sizeBytes))
        if (video.width > 0 && video.height > 0) {
          InfoRow("Resolution", "${video.width} × ${video.height}")
        }
        InfoRow("Format", video.mimeType)
        InfoRow("Last Modified", Formatters.formatRelativeDate(video.lastModifiedMs))
        InfoRow("Progress", "${(video.watchProgressFraction * 100).toInt()}% • ${video.playCount} plays")
        Spacer(Modifier.height(8.dp))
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
private fun InfoRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, color = MutedGrey, fontSize = 12.5.sp, modifier = Modifier.padding(end = 12.dp))
    Text(
      text = value,
      color = SoftWhite,
      fontSize = 12.5.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

fun shareVideo(context: android.content.Context, video: VideoItemEntity) {
  runCatching {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = video.mimeType.ifBlank { "video/*" }
      putExtra(Intent.EXTRA_STREAM, Uri.parse(video.uri))
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Video"))
  }
}
