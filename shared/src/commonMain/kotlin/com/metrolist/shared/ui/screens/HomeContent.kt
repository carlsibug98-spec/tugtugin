@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.CarouselItemDrawInfo
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.metrolist.shared.constants.CarouselItemCornerRadius
import com.metrolist.shared.constants.CarouselItemSize
import com.metrolist.shared.constants.CarouselItemSpacing
import com.metrolist.shared.constants.GridScreenPadding
import com.metrolist.shared.constants.GridTileSpacing
import com.metrolist.shared.constants.currentGridThumbnailHeight
import com.metrolist.shared.constants.gridCaptionHeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album
import com.metrolist.shared.generated.resources.artist
import com.metrolist.shared.generated.resources.artist_play_all
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.playlist
import com.metrolist.shared.generated.resources.refreshing
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.generated.resources.song
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.Chip
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.canonicalHomeItemId
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.CollectionPreviews
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.DesktopHorizontalScrollControls
import com.metrolist.shared.ui.components.ExplicitBadge
import com.metrolist.shared.ui.components.GenreCard
import com.metrolist.shared.ui.components.PlaylistCoverImage
import com.metrolist.shared.ui.components.SectionTitle
import com.metrolist.shared.ui.components.SpeedDialGrid
import com.metrolist.shared.ui.components.VideoShelf
import com.metrolist.shared.ui.components.YTGridItem
import com.metrolist.shared.ui.components.YTListItem
import com.metrolist.shared.ui.components.carouselArtworkShape
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.rememberItemPlayback
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.TugtuginColors
import com.metrolist.shared.ui.utils.DragScrollableColumn
import com.metrolist.shared.ui.utils.carouselScroll
import com.metrolist.shared.ui.utils.desktopArrowScroll
import com.metrolist.shared.utils.formatDuration
import com.metrolist.shared.utils.isDesktop
import com.metrolist.shared.viewmodels.HomePaginationTrigger
import com.metrolist.shared.viewmodels.HomeViewModel.HomeUiState
import org.jetbrains.compose.resources.stringResource

enum class HomeShelfStyle {
    QUICK_GRID,
    CAROUSEL,
    SONG_GRID,
    SPEED_DIAL,
    MOOD_AND_GENRES,
    SONG_LIST,
    ALBUM_CAROUSEL,
    SIMILAR_TO,
}

enum class HomeShelfHeaderAction {
    NONE,
    BROWSE,
    LOCAL,
    LIBRARY,
    SHUFFLE,
    PLAY_ALL,
}

data class HomeShelf(
    val key: String,
    val title: String,
    val items: List<YTItem>,
    val style: HomeShelfStyle,
    val headerAction: HomeShelfHeaderAction = HomeShelfHeaderAction.NONE,
    val rows: Int? = null,
    val browseId: String? = null,
    val params: String? = null,
    val speedDialPinnedIds: List<String>? = null,
    val speedDialSurprisePinned: Boolean? = null,
    val label: String? = null,
    val headerTitle: String? = null,
    val thumbnail: String? = null,
    val headerArtistId: String? = null,
    val visibilityKey: String = key,
    val legacyVisibilityKey: String? = null,
    val compactRows: Boolean = false,
    val continuation: String? = null,
    val isPersonal: Boolean = false,
    val feedChip: Chip? = null,
    val chipTitle: String? = null,
    val excludedItemIds: Set<String> = emptySet(),
)

data class HomeContentText(
    val moodsAndGenres: String,
    val speedDial: String,
    val newReleases: String,
    val similarTo: String,
    val podcastsForYou: String,
    val charts: String,
    val albumCharts: String,
    val editorialPlaylists: String,
    val recapPlaylists: String,
    val shuffle: String,
    val playAll: String,
    val keepListening: String,
    val quickPicks: String,
    val forgottenFavorites: String,
    val startListening: String = quickPicks,
    val startListeningHint: String = "",
    val trendingSongs: String = charts,
    val trendingSongsHint: String = "",
    val toGetYouStarted: String = editorialPlaylists,
    val recommendedForToday: String = newReleases,
    val recommendedStations: String = editorialPlaylists,
    val moreLike: String = similarTo,
    val loading: String,
    val tryAgain: String,
    val homeUnavailable: String,
)

