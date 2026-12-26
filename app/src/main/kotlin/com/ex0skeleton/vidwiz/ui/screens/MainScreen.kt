package com.ex0skeleton.vidwiz.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ex0skeleton.vidwiz.R
import com.ex0skeleton.vidwiz.VidWizViewModel
import com.ex0skeleton.vidwiz.data.model.FolderSortOption
import com.ex0skeleton.vidwiz.data.model.FolderWithStats
import com.ex0skeleton.vidwiz.data.model.PlaylistEntity
import com.ex0skeleton.vidwiz.data.model.VideoItemEntity
import com.ex0skeleton.vidwiz.data.model.VideoSortOption
import com.ex0skeleton.vidwiz.domain.Formatters
import com.ex0skeleton.vidwiz.domain.VideoSorter
import com.ex0skeleton.vidwiz.media.VidWizPlaybackBridge
import com.ex0skeleton.vidwiz.ui.components.AddToPlaylistDialog
import com.ex0skeleton.vidwiz.ui.components.CompactQueueVideoRow
import com.ex0skeleton.vidwiz.ui.components.LiquidGlassCard
import com.ex0skeleton.vidwiz.ui.components.MiniPlayerBar
import com.ex0skeleton.vidwiz.ui.components.MonochromeLiquidBackdrop
import com.ex0skeleton.vidwiz.ui.components.SlidingPillTabBar
import com.ex0skeleton.vidwiz.ui.components.VideoInfoDialog
import com.ex0skeleton.vidwiz.ui.components.YouTubeVideoCard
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
import kotlinx.coroutines.delay

private enum class LibrarySubSection { OVERVIEW, FAVORITES, HISTORY, PLAYLIST }

@Composable
fun VidWizRootScreen(
  viewModel: VidWizViewModel,
  isInPipMode: Boolean,
  onEnterPip: () -> Unit,
) {
  val folders by viewModel.folders.collectAsStateWithLifecycle()
  val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
  val favorites by viewModel.favorites.collectAsStateWithLifecycle()
  val history by viewModel.history.collectAsStateWithLifecycle()
  val playlists by viewModel.playlists.collectAsStateWithLifecycle()
  val playlistRefs by viewModel.playlistRefs.collectAsStateWithLifecycle()
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
  val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
  val showPlayer by viewModel.showPlayerScreen.collectAsStateWithLifecycle()
  val cacheSizeBytes by viewModel.cacheSizeBytes.collectAsStateWithLifecycle()

  val currentVideo by VidWizPlaybackBridge.currentVideo.collectAsStateWithLifecycle()
  val isPlaying by VidWizPlaybackBridge.isPlaying.collectAsStateWithLifecycle()
  val positionMs by VidWizPlaybackBridge.positionMs.collectAsStateWithLifecycle()
  val durationMs by VidWizPlaybackBridge.durationMs.collectAsStateWithLifecycle()

  var selectedTab by remember { mutableIntStateOf(0) } // 0=Folders (Front Page), 1=Videos, 2=Library
  var openedFolderId by remember { mutableStateOf<Long?>(null) }
  var showSettings by remember { mutableStateOf(false) }

  var playlistDialogVideo by remember { mutableStateOf<VideoItemEntity?>(null) }
  var infoDialogVideo by remember { mutableStateOf<VideoItemEntity?>(null) }
  var librarySection by remember { mutableStateOf(LibrarySubSection.OVERVIEW) }
  var openedPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }

  val folderPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocumentTree()
  ) { treeUri ->
    if (treeUri != null) {
      viewModel.importFolder(treeUri)
    }
  }

  // Return to front page Folders tab on Back from secondary tabs
  BackHandler(
    enabled = !showPlayer && !showSettings && openedFolderId == null &&
      librarySection == LibrarySubSection.OVERVIEW && selectedTab != 0
  ) {
    selectedTab = 0
  }

  // Auto-dismiss transient toast message
  LaunchedEffect(statusMessage) {
    if (statusMessage != null) {
      delay(2600L)
      viewModel.clearStatusMessage()
    }
  }

  val folderNameById = remember(folders) {
    folders.associate { it.folder.id to it.folder.displayName }
  }
  val hasMiniPlayer = currentVideo != null && !showPlayer
  val listBottomPad = if (hasMiniPlayer) 96 else 24

  Box(modifier = Modifier.fillMaxSize()) {
    MonochromeLiquidBackdrop()

    if (!isInPipMode) {
      AnimatedContent(
        targetState = when {
          showSettings -> "settings"
          openedFolderId != null -> "folder_$openedFolderId"
          else -> "main"
        },
        transitionSpec = {
          (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)) { it / 5 } +
            fadeIn(tween(160))) togetherWith
            (slideOutHorizontally { -it / 6 } + fadeOut(tween(130)))
        },
        label = "root_nav",
      ) { dest ->
        when {
          dest == "settings" -> {
            SettingsScreen(
              settings = settings,
              cacheSizeBytes = cacheSizeBytes,
              onBack = { showSettings = false },
              onBackgroundPlaybackChange = viewModel::setBackgroundPlayback,
              onAutoPipChange = viewModel::setAutoPip,
              onResumePlaybackChange = viewModel::setResumePlayback,
              onAutoPlayNextChange = viewModel::setAutoPlayNext,
              onKeepScreenOnChange = viewModel::setKeepScreenOn,
              onGesturesChange = viewModel::setGesturesEnabled,
              onIncludeSubfoldersChange = viewModel::setIncludeSubfolders,
              onDoubleTapSeekChange = viewModel::setDoubleTapSeekSeconds,
              onDefaultSpeedChange = viewModel::setDefaultSpeed,
              onRescanAll = viewModel::rescanAllFolders,
              onClearHistory = viewModel::clearWatchHistory,
              onClearThumbnailCache = viewModel::clearThumbnailCache,
            )
          }

          dest.startsWith("folder_") -> {
            val fId = openedFolderId
            val folderStats = folders.firstOrNull { it.folder.id == fId }
            if (folderStats != null) {
              val folderVideos by viewModel.observeVideosInFolder(folderStats.folder.id)
                .collectAsStateWithLifecycle(initialValue = emptyList())
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .statusBarsPadding()
                  .navigationBarsPadding(),
              ) {
                FolderFeedScreen(
                  folderStats = folderStats,
                  videos = folderVideos,
                  defaultSort = settings.defaultVideoSort,
                  currentlyPlayingUri = currentVideo?.uri,
                  thumbnailCache = viewModel.thumbnailCache,
                  bottomPaddingDp = listBottomPad,
                  onBack = { openedFolderId = null },
                  onRescan = { viewModel.rescanFolder(folderStats.folder.id) },
                  onPlayQueue = { list, idx, shuffle ->
                    viewModel.playVideos(list, idx, folderStats.folder.displayName, shuffle)
                  },
                  onPlayNext = viewModel::playNextInQueue,
                  onToggleFavorite = viewModel::toggleFavorite,
                  onAddToPlaylist = { playlistDialogVideo = it },
                  onToggleWatched = { v -> viewModel.setWatched(v, !v.isWatched) },
                  onShowInfo = { infoDialogVideo = it },
                  onMetaExtracted = viewModel::saveThumbnailAndMeta,
                )
              }
            } else {
              LaunchedEffect(Unit) { openedFolderId = null }
            }
          }

          else -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            ) {
              // Top Header matching RemWiz style with VidWiz cartoon logo
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Image(
                    painter = painterResource(id = R.drawable.vidwiz_logo),
                    contentDescription = "VidWiz Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .size(40.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .border(1.dp, GlassBorderBright, RoundedCornerShape(12.dp)),
                  )
                  Spacer(Modifier.width(12.dp))
                  Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = "VidWiz",
                        color = PureWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                      )
                      Spacer(Modifier.width(6.dp))
                      // Signature tiny red dot (5% accent)
                      Box(
                        modifier = Modifier
                          .size(6.dp)
                          .clip(CircleShape)
                          .background(VidWizRed),
                      )
                    }
                    Text(
                      text = "${folders.size} ${if (folders.size == 1) "folder" else "folders"} imported",
                      color = CoolSilver,
                      fontSize = 12.sp,
                    )
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                  if (isScanning) {
                    CircularProgressIndicator(
                      color = VidWizRed,
                      strokeWidth = 2.dp,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  LiquidGlassCard(cornerRadius = 16.dp, elevation = 6.dp) {
                    IconButton(onClick = { showSettings = true }) {
                      Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = PureWhite)
                    }
                  }
                }
              }

              // Separate Gliding Pill Tabs: Folders (Front Page - NO videos) | Videos | Library
              SlidingPillTabBar(
                tabs = listOf("Folders", "Videos", "Library"),
                selectedIndex = selectedTab,
                onSelect = { idx ->
                  selectedTab = idx
                  if (idx != 2) {
                    librarySection = LibrarySubSection.OVERVIEW
                    openedPlaylist = null
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp),
              )

              Spacer(Modifier.height(10.dp))

              AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                  val forward = targetState > initialState
                  (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)) {
                    if (forward) it / 3 else -it / 3
                  } + fadeIn(tween(160))) togetherWith
                    (slideOutHorizontally(tween(140)) {
                      if (forward) -it / 3 else it / 3
                    } + fadeOut(tween(120)))
                },
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
                label = "tab_content",
              ) { tab ->
                when (tab) {
                  0 -> FoldersFrontPageTab(
                    folders = folders,
                    defaultFolderSort = settings.defaultFolderSort,
                    bottomPaddingDp = listBottomPad,
                    onImportFolder = { folderPicker.launch(null) },
                    onOpenFolder = { fId ->
                      viewModel.touchFolderOpened(fId)
                      openedFolderId = fId
                    },
                    onRescanFolder = viewModel::rescanFolder,
                    onRemoveFolder = viewModel::removeFolder,
                  )

                  1 -> AllVideosTab(
                    videos = allVideos,
                    folderNameById = folderNameById,
                    defaultSort = settings.defaultVideoSort,
                    currentlyPlayingUri = currentVideo?.uri,
                    thumbnailCache = viewModel.thumbnailCache,
                    bottomPaddingDp = listBottomPad,
                    onPlayQueue = { list, idx ->
                      viewModel.playVideos(list, idx, "All Videos")
                    },
                    onPlayNext = viewModel::playNextInQueue,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAddToPlaylist = { playlistDialogVideo = it },
                    onToggleWatched = { v -> viewModel.setWatched(v, !v.isWatched) },
                    onShowInfo = { infoDialogVideo = it },
                    onMetaExtracted = viewModel::saveThumbnailAndMeta,
                  )

                  else -> LibraryTab(
                    section = librarySection,
                    openedPlaylist = openedPlaylist,
                    favorites = favorites,
                    history = history,
                    playlists = playlists,
                    playlistCounts = playlistRefs.groupingBy { it.playlistId }.eachCount(),
                    viewModel = viewModel,
                    currentlyPlayingUri = currentVideo?.uri,
                    bottomPaddingDp = listBottomPad,
                    onSelectSection = { librarySection = it },
                    onOpenPlaylist = { pl ->
                      openedPlaylist = pl
                      librarySection = LibrarySubSection.PLAYLIST
                    },
                    onBackToOverview = {
                      librarySection = LibrarySubSection.OVERVIEW
                      openedPlaylist = null
                    },
                    onAddToPlaylist = { playlistDialogVideo = it },
                    onShowInfo = { infoDialogVideo = it },
                  )
                }
              }
            }
          }
        }
      }

      // Docked Mini-Player bar when video is playing in background
      AnimatedVisibility(
        visible = hasMiniPlayer,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .navigationBarsPadding()
          .padding(horizontal = 14.dp, vertical = 10.dp),
      ) {
        currentVideo?.let { v ->
          MiniPlayerBar(
            video = v,
            isPlaying = isPlaying,
            positionMs = positionMs,
            durationMs = durationMs.coerceAtLeast(v.durationMs),
            thumbnailCache = viewModel.thumbnailCache,
            onMetaExtracted = viewModel::saveThumbnailAndMeta,
            onOpenPlayer = viewModel::openPlayerScreen,
            onTogglePlayPause = viewModel::togglePlayPause,
            onNext = viewModel::playNext,
            onDismiss = viewModel::dismissMiniPlayer,
          )
        }
      }

      // Transient glass status toast
      AnimatedVisibility(
        visible = statusMessage != null && !showPlayer,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = Modifier
          .align(Alignment.TopCenter)
          .statusBarsPadding()
          .padding(top = 68.dp, start = 20.dp, end = 20.dp),
      ) {
        LiquidGlassCard(
          cornerRadius = 50.dp,
          fillColor = Color(0xEC1B1B21),
          borderColor = VidWizRed.copy(alpha = 0.55f),
          elevation = 10.dp,
        ) {
          Text(
            text = statusMessage.orEmpty(),
            color = PureWhite,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
          )
        }
      }
    }

    // Full YouTube-style Player overlay
    AnimatedVisibility(
      visible = showPlayer && currentVideo != null,
      enter = slideInVertically(spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMedium)) { it / 2 } +
        fadeIn(tween(150)),
      exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(140)),
    ) {
      PlayerScreen(
        settings = settings,
        playlists = playlists,
        thumbnailCache = viewModel.thumbnailCache,
        isInPipMode = isInPipMode,
        onEnterPip = onEnterPip,
        onCollapse = viewModel::closePlayerScreen,
        onJumpToIndex = viewModel::jumpToQueueIndex,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToPlaylist = viewModel::addVideoToPlaylist,
        onCreatePlaylistAndAdd = viewModel::createPlaylist,
        onLoadExternalSubtitle = viewModel::loadExternalSubtitle,
        onMetaExtracted = viewModel::saveThumbnailAndMeta,
      )
    }

    // Global Dialogs
    playlistDialogVideo?.let { v ->
      AddToPlaylistDialog(
        video = v,
        playlists = playlists,
        onDismiss = { playlistDialogVideo = null },
        onSelectPlaylist = { plId -> viewModel.addVideoToPlaylist(plId, v.id) },
        onCreateAndAdd = { name -> viewModel.createPlaylist(name, v.id) },
      )
    }

    infoDialogVideo?.let { v ->
      VideoInfoDialog(
        video = v,
        folderName = folderNameById[v.folderId],
        onDismiss = { infoDialogVideo = null },
      )
    }
  }
}