@Composable
fun HomeContent(
    uiState: HomeUiState,
    text: HomeContentText,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemClick: ((YTItem) -> Unit)? = null,
    onShuffleSongs: ((List<SongItem>) -> Unit)? = null,
    onLibraryClick: ((LibraryFilterType?) -> Unit)? = null,
    onLocalShelfClick: ((HomeShelf) -> Unit)? = null,
    onSpeedDialItemLongClick: ((YTItem) -> Unit)? = onItemLongClick,
    onSpeedDialItemSecondaryClick: ((YTItem) -> Unit)? = null,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean = { true },
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    shelves: List<HomeShelf>? = null,
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    onLoadMore: (() -> Unit)? = null,
    isLandscape: Boolean = false,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    header: (LazyListScope.() -> Unit)? = null,
    shelfCache: HomeShelfCache? = null,
    onPlaySongs: ((List<SongItem>) -> Unit)? = null,
) {
    val activeSongId =
        remember(currentSongId) {
            derivedStateOf { currentSongId.value.takeUnless { Settings.shared.uiEnhancements } }
        }
    val localShelfCache = remember { HomeShelfCache() }
    val paginationScrollConnection = rememberHomePagination(uiState, listState, onLoadMore)
    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isWide = maxWidth > 840.dp
        val effectiveShelves =
            shelves ?: (shelfCache ?: localShelfCache).build(uiState, text, maxWidth)

        DragScrollableColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().nestedScroll(paginationScrollConnection).desktopArrowScroll(listState),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 0.dp),
        ) {
            header?.invoke(this)

            renderHomeShelves(
                shelves = effectiveShelves,
                shuffleLabel = text.shuffle,
                onItemClick = onItemClick,
                onVideoItemClick = onVideoItemClick,
                onSpeedDialItemClick = onSpeedDialItemClick,
                onItemLongClick = onItemLongClick,
                onShuffleSongs = onShuffleSongs,
                onPlaySongs = onPlaySongs,
                onLibraryClick = onLibraryClick,
                onLocalShelfClick = onLocalShelfClick,
                onSpeedDialItemLongClick = onSpeedDialItemLongClick,
                onSpeedDialItemSecondaryClick = onSpeedDialItemSecondaryClick,
                onArtistClick = onArtistClick,
                onAlbumClick = onAlbumClick,
                onPlayAlbum = onPlayAlbum,
                currentSongId = activeSongId,
                isPlaying = isPlaying,
                isItemEnabled = isItemEnabled,
                onShowSurpriseMenu = onShowSurpriseMenu,
                onShowSurpriseSecondaryMenu = onShowSurpriseSecondaryMenu,
                isLandscape = isLandscape,
                speedDialSurpriseAtEndOfFirstPage = speedDialSurpriseAtEndOfFirstPage,
                isWide = isWide,
            )

            if (uiState.isContentLoading || uiState.isLoadingMore) {
                item(key = "home_content_loading") {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        ContainedLoadingIndicator(Modifier.semantics { contentDescription = text.loading })
                    }
                }
            }

            if (!uiState.isLoading && uiState.error.isNullOrBlank() && uiState.loadMoreError && onLoadMore != null) {
                item(key = "home_load_more_retry") {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        TextButton(onClick = onLoadMore, shapes = ButtonDefaults.shapes()) { Text(text.tryAgain) }
                    }
                }
            }
        }

        HomeRevalidationIndicator(
            visible = uiState.isRevalidating,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = contentPadding.calculateTopPadding()),
        )
    }
}

@Composable
private fun rememberHomePagination(
    uiState: HomeUiState,
    listState: LazyListState,
    onLoadMore: (() -> Unit)?,
): NestedScrollConnection {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentState by rememberUpdatedState(uiState)
    val loadMore by rememberUpdatedState(onLoadMore)
    var scrollRevision by remember(listState) { mutableLongStateOf(0L) }
    val connection =
        remember(listState) {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (available.y < 0f) scrollRevision++
                    return Offset.Zero
                }
            }
        }

    // Desktop mouse dragging and arrow keys scroll the list directly, without nested scroll events.
    LaunchedEffect(listState) {
        if (!isDesktop) return@LaunchedEffect
        var previous = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }.collect { position ->
            if (position.first > previous.first || (position.first == previous.first && position.second > previous.second)) {
                scrollRevision++
            }
            previous = position
        }
    }

    LaunchedEffect(lifecycle, listState, uiState.selectedChip, uiState.isRefreshing) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val trigger = HomePaginationTrigger()
            snapshotFlow {
                val layout = listState.layoutInfo
                val nearEnd =
                    layout.visibleItemsInfo
                        .lastOrNull()
                        ?.index
                        ?.let { it >= layout.totalItemsCount - 3 } == true
                Triple(currentState, nearEnd, scrollRevision)
            }.collect { (state, nearEnd, revision) ->
                if (trigger.shouldLoad(state, nearEnd, revision)) loadMore?.invoke()
            }
        }
    }
    return connection
}