/**
 * FRONT PAGE ("Folders"): Shows NO videos. One objective: Import Folder button + imported folders only!
 */
@Composable
private fun FoldersFrontPageTab(
  folders: List<FolderWithStats>,
  defaultFolderSort: FolderSortOption,
  bottomPaddingDp: Int,
  onImportFolder: () -> Unit,
  onOpenFolder: (Long) -> Unit,
  onRescanFolder: (Long) -> Unit,
  onRemoveFolder: (Long) -> Unit,
) {
  var sortOption by remember(defaultFolderSort) { mutableStateOf(defaultFolderSort) }
  var showSortMenu by remember { mutableStateOf(false) }

  val sortedFolders = remember(folders, sortOption) {
    VideoSorter.sortFolders(folders, sortOption)
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Primary objective bar: Import Folder button + Folder Sort chip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(PureWhite)
          .clickable(onClick = onImportFolder)
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = VidWizRed, modifier = Modifier.size(19.dp))
        Text("Import Folder", color = ObsidianBlack, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
      }

      if (folders.isNotEmpty()) {
        Box {
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(Color(0x18FFFFFF))
              .border(1.dp, GlassBorderSubtle, RoundedCornerShape(50))
              .clickable { showSortMenu = true }
              .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, tint = CoolSilver, modifier = Modifier.size(16.dp))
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
            FolderSortOption.entries.forEach { opt ->
              DropdownMenuItem(
                text = {
                  Text(
                    opt.label,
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
    }

    if (sortedFolders.isEmpty()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
      ) {
        LiquidGlassCard(cornerRadius = 26.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0x22E53935))
                .border(1.dp, VidWizRed.copy(alpha = 0.5f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = VidWizRed, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text("No Folders Imported", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
              text = "Import any folder containing videos to browse and play them like a channel playlist.",
              color = CoolSilver,
              fontSize = 13.sp,
              lineHeight = 19.sp,
            )
            Spacer(Modifier.height(18.dp))
            Button(
              onClick = onImportFolder,
              shape = RoundedCornerShape(50),
              colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = ObsidianBlack),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            ) {
              Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = VidWizRed, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Import Video Folder", color = ObsidianBlack, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(sortedFolders, key = { it.folder.id }) { stats ->
          ImportedFolderCard(
            stats = stats,
            onOpen = { onOpenFolder(stats.folder.id) },
            onRescan = { onRescanFolder(stats.folder.id) },
            onRemove = { onRemoveFolder(stats.folder.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun ImportedFolderCard(
  stats: FolderWithStats,
  onOpen: () -> Unit,
  onRescan: () -> Unit,
  onRemove: () -> Unit,
) {
  var menuExpanded by remember { mutableStateOf(false) }

  LiquidGlassCard(
    cornerRadius = 22.dp,
    elevation = 10.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onOpen),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 6.dp, top = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x1EE53935))
            .border(1.dp, VidWizRed.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.Folder, contentDescription = null, tint = PureWhite, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stats.folder.displayName,
            color = PureWhite,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(3.dp))
          val meta = buildList {
            add("${stats.videoCount} ${if (stats.videoCount == 1) "video" else "videos"}")
            if (stats.watchedCount > 0) add("${stats.watchedCount} watched")
            if (stats.totalDurationMs > 0L) add(Formatters.formatDuration(stats.totalDurationMs))
          }.joinToString(" • ")
          Text(meta, color = CoolSilver, fontSize = 12.sp, maxLines = 1)
        }
        Box {
          IconButton(onClick = { menuExpanded = true }) {
            Icon(Icons.Rounded.MoreVert, contentDescription = "Folder Options", tint = CoolSilver)
          }
          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = GlassDialogFill,
          ) {
            DropdownMenuItem(
              text = { Text("Open Folder", color = PureWhite) },
              leadingIcon = { Icon(Icons.Rounded.FolderOpen, null, tint = CoolSilver) },
              onClick = {
                menuExpanded = false
                onOpen()
              },
            )
            DropdownMenuItem(
              text = { Text("Sync / Rescan", color = PureWhite) },
              leadingIcon = { Icon(Icons.Rounded.Refresh, null, tint = CoolSilver) },
              onClick = {
                menuExpanded = false
                onRescan()
              },
            )
            DropdownMenuItem(
              text = { Text("Remove Folder", color = VidWizRed) },
              leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = VidWizRed) },
              onClick = {
                menuExpanded = false
                onRemove()
              },
            )
          }
        }
      }

      if (stats.overallProgress > 0f) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(VidWizRedTrack),
        ) {
          Box(
            modifier = Modifier
              .fillMaxHeight()
              .fillMaxWidth(stats.overallProgress)
              .background(VidWizRed),
          )
        }
      }
    }
  }
}

/**
 * Separate "Videos" Tab: browse/search/sort all imported videos across all folders.
 */
@Composable
private fun AllVideosTab(
  videos: List<VideoItemEntity>,
  folderNameById: Map<Long, String>,
  defaultSort: VideoSortOption,
  currentlyPlayingUri: String?,
  thumbnailCache: com.ex0skeleton.vidwiz.media.ThumbnailCache,
  bottomPaddingDp: Int,
  onPlayQueue: (List<VideoItemEntity>, Int) -> Unit,
  onPlayNext: (VideoItemEntity) -> Unit,
  onToggleFavorite: (VideoItemEntity) -> Unit,
  onAddToPlaylist: (VideoItemEntity) -> Unit,
  onToggleWatched: (VideoItemEntity) -> Unit,
  onShowInfo: (VideoItemEntity) -> Unit,
  onMetaExtracted: (Long, com.ex0skeleton.vidwiz.media.ExtractedVideoMeta) -> Unit,
) {
  var sortOption by remember(defaultSort) { mutableStateOf(defaultSort) }
  var showSortMenu by remember { mutableStateOf(false) }
  var inProgressOnly by remember { mutableStateOf(false) }
  var showSearch by remember { mutableStateOf(false) }
  var query by remember { mutableStateOf("") }

  val filtered = remember(videos, sortOption, inProgressOnly, query) {
    val base = videos.filter { v ->
      val matchesProgress = !inProgressOnly || (!v.isWatched && v.lastPositionMs > 1_000L)
      val matchesQuery = query.isBlank() ||
        v.title.lowercase().contains(query.trim().lowercase()) ||
        v.fileName.lowercase().contains(query.trim().lowercase())
      matchesProgress && matchesQuery
    }
    VideoSorter.sortVideos(base, sortOption)
  }

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterPillChip(label = "All", selected = !inProgressOnly) { inProgressOnly = false }
      FilterPillChip(label = "Continue", selected = inProgressOnly) { inProgressOnly = true }
      Spacer(Modifier.weight(1f))
      IconButton(onClick = { showSearch = !showSearch; if (!showSearch) query = "" }, modifier = Modifier.size(34.dp)) {
        Icon(if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search, null, tint = PureWhite, modifier = Modifier.size(20.dp))
      }
      Box {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x18FFFFFF))
            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(50))
            .clickable { showSortMenu = true }
            .padding(horizontal = 11.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.AutoMirrored.Rounded.Sort, null, tint = VidWizRed, modifier = Modifier.size(15.dp))
          Text(sortOption.label.substringBefore(" ("), color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                  opt.label,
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

    AnimatedVisibility(visible = showSearch) {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Search all videos...", color = MutedGrey, fontSize = 13.sp) },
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
          .padding(horizontal = 16.dp, vertical = 6.dp),
      )
    }

    if (filtered.isEmpty()) {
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
            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = CoolSilver, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(10.dp))
            Text(
              text = if (videos.isEmpty()) "No Videos Imported Yet" else "No Matching Videos",
              color = PureWhite,
              fontSize = 16.sp,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = if (videos.isEmpty()) "Import a folder on the Folders tab to get started." else "Try changing your filter or search.",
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
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = bottomPaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        itemsIndexed(filtered, key = { _, v -> v.id }) { idx, video ->
          YouTubeVideoCard(
            video = video,
            thumbnailCache = thumbnailCache,
            onMetaExtracted = onMetaExtracted,
            isPlayingNow = video.uri == currentlyPlayingUri,
            subtitlePrefix = folderNameById[video.folderId],
            onClick = { onPlayQueue(filtered, idx) },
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

/**
 * Separate "Library" Tab: Favorites, Watch History, and Custom Playlists.
 */
@Composable
private fun LibraryTab(
  section: LibrarySubSection,
  openedPlaylist: PlaylistEntity?,
  favorites: List<VideoItemEntity>,
  history: List<VideoItemEntity>,
  playlists: List<PlaylistEntity>,
  playlistCounts: Map<Long, Int>,
  viewModel: VidWizViewModel,
  currentlyPlayingUri: String?,
  bottomPaddingDp: Int,
  onSelectSection: (LibrarySubSection) -> Unit,
  onOpenPlaylist: (PlaylistEntity) -> Unit,
  onBackToOverview: () -> Unit,
  onAddToPlaylist: (VideoItemEntity) -> Unit,
  onShowInfo: (VideoItemEntity) -> Unit,
) {
  var showCreatePlaylistDialog by remember { mutableStateOf(false) }

  BackHandler(enabled = section != LibrarySubSection.OVERVIEW) {
    onBackToOverview()
  }

  when (section) {
    LibrarySubSection.OVERVIEW -> {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomPaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          LibraryQuickCard(
            icon = Icons.Rounded.Favorite,
            iconTint = VidWizRed,
            title = "Favorites",
            subtitle = "${favorites.size} saved ${if (favorites.size == 1) "video" else "videos"}",
            onClick = { onSelectSection(LibrarySubSection.FAVORITES) },
          )
        }
        item {
          LibraryQuickCard(
            icon = Icons.Rounded.History,
            iconTint = PureWhite,
            title = "Watch History",
            subtitle = "${history.size} recently played",
            onClick = { onSelectSection(LibrarySubSection.HISTORY) },
          )
        }
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp, start = 4.dp, end = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Playlists", color = SoftWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(PureWhite)
                .clickable { showCreatePlaylistDialog = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.Add, null, tint = ObsidianBlack, modifier = Modifier.size(16.dp))
              Text("New Playlist", color = ObsidianBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
        if (playlists.isEmpty()) {
          item {
            LiquidGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
              Text(
                text = "Create custom playlists to group videos from any imported folder.",
                color = CoolSilver,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(18.dp),
              )
            }
          }
        } else {
          items(playlists, key = { it.id }) { pl ->
            LibraryQuickCard(
              icon = Icons.Rounded.PlaylistPlay,
              iconTint = PureWhite,
              title = pl.name,
              subtitle = "${playlistCounts[pl.id] ?: 0} videos",
              onClick = { onOpenPlaylist(pl) },
              trailing = {
                IconButton(onClick = { viewModel.deletePlaylist(pl.id) }) {
                  Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete playlist", tint = CoolSilver, modifier = Modifier.size(20.dp))
                }
              },
            )
          }
        }
      }
    }

    LibrarySubSection.FAVORITES -> {
      SubCollectionList(
        title = "Favorites",
        videos = favorites,
        currentlyPlayingUri = currentlyPlayingUri,
        thumbnailCache = viewModel.thumbnailCache,
        bottomPaddingDp = bottomPaddingDp,
        onBack = onBackToOverview,
        onPlayQueue = { list, idx -> viewModel.playVideos(list, idx, "Favorites") },
        onMetaExtracted = viewModel::saveThumbnailAndMeta,
        trailingAction = { v ->
          IconButton(onClick = { viewModel.toggleFavorite(v) }) {
            Icon(Icons.Rounded.Favorite, contentDescription = "Unfavorite", tint = VidWizRed, modifier = Modifier.size(19.dp))
          }
        },
      )
    }

    LibrarySubSection.HISTORY -> {
      SubCollectionList(
        title = "Watch History",
        videos = history,
        currentlyPlayingUri = currentlyPlayingUri,
        thumbnailCache = viewModel.thumbnailCache,
        bottomPaddingDp = bottomPaddingDp,
        onBack = onBackToOverview,
        onPlayQueue = { list, idx -> viewModel.playVideos(list, idx, "Watch History") },
        onMetaExtracted = viewModel::saveThumbnailAndMeta,
        trailingAction = { v ->
          IconButton(onClick = { onShowInfo(v) }) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Info", tint = CoolSilver, modifier = Modifier.size(19.dp))
          }
        },
      )
    }

    LibrarySubSection.PLAYLIST -> {
      val pl = openedPlaylist
      if (pl != null) {
        val plVideos by viewModel.observeVideosInPlaylist(pl.id)
          .collectAsStateWithLifecycle(initialValue = emptyList())
        SubCollectionList(
          title = pl.name,
          videos = plVideos,
          currentlyPlayingUri = currentlyPlayingUri,
          thumbnailCache = viewModel.thumbnailCache,
          bottomPaddingDp = bottomPaddingDp,
          onBack = onBackToOverview,
          onPlayQueue = { list, idx -> viewModel.playVideos(list, idx, pl.name) },
          onMetaExtracted = viewModel::saveThumbnailAndMeta,
          trailingAction = { v ->
            IconButton(onClick = { viewModel.removeVideoFromPlaylist(pl.id, v.id) }) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = CoolSilver, modifier = Modifier.size(19.dp))
            }
          },
        )
      }
    }
  }

  if (showCreatePlaylistDialog) {
    var name by remember { mutableStateOf("") }
    Dialog(onDismissRequest = { showCreatePlaylistDialog = false }) {
      LiquidGlassCard(cornerRadius = 24.dp, fillColor = GlassDialogFill, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text("New Playlist", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
          Spacer(Modifier.height(12.dp))
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("Playlist name", color = MutedGrey) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = PureWhite,
              unfocusedBorderColor = GlassBorderSubtle,
              focusedTextColor = PureWhite,
              unfocusedTextColor = PureWhite,
              cursorColor = PureWhite,
            ),
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(14.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = { showCreatePlaylistDialog = false },
              shape = RoundedCornerShape(50),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF), contentColor = PureWhite),
              modifier = Modifier.weight(1f),
            ) { Text("Cancel", color = PureWhite) }
            Button(
              onClick = {
                if (name.isNotBlank()) viewModel.createPlaylist(name.trim())
                showCreatePlaylistDialog = false
              },
              shape = RoundedCornerShape(50),
              colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = ObsidianBlack),
              modifier = Modifier.weight(1f),
            ) { Text("Create", color = ObsidianBlack, fontWeight = FontWeight.Bold) }
          }
        }
      }
    }
  }
}