@Composable
private fun HomeRevalidationIndicator(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val refreshing = stringResource(Res.string.refreshing)
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(effects) + expandVertically(spatial, expandFrom = Alignment.Top),
        exit = fadeOut(effects) + shrinkVertically(spatial, shrinkTowards = Alignment.Top),
    ) {
        ContainedLoadingIndicator(
            modifier =
                Modifier
                    .padding(8.dp)
                    .semantics {
                        contentDescription = refreshing
                        liveRegion = LiveRegionMode.Polite
                    },
        )
    }
}

@Composable
private fun HomeShelfTransition(
    shelf: HomeShelf,
    content: @Composable (HomeShelf) -> Unit,
) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val sizeSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedContent(
        targetState = shelf,
        contentKey = { current -> current.items.map(YTItem::id) },
        transitionSpec = {
            (fadeIn(effects) + scaleIn(spatial, initialScale = 0.96f))
                .togetherWith(fadeOut(fastEffects))
                .using(SizeTransform(clip = false) { _, _ -> sizeSpec })
        },
        label = "homeShelf",
    ) { current ->
        content(current)
    }
}

fun LazyListScope.renderHomeShelves(
    shelves: List<HomeShelf>,
    shuffleLabel: String,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemClick: ((YTItem) -> Unit)? = null,
    onShuffleSongs: ((List<SongItem>) -> Unit)?,
    onLibraryClick: ((LibraryFilterType?) -> Unit)?,
    onLocalShelfClick: ((HomeShelf) -> Unit)? = null,
    onSpeedDialItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemSecondaryClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean = { true },
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    isLandscape: Boolean = false,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    isWide: Boolean = false,
    onPlaySongs: ((List<SongItem>) -> Unit)? = null,
) {
    shelves.forEach { shelf ->
        shelf.chipTitle?.let { title ->
            item(key = "${shelf.key}_chip_header", contentType = "home_chip_header") {
                Box(
                    Modifier.fillMaxWidth().animateItem(
                        fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                        fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        Modifier
                            .widthIn(max = 1400.dp)
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 24.dp else 14.dp)
                            .padding(top = 16.dp, bottom = 8.dp),
                    ) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        if (shelf.style == HomeShelfStyle.QUICK_GRID) {
            item(key = shelf.key, contentType = "home_quick_grid") {
                Box(
                    Modifier.fillMaxWidth().animateItem(
                        fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                        fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(Modifier.widthIn(max = 1400.dp).fillMaxWidth()) {
                        HomeQuickGrid(
                            shelf = shelf,
                            onItemClick = onItemClick,
                            onItemLongClick = onItemLongClick,
                            isItemEnabled = isItemEnabled,
                            isWide = isWide,
                        )
                    }
                }
            }
            return@forEach
        }
        if (shelf.style == HomeShelfStyle.SONG_LIST && !shelf.items.isVideoShelf()) {
            item(key = shelf.key, contentType = "home_list_header") {
                Box(
                    Modifier.fillMaxWidth().animateItem(
                        fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                        fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(Modifier.widthIn(max = 1400.dp).fillMaxWidth()) {
                        HomeShelfHeader(
                            shelf,
                            shuffleLabel,
                            onItemClick,
                            onShuffleSongs,
                            onLibraryClick,
                            onLocalShelfClick,
                            isItemEnabled,
                            isWide,
                            onPlaySongs,
                        )
                    }
                }
            }
            if (!isWide && !isLandscape) {
                item(key = "${shelf.key}_shelf", contentType = "home_song_shelf") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    ) {
                        shelf.items.take(3).forEach { item ->
                            TugtuginHomeRow(
                                item = item,
                                onClick = { onItemClick(item) },
                                onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
                                enabled = !item.isUnavailable && isItemEnabled(item),
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = shelf.items,
                    key = { _, item -> "${shelf.key}_${canonicalHomeItemId(item)}" },
                    contentType = { _, _ -> HomeShelfStyle.SONG_LIST },
                ) { index, item ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            ).padding(bottom = if (index == shelf.items.lastIndex) 16.dp else 0.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(Modifier.widthIn(max = 1400.dp).fillMaxWidth().padding(horizontal = if (isWide) 24.dp else 14.dp)) {
                            HomeListItem(
                                item,
                                onItemClick,
                                onItemLongClick,
                                onArtistClick,
                                onAlbumClick,
                                onPlayAlbum,
                                currentSongId,
                                isPlaying,
                                isItemEnabled,
                                isWide,
                            )
                        }
                    }
                }
            }
            return@forEach
        }
        item(key = shelf.key, contentType = shelf.style) {
            Box(
                modifier =
                    Modifier
                        .animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        ).fillMaxWidth()
                        .padding(bottom = if (isWide) 24.dp else 0.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(modifier = if (isWide) Modifier.widthIn(max = 1400.dp).fillMaxWidth() else Modifier.fillMaxWidth()) {
                    HomeShelfTransition(shelf) { current ->
                        DefaultHomeShelf(
                            shelf = current,
                            shuffleLabel = shuffleLabel,
                            onItemClick = onItemClick,
                            onVideoItemClick = onVideoItemClick,
                            onSpeedDialItemClick = onSpeedDialItemClick,
                            onItemLongClick = onItemLongClick,
                            onShuffleSongs = onShuffleSongs,
                            onPlaySongs = onPlaySongs,
                            onLibraryClick = onLibraryClick,
                            onLocalShelfClick = onLocalShelfClick,
                            onSpeedDialItemLongClick = onSpeedDialItemLongClick,
                            onSpeedDialItemSecondaryClick = onSpeedDialItemSecondaryClick,
                            onArtistClick = onArtistClick,
                            onAlbumClick = onAlbumClick,
                            onPlayAlbum = onPlayAlbum,
                            currentSongId = currentSongId,
                            isPlaying = isPlaying,
                            isItemEnabled = isItemEnabled,
                            onShowSurpriseMenu = onShowSurpriseMenu,
                            onShowSurpriseSecondaryMenu = onShowSurpriseSecondaryMenu,
                            isLandscape = isLandscape,
                            speedDialSurpriseAtEndOfFirstPage = speedDialSurpriseAtEndOfFirstPage,
                            isWide = isWide,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DefaultHomeShelf(
    shelf: HomeShelf,
    shuffleLabel: String,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemClick: ((YTItem) -> Unit)? = null,
    onShuffleSongs: ((List<SongItem>) -> Unit)?,
    onLibraryClick: ((LibraryFilterType?) -> Unit)?,
    onLocalShelfClick: ((HomeShelf) -> Unit)? = null,
    onSpeedDialItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemSecondaryClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean = { true },
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    isLandscape: Boolean = false,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    isWide: Boolean = false,
    onPlaySongs: ((List<SongItem>) -> Unit)? = null,
) {
    val isVideoShelf = shelf.style != HomeShelfStyle.SPEED_DIAL && !shelf.compactRows && shelf.items.isVideoShelf()
    Column(Modifier.fillMaxWidth()) {
        HomeShelfHeader(
            shelf,
            shuffleLabel,
            if (isVideoShelf) onVideoItemClick else onItemClick,
            onShuffleSongs,
            onLibraryClick,
            onLocalShelfClick,
            isItemEnabled,
            isWide,
            onPlaySongs,
        )

        if (isVideoShelf) {
            val state = rememberCarouselState { shelf.items.size }
            DesktopHorizontalScrollControls(state) {
                VideoShelf(
                    items = shelf.items,
                    showDurationBadge = true,
                    onItemClick = onVideoItemClick,
                    onItemLongClick = onItemLongClick,
                    isWide = isWide,
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    isItemEnabled = isItemEnabled,
                    onArtistClick = onArtistClick,
                    onAlbumClick = onAlbumClick,
                    state = state,
                )
            }
            return@Column
        }
        when (shelf.style) {
            HomeShelfStyle.QUICK_GRID -> {
                HomeQuickGrid(
                    shelf = shelf,
                    onItemClick = onItemClick,
                    onItemLongClick = onItemLongClick,
                    isItemEnabled = isItemEnabled,
                    isWide = isWide,
                )
            }

            HomeShelfStyle.CAROUSEL, HomeShelfStyle.ALBUM_CAROUSEL, HomeShelfStyle.SIMILAR_TO -> {
                HomeCarouselShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isWide,
                )
            }

            HomeShelfStyle.SPEED_DIAL -> {
                HomeSpeedDialShelf(
                    shelf,
                    onSpeedDialItemClick ?: onItemClick,
                    onSpeedDialItemLongClick,
                    onSpeedDialItemSecondaryClick,
                    onShowSurpriseMenu,
                    onShowSurpriseSecondaryMenu,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isLandscape,
                    speedDialSurpriseAtEndOfFirstPage,
                    isWide,
                )
            }

            HomeShelfStyle.SONG_GRID -> {
                HomeGridShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isWide,
                )
            }

            HomeShelfStyle.MOOD_AND_GENRES -> {
                HomeMoodsShelf(shelf, onItemClick, isItemEnabled, isWide)
            }

            HomeShelfStyle.SONG_LIST -> {
                HomeListShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isWide,
                )
            }
        }
    }
}

@Composable
private fun HomeShelfHeader(
    shelf: HomeShelf,
    shuffleLabel: String,
    onItemClick: (YTItem) -> Unit,
    onShuffleSongs: ((List<SongItem>) -> Unit)?,
    onLibraryClick: ((LibraryFilterType?) -> Unit)?,
    onLocalShelfClick: ((HomeShelf) -> Unit)?,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean,
    onPlaySongs: ((List<SongItem>) -> Unit)?,
) {
    val songs = shelf.items.filterIsInstance<SongItem>().filter(isItemEnabled)
    val isLibraryAlbums = shelf.headerAction == HomeShelfHeaderAction.LIBRARY && shelf.browseId?.startsWith("FEmusic_library") == true
    SectionTitle(
        title = shelf.headerTitle ?: shelf.title,
        label = shelf.label,
        thumbnailUrl = shelf.thumbnail,
        isArtistEndpoint = shelf.headerArtistId != null,
        artworkSeed = shelf.headerArtistId.orEmpty(),
        seeAllLabel = stringResource(Res.string.see_all),
        modifier =
            Modifier
                .padding(horizontal = if (isWide) 24.dp else 14.dp)
                .padding(top = if (isWide) 0.dp else 20.dp, bottom = if (isWide) 0.dp else 12.dp),
        onClick =
            if (shelf.items.isNotEmpty() || shelf.headerAction == HomeShelfHeaderAction.BROWSE || isLibraryAlbums) {
                when (shelf.headerNavigationAction(onLocalShelfClick != null)) {
                    HomeShelfHeaderAction.BROWSE -> {
                        shelf.browseId?.takeIf(String::isNotBlank)?.let { id ->
                            { onItemClick(BrowseItem(id, shelf.title, params = shelf.params)) }
                        }
                    }

                    HomeShelfHeaderAction.LIBRARY -> {
                        onLibraryClick?.let { click -> { click(LibraryFilterType.ALBUMS.takeIf { isLibraryAlbums }) } }
                    }

                    HomeShelfHeaderAction.LOCAL -> {
                        onLocalShelfClick?.let { click -> { click(shelf) } }
                    }

                    else -> {
                        null
                    }
                }
            } else {
                null
            },
        playAllLabel = stringResource(Res.string.artist_play_all),
        onPlayAllClick =
            onPlaySongs?.takeIf { shelf.headerAction == HomeShelfHeaderAction.PLAY_ALL && songs.isNotEmpty() }?.let { play ->
                { play(songs) }
            },
        shuffleLabel = shuffleLabel,
        onShuffleClick =
            onShuffleSongs?.takeIf { shelf.headerAction == HomeShelfHeaderAction.SHUFFLE && songs.isNotEmpty() }?.let { shuffle ->
                { shuffle(songs) }
            },
        isWide = isWide,
    )
}

@Composable
private fun HomeCarouselShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
) {
    val imageSize = if (isWide) CarouselItemSize else 150.dp
    val state = rememberCarouselState { shelf.items.size }
    DesktopHorizontalScrollControls(state) {
        // Material 3 1.13 defaults to one item per fling; keep momentum with snapping.
        val carouselFling = CarouselDefaults.multiBrowseFlingBehavior(state)
        HorizontalMultiBrowseCarousel(
            state = state,
            flingBehavior = carouselFling,
            preferredItemWidth = imageSize,
            itemSpacing = CarouselItemSpacing,
            contentPadding = PaddingValues(0.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isWide) 24.dp else 14.dp)
                    .clip(RoundedCornerShape(CarouselItemCornerRadius))
                    .carouselScroll(state, carouselFling),
        ) { index ->
            val item = shelf.items[index]
            CarouselItem(
                item,
                imageSize,
                imageSize,
                isWide,
                isItemEnabled,
                onItemClick,
                onItemLongClick,
                onArtistClick,
                onAlbumClick,
                onPlayAlbum,
                currentSongId,
                isPlaying,
                carouselItemDrawInfo,
                Modifier.maskClip(carouselArtworkShape(item)),
            )
        }
    }
}

@Composable
private fun CarouselItem(
    item: YTItem,
    itemWidth: Dp,
    imageSize: Dp,
    isWide: Boolean,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)?,
    onAlbumClick: ((String) -> Unit)?,
    onPlayAlbum: ((AlbumItem) -> Unit)?,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    carouselItemDrawInfo: CarouselItemDrawInfo? = null,
    artworkModifier: Modifier = Modifier,
) {
    val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
    Box((if (carouselItemDrawInfo == null) Modifier.width(itemWidth) else Modifier.fillMaxWidth()).clipToBounds()) {
        val enabled = !item.isUnavailable && isItemEnabled(item)
        YTGridItem(
            item = item,
            subtitleOverride = homeCardSubtitle(item),
            showDurationBadge = item is EpisodeItem,
            onClick = { onItemClick(item) },
            onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
            onShowMenu = onItemLongClick,
            onArtistClick = onArtistClick.takeIf { enabled },
            onAlbumClick = onAlbumClick.takeIf { enabled },
            onAlbumPlay = onPlayAlbum?.let { play -> { (item as? AlbumItem)?.let(play) } },
            isCurrent = playback.isCurrent,
            isPlaying = playback.isPlaying,
            enabled = enabled,
            imageSize = imageSize,
            fillWidth = carouselItemDrawInfo != null,
            squareArtwork = carouselItemDrawInfo != null,
            artworkModifier = artworkModifier,
            carouselItemDrawInfo = carouselItemDrawInfo,
            contentPadding = 0.dp,
            largeText = isWide,
            clickableMetadata = isWide && !LocalIsTv.current,
        )
    }
}

@Composable
private fun HomeGridShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
) {
    val rows = shelf.rows ?: 2
    val useCards = rows == 2 && !shelf.compactRows
    if (useCards && shelf.items.any { it is AlbumItem || it is PlaylistItem || it is ArtistItem }) {
        HomeCarouselShelf(
            shelf,
            onItemClick,
            onItemLongClick,
            onArtistClick,
            onAlbumClick,
            onPlayAlbum,
            currentSongId,
            isPlaying,
            isItemEnabled,
            isWide,
        )
        return
    }
    val imageSize = if (isWide) 180.dp else currentGridThumbnailHeight()
    val rowHeight =
        if (useCards) {
            imageSize + gridCaptionHeight(isWide)
        } else {
            maxOf(48.dp, with(LocalDensity.current) { 36.sp.toDp() })
        }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val itemWidth =
            if (useCards) {
                imageSize
            } else if (isWide) {
                420.dp
            } else {
                (maxWidth - 66.dp).coerceIn(240.dp, 346.dp)
            }
        HomeGallery(
            shelf,
            rows,
            itemWidth,
            rowHeight,
            if (useCards) (if (isWide) 10.dp else GridTileSpacing) else 18.dp,
            isWide = isWide,
        ) { _, item ->
            if (useCards) {
                CarouselItem(
                    item,
                    itemWidth,
                    imageSize,
                    isWide,
                    isItemEnabled,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                )
            } else {
                GridShelfItem(
                    item,
                    itemWidth,
                    isWide,
                    isItemEnabled,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                )
            }
        }
    }
}

@Composable
private fun GridShelfItem(
    item: YTItem,
    itemWidth: Dp,
    isWide: Boolean,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)?,
    onAlbumClick: ((String) -> Unit)?,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
) {
    val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
    Box(Modifier.width(itemWidth).clipToBounds()) {
        val enabled = !item.isUnavailable && isItemEnabled(item)
        YTListItem(
            item = item,
            onClick = { onItemClick(item) },
            onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
            onShowMenu = onItemLongClick?.let { handler -> { handler(item) } },
            contentPadding = PaddingValues(0.dp),
            onArtistClick = onArtistClick.takeIf { enabled },
            onAlbumClick = onAlbumClick.takeIf { enabled },
            onAlbumPlay = onPlayAlbum?.let { play -> { (item as? AlbumItem)?.let(play) } },
            isCurrent = playback.isCurrent,
            isPlaying = playback.isPlaying,
            enabled = enabled,
            clickableMetadata = isWide && !LocalIsTv.current,
        )
    }
}

@Composable
private fun HomeSpeedDialShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onShowSpeedDialMenu: ((YTItem) -> Unit)?,
    onShowSpeedDialSecondaryMenu: ((YTItem) -> Unit)?,
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isLandscape: Boolean = false,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    isWide: Boolean = false,
) {
    val horizontalPadding = if (isWide) 24.dp else 14.dp
    val gridState = rememberLazyGridState()
    DesktopHorizontalScrollControls(gridState) {
        SpeedDialGrid(
            items = shelf.items,
            pinnedIds = shelf.speedDialPinnedIds ?: emptyList(),
            surprisePinned = shelf.speedDialSurprisePinned ?: false,
            onItemClick = onItemClick,
            onShowSpeedDialMenu = onShowSpeedDialMenu,
            onShowSpeedDialSecondaryMenu = onShowSpeedDialSecondaryMenu,
            onShowSurpriseMenu = onShowSurpriseMenu,
            onShowSurpriseSecondaryMenu = onShowSurpriseSecondaryMenu,
            currentSongId = currentSongId,
            isPlaying = isPlaying,
            isItemEnabled = isItemEnabled,
            isLandscape = isLandscape,
            surpriseAtEndOfFirstPage = speedDialSurpriseAtEndOfFirstPage,
            modifier = if (isLandscape) Modifier else Modifier.padding(horizontal = horizontalPadding),
            contentPadding = if (isLandscape) PaddingValues(horizontal = horizontalPadding) else PaddingValues(0.dp),
            landscapeMaxItemSize = if (isWide) 170.dp else 136.dp,
            gridState = gridState,
        )
    }
}

@Composable
private fun HomeMoodsShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
) {
    val cardWidth = if (isWide) 240.dp else 185.dp
    HomeGallery(shelf, 4, cardWidth, 52.dp, 5.dp, rowSpacing = 5.dp, isWide = isWide) { index, item ->
        MoodsItem(item, index, shelf.items.size, cardWidth, isItemEnabled, onItemClick)
    }
}

@Composable
private fun HomeGallery(
    shelf: HomeShelf,
    rows: Int,
    itemWidth: Dp,
    rowHeight: Dp,
    pageSpacing: Dp,
    rowSpacing: Dp = 8.dp,
    isWide: Boolean,
    content: @Composable (Int, YTItem) -> Unit,
) {
    val pageCount = (shelf.items.size + rows - 1) / rows
    val galleryModifier =
        Modifier.fillMaxWidth().height(rowHeight * rows + rowSpacing * (rows - 1)).clipToBounds()
    val contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else GridScreenPadding)
    val pageContent: @Composable (Int) -> Unit = { page ->
        Column(Modifier.width(itemWidth), verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
            repeat(rows) { row ->
                val index = page * rows + row
                shelf.items.getOrNull(index)?.let { item ->
                    Box(Modifier.fillMaxWidth().height(rowHeight).clipToBounds()) {
                        content(index, item)
                    }
                }
            }
        }
    }
    if (isDesktop) {
        val state = rememberLazyListState()
        DesktopHorizontalScrollControls(state) {
            LazyRow(
                state = state,
                horizontalArrangement = Arrangement.spacedBy(pageSpacing),
                contentPadding = contentPadding,
                modifier = galleryModifier.carouselScroll(state),
            ) {
                items(pageCount, key = { page -> shelf.items[page * rows].homeKey(shelf.key, page * rows) }) { page ->
                    pageContent(page)
                }
            }
        }
        return
    }
    val state = rememberPagerState { pageCount }
    val flingBehavior = PagerDefaults.flingBehavior(state, pagerSnapDistance = PagerSnapDistance.atMost(pageCount))
    HorizontalPager(
        state = state,
        pageSize = PageSize.Fixed(itemWidth),
        pageSpacing = pageSpacing,
        flingBehavior = flingBehavior,
        key = { page -> shelf.items[page * rows].homeKey(shelf.key, page * rows) },
        verticalAlignment = Alignment.Top,
        contentPadding = contentPadding,
        modifier = galleryModifier.carouselScroll(state, flingBehavior),
    ) { page ->
        pageContent(page)
    }
}