@Composable
private fun LibraryQuickCard(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  trailing: (@Composable () -> Unit)? = null,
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
        .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0x18FFFFFF)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
      }
      Spacer(Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, color = CoolSilver, fontSize = 12.sp)
      }
      trailing?.invoke()
    }
  }
}

@Composable
private fun SubCollectionList(
  title: String,
  videos: List<VideoItemEntity>,
  currentlyPlayingUri: String?,
  thumbnailCache: com.ex0skeleton.vidwiz.media.ThumbnailCache,
  bottomPaddingDp: Int,
  onBack: () -> Unit,
  onPlayQueue: (List<VideoItemEntity>, Int) -> Unit,
  onMetaExtracted: (Long, com.ex0skeleton.vidwiz.media.ExtractedVideoMeta) -> Unit,
  trailingAction: @Composable (VideoItemEntity) -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
      }
      Text(title, color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
      if (videos.isNotEmpty()) {
        Row(
          modifier = Modifier
            .padding(end = 8.dp)
            .clip(RoundedCornerShape(50))
            .background(PureWhite)
            .clickable { onPlayQueue(videos, 0) }
            .padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Rounded.PlayArrow, null, tint = ObsidianBlack, modifier = Modifier.size(16.dp))
          Text("Play All", color = ObsidianBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    if (videos.isEmpty()) {
      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text("No videos here yet.", color = CoolSilver, fontSize = 13.5.sp)
      }
    } else {
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = bottomPaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        itemsIndexed(videos, key = { _, v -> v.id }) { idx, v ->
          CompactQueueVideoRow(
            video = v,
            thumbnailCache = thumbnailCache,
            onMetaExtracted = onMetaExtracted,
            isPlayingNow = v.uri == currentlyPlayingUri,
            onClick = { onPlayQueue(videos, idx) },
            trailingAction = { trailingAction(v) },
          )
        }
      }
    }
  }
}

@Composable
private fun FilterPillChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(if (selected) PureWhite else Color(0x18FFFFFF))
      .border(1.dp, if (selected) PureWhite else GlassBorderSubtle, RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 7.dp),
  ) {
    Text(
      text = label,
      color = if (selected) ObsidianBlack else SoftWhite,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
    )
  }
}