@Composable
private fun MoodsItem(
    item: YTItem,
    index: Int,
    count: Int,
    cardWidth: Dp,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
) {
    GenreCard(
        title = item.title,
        thumbnail = (item as? BrowseItem)?.displayThumbnailUrl,
        onClick = { if (isItemEnabled(item)) onItemClick(item) },
        shape =
            RoundedCornerShape(
                topStart = if (index == 0) 12.dp else 5.dp,
                topEnd = if (index == (count - 1) / 4 * 4) 12.dp else 5.dp,
                bottomStart = if (index == minOf(3, count - 1)) 12.dp else 5.dp,
                bottomEnd = if (index == count - 1) 12.dp else 5.dp,
            ),
        modifier = Modifier.width(cardWidth),
    )
}

private fun YTItem.homeKey(
    shelfKey: String,
    index: Int,
): String =
    when (this) {
        is SongItem -> "song_${shelfKey}_${id}_$index"
        is BrowseItem -> "browse_${shelfKey}_${id}_${params.orEmpty()}_$index"
        else -> "item_${shelfKey}_${id}_$index"
    }

@Composable
private fun HomeListShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = if (isWide) 24.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (isWide) 8.dp else 4.dp),
    ) {
        shelf.items.forEach { item ->
            HomeListItem(
                item,
                onItemClick,
                onItemLongClick,
                onArtistClick,
                onAlbumClick,
                onPlayAlbum,
                currentSongId,
                isPlaying,
                isItemEnabled,
                isWide,
            )
        }
    }
}

@Composable
private fun HomeQuickGrid(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean,
) {
    val rows = remember(shelf.items) { shelf.items.chunked(2) }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 24.dp else 14.dp)
                .padding(top = 4.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { item ->
                    QuickGridTile(
                        item = item,
                        onClick = { onItemClick(item) },
                        onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
                        enabled = !item.isUnavailable && isItemEnabled(item),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuickGridTile(
    item: YTItem,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .height(56.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(TugtuginColors.Chip)
                .alpha(if (enabled) 1f else 0.38f)
                .combinedClickable(
                    enabled = enabled || onLongClick != null,
                    onClick = { if (enabled) onClick() },
                    onLongClick = onLongClick,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TugtuginArtwork(item, 56.dp)
        Text(
            text = item.title,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TugtuginColors.Text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TugtuginHomeRow(
    item: YTItem,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    enabled: Boolean,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
) {
    val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
    val song = item as? SongItem
    val subtitle =
        when {
            song != null -> song.artists.joinToString(", ") { it.name }
            item is AlbumItem -> item.artists.joinToString(", ") { it.name }
            else -> homeCardSubtitle(item).orEmpty()
        }
    val isCurrent = playback.isCurrent
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(8.dp))
                .alpha(if (enabled) 1f else 0.38f)
                .combinedClickable(
                    enabled = enabled || onLongClick != null,
                    onClick = {
                        if (enabled) {
                            CollectionPreviews.record(item)
                            onClick()
                        }
                    },
                    onLongClick = onLongClick,
                ).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TugtuginArtwork(item, 48.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isCurrent) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Equalizer,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else TugtuginColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (song?.isExplicit == true) {
                    ExplicitBadge()
                    Spacer(Modifier.width(6.dp))
                }
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = TugtuginColors.Sub,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (onLongClick != null) {
            IconButton(onClick = onLongClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = MetrolistIcons.Filled.MoreVert,
                    contentDescription = stringResource(Res.string.more_options),
                    modifier = Modifier.size(18.dp),
                    tint = TugtuginColors.Sub,
                )
            }
        }
    }
}

@Composable
private fun TugtuginArtwork(
    item: YTItem,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val shape = if (item is ArtistItem) CircleShape else RoundedCornerShape(4.dp)
    Box(
        modifier =
            modifier
                .size(size)
                .clip(shape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
    ) {
        if (item is PlaylistItem) {
            PlaylistCoverImage(item, Modifier.fillMaxSize())
        } else {
            AsyncImage(
                url = item.displayThumbnailUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun HomeListItem(
    item: YTItem,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)?,
    onAlbumClick: ((String) -> Unit)?,
    onPlayAlbum: ((AlbumItem) -> Unit)?,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean,
) {
    val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
    val enabled = !item.isUnavailable && isItemEnabled(item)
    YTListItem(
        item = item,
        onClick = { onItemClick(item) },
        onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
        onShowMenu = onItemLongClick?.let { handler -> { handler(item) } },
        onArtistClick = onArtistClick.takeIf { enabled },
        onAlbumClick = onAlbumClick.takeIf { enabled },
        onAlbumPlay = onPlayAlbum?.let { play -> { (item as? AlbumItem)?.let(play) } },
        isCurrent = playback.isCurrent,
        isPlaying = playback.isPlaying,
        enabled = enabled,
        clickableMetadata = isWide && !LocalIsTv.current,
    )
}

internal fun homeCardSubtitle(item: YTItem): String? =
    when (item) {
        is PlaylistItem -> {
            item.subtitle
        }

        is PodcastItem -> {
            listOfNotNull(item.author, item.episodeCount).joinToString(" • ")
        }

        is EpisodeItem -> {
            listOfNotNull(
                item.author?.displayName,
                item.subtitle ?: listOfNotNull(item.publishDateText, item.viewCountText).joinToString(" • ").takeIf(String::isNotBlank),
                item.durationText ?: item.duration?.let { formatDuration(it * 1000) },
            ).distinct().joinToString(" • ")
        }

        else -> {
            null
        }
    }?.takeIf(String::isNotBlank)
