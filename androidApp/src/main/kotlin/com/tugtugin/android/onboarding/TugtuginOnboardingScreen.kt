package com.tugtugin.android.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.continue_action
import com.metrolist.shared.generated.resources.done
import com.metrolist.shared.generated.resources.onboarding_artist_seed_query
import com.metrolist.shared.generated.resources.onboarding_artists_load_failed
import com.metrolist.shared.generated.resources.onboarding_artists_title
import com.metrolist.shared.generated.resources.onboarding_great_picks_description
import com.metrolist.shared.generated.resources.onboarding_great_picks_title
import com.metrolist.shared.generated.resources.onboarding_name_description
import com.metrolist.shared.generated.resources.onboarding_name_placeholder
import com.metrolist.shared.generated.resources.onboarding_name_required
import com.metrolist.shared.generated.resources.onboarding_name_title
import com.metrolist.shared.generated.resources.onboarding_no_artist_match
import com.metrolist.shared.generated.resources.onboarding_not_now
import com.metrolist.shared.generated.resources.onboarding_selected_count
import com.metrolist.shared.generated.resources.onboarding_start_listening
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.generated.resources.search
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.TugtuginColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private data class OnboardingArtist(
    val id: String,
    val name: String,
    val thumbnail: String?,
)

private val OnboardingArtistListSaver =
    listSaver<List<OnboardingArtist>, String>(
        save = { artists ->
            artists.flatMap { artist -> listOf(artist.id, artist.name, artist.thumbnail.orEmpty()) }
        },
        restore = { values ->
            values
                .chunked(3)
                .mapNotNull { chunk ->
                    if (chunk.size < 3 || chunk[0].isBlank()) {
                        null
                    } else {
                        OnboardingArtist(
                            id = chunk[0],
                            name = chunk[1],
                            thumbnail = chunk[2].takeIf { it.isNotBlank() },
                        )
                    }
                }
        },
    )

@Composable
internal fun TugtuginOnboardingScreen(
    onComplete: (startPlayback: Boolean, firstArtistName: String?) -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedArtists by rememberSaveable(stateSaver = OnboardingArtistListSaver) {
        mutableStateOf<List<OnboardingArtist>>(emptyList())
    }
    var initialArtists by remember { mutableStateOf<List<OnboardingArtist>>(emptyList()) }
    var initialLoaded by remember { mutableStateOf(false) }
    var initialFailed by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<OnboardingArtist>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var searchFailed by remember { mutableStateOf(false) }
    var retryToken by remember { mutableIntStateOf(0) }
    val nameFocusRequester = remember { FocusRequester() }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    fun submitName() {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            nameError = true
            nameFocusRequester.requestFocus()
            return
        }
        name = trimmed
        nameError = false
        step = 1
    }

    fun finish(startPlayback: Boolean) {
        val trimmed = name.trim()
        Settings.shared.localProfileName = trimmed
        Settings.shared.localProfileArtistIds = selectedArtists.joinToString(",") { it.id }
        onComplete(startPlayback, selectedArtists.firstOrNull()?.name)
    }

    val seedQuery = stringResource(Res.string.onboarding_artist_seed_query)
    LaunchedEffect(retryToken, seedQuery) {
        initialLoaded = false
        initialFailed = false
        var loaded = emptyList<OnboardingArtist>()
        try {
            val page = GlobalYouTubeRepository.instance.searchFiltered(query = seedQuery, filter = SearchFilter.ARTIST)
            loaded =
                page.items
                    .filterIsInstance<ArtistItem>()
                    .distinctBy { artist -> artist.id }
                    .take(60)
                    .map { artist ->
                        OnboardingArtist(
                            id = artist.id,
                            name = artist.title,
                            thumbnail = artist.thumbnail,
                        )
                    }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            loaded = emptyList()
        }
        if (loaded.isEmpty()) {
            try {
                val home = GlobalYouTubeRepository.instance.getHomePageData()
                loaded =
                    home.sections
                        .flatMap { section -> section.items }
                        .filterIsInstance<ArtistItem>()
                        .distinctBy { artist -> artist.id }
                        .take(60)
                        .map { artist ->
                            OnboardingArtist(
                                id = artist.id,
                                name = artist.title,
                                thumbnail = artist.thumbnail,
                            )
                        }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                loaded = emptyList()
            }
        }
        initialArtists = loaded
        initialFailed = loaded.isEmpty()
        initialLoaded = true
    }

    LaunchedEffect(query, step, initialArtists, initialLoaded, retryToken) {
        if (step != 1) return@LaunchedEffect
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            results = initialArtists
            searching = false
            searchFailed = false
            return@LaunchedEffect
        }
        delay(300)
        searching = true
        searchFailed = false
        try {
            val page =
                GlobalYouTubeRepository.instance.searchFiltered(
                    query = trimmed,
                    filter = SearchFilter.ARTIST,
                )
            results =
                page.items
                    .filterIsInstance<ArtistItem>()
                    .distinctBy { artist -> artist.id }
                    .map { artist ->
                        OnboardingArtist(
                            id = artist.id,
                            name = artist.title,
                            thumbnail = artist.thumbnail,
                        )
                    }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            results = emptyList()
            searchFailed = true
        } finally {
            searching = false
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = TugtuginColors.Background) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .imePadding(),
        ) {
            when (step) {
                0 ->
                    NameStep(
                        name = name,
                        nameError = nameError,
                        focusRequester = nameFocusRequester,
                        onNameChange = { value ->
                            if (value.length <= 24) {
                                name = value
                                nameError = false
                            }
                        },
                        onSubmit = ::submitName,
                    )

                1 ->
                    ArtistsStep(
                        query = query,
                        onQueryChange = { query = it },
                        artists = if (query.isBlank()) initialArtists else results,
                        selectedArtists = selectedArtists,
                        loading = if (query.isBlank()) !initialLoaded else searching,
                        failed = if (query.isBlank()) initialFailed else searchFailed,
                        onToggle = { artist ->
                            selectedArtists =
                                if (selectedArtists.any { it.id == artist.id }) {
                                    selectedArtists.filterNot { it.id == artist.id }
                                } else {
                                    selectedArtists + artist
                                }
                        },
                        onBack = { step = 0 },
                        onRetry = { retryToken += 1 },
                        onDone = { step = 2 },
                    )

                else ->
                    GreatPicksStep(
                        artists = selectedArtists.take(3),
                        onStartListening = { finish(true) },
                        onNotNow = { finish(false) },
                    )
            }
        }
    }
}

@Composable
private fun NameStep(
    name: String,
    nameError: Boolean,
    focusRequester: FocusRequester,
    onNameChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(Res.string.onboarding_name_title),
            color = TugtuginColors.Text,
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1).sp,
            lineHeight = 38.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.onboarding_name_description),
            color = TugtuginColors.Sub,
            fontSize = 14.sp,
            lineHeight = 21.sp,
        )
        Spacer(Modifier.height(20.dp))
        BasicTextField(
            value = name,
            onValueChange = onNameChange,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { focused = it.isFocused },
            textStyle =
                TextStyle(
                    color = TugtuginColors.Text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            cursorBrush = SolidColor(TugtuginColors.Green),
            singleLine = true,
            keyboardOptions =
                KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            decorationBox = { innerTextField ->
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (focused) Color(0xFF2A2A2A) else TugtuginColors.Field,
                                shape = RoundedCornerShape(10.dp),
                            ).border(
                                width = 2.dp,
                                color = if (focused) TugtuginColors.Text else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                            ).padding(horizontal = 18.dp, vertical = 16.dp),
                ) {
                    if (name.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.onboarding_name_placeholder),
                            color = Color(0xFF6B6B6B),
                            fontSize = 20.sp,
                        )
                    }
                    innerTextField()
                }
            },
        )
        Text(
            text = if (nameError) stringResource(Res.string.onboarding_name_required) else "",
            color = TugtuginColors.Red,
            fontSize = 13.sp,
            fontWeight = if (nameError) FontWeight.SemiBold else FontWeight.Normal,
            lineHeight = 19.sp,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 19.dp)
                    .padding(top = 12.dp),
        )
        Spacer(Modifier.height(14.dp))
        GreenPillButton(
            label = stringResource(Res.string.continue_action),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ArtistsStep(
    query: String,
    onQueryChange: (String) -> Unit,
    artists: List<OnboardingArtist>,
    selectedArtists: List<OnboardingArtist>,
    loading: Boolean,
    failed: Boolean,
    onToggle: (OnboardingArtist) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
) {
    val selectedIds = remember(selectedArtists) { selectedArtists.mapTo(mutableSetOf()) { it.id } }
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.back),
                    tint = TugtuginColors.Text,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = stringResource(Res.string.onboarding_artists_title),
                color = TugtuginColors.Text,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.9).sp,
                lineHeight = 34.sp,
            )
            Spacer(Modifier.height(14.dp))
            SearchField(query = query, onQueryChange = onQueryChange)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                loading && artists.isEmpty() -> {
                    CircularProgressIndicator(
                        color = TugtuginColors.Green,
                        modifier = Modifier.align(Alignment.Center).size(32.dp),
                    )
                }

                artists.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text =
                                if (query.isBlank()) {
                                    stringResource(Res.string.onboarding_artists_load_failed)
                                } else {
                                    stringResource(Res.string.onboarding_no_artist_match, query.trim())
                                },
                            color = TugtuginColors.Sub,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                        )
                        if (failed) {
                            TextButton(onClick = onRetry) {
                                Text(
                                    text = stringResource(Res.string.retry),
                                    color = TugtuginColors.Text,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(items = artists, key = { artist -> artist.id }) { artist ->
                            ArtistCell(
                                artist = artist,
                                selected = artist.id in selectedIds,
                                onClick = { onToggle(artist) },
                            )
                        }
                    }
                }
            }
            SelectionFooter(
                selectedCount = selectedArtists.size,
                onDone = onDone,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle =
            TextStyle(
                color = TugtuginColors.Text,
                fontSize = 15.sp,
            ),
        cursorBrush = SolidColor(TugtuginColors.Green),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        decorationBox = { innerTextField ->
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(TugtuginColors.Field, RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Search,
                    contentDescription = null,
                    tint = TugtuginColors.Sub,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.search),
                            color = Color(0xFF7A7A7A),
                            fontSize = 15.sp,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun ArtistCell(
    artist: OnboardingArtist,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Checkbox,
                ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(TugtuginColors.Chip),
        ) {
            if (artist.thumbnail != null) {
                AsyncImage(
                    model = artist.thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Person,
                    contentDescription = null,
                    tint = TugtuginColors.Sub,
                    modifier = Modifier.align(Alignment.Center).size(36.dp),
                )
            }
            if (selected) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                            .size(26.dp)
                            .background(TugtuginColors.Green, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.Check,
                        contentDescription = null,
                        tint = TugtuginColors.Black,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Text(
            text = artist.name,
            color = TugtuginColors.Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun SelectionFooter(
    selectedCount: Int,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, TugtuginColors.Background),
                        ),
                    ),
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(TugtuginColors.Background)
                    .padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text =
                    if (selectedCount >= 3) {
                        pluralStringResource(
                            Res.plurals.onboarding_selected_count,
                            selectedCount,
                            selectedCount,
                        )
                    } else {
                        ""
                    },
                color = TugtuginColors.Sub,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            GreenPillButton(
                label = stringResource(Res.string.done),
                enabled = selectedCount >= 3,
                onClick = onDone,
                modifier = Modifier.width(104.dp),
            )
        }
    }
}

@Composable
private fun GreatPicksStep(
    artists: List<OnboardingArtist>,
    onStartListening: () -> Unit,
    onNotNow: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(64.dp))
        ArtistCircles(artists)
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(Res.string.onboarding_great_picks_title),
            color = TugtuginColors.Text,
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1.1).sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(Res.string.onboarding_great_picks_description),
            color = TugtuginColors.Sub,
            fontSize = 16.sp,
            lineHeight = 23.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(26.dp))
        Button(
            onClick = onStartListening,
            shape = RoundedCornerShape(24.dp),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = TugtuginColors.Text,
                    contentColor = TugtuginColors.Black,
                ),
            contentPadding = PaddingValues(horizontal = 30.dp),
            modifier = Modifier.height(48.dp),
        ) {
            Text(
                text = stringResource(Res.string.onboarding_start_listening),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        TextButton(
            onClick = onNotNow,
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text(
                text = stringResource(Res.string.onboarding_not_now),
                color = TugtuginColors.Text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ArtistCircles(artists: List<OnboardingArtist>) {
    Box(Modifier.size(width = 282.dp, height = 210.dp)) {
        CircleArtwork(
            artist = artists.getOrNull(2),
            size = 110.dp,
            offsetX = 170.dp,
            offsetY = 98.dp,
        )
        CircleArtwork(
            artist = artists.getOrNull(1),
            size = 154.dp,
            offsetX = 88.dp,
            offsetY = 0.dp,
        )
        CircleArtwork(
            artist = artists.getOrNull(0),
            size = 124.dp,
            offsetX = 0.dp,
            offsetY = 40.dp,
        )
    }
}

@Composable
private fun CircleArtwork(
    artist: OnboardingArtist?,
    size: Dp,
    offsetX: Dp,
    offsetY: Dp,
) {
    Box(
        modifier =
            Modifier
                .offset(x = offsetX, y = offsetY)
                .size(size)
                .clip(CircleShape)
                .background(TugtuginColors.CardRaised)
                .border(3.dp, TugtuginColors.Background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (artist?.thumbnail != null) {
            AsyncImage(
                model = artist.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = MetrolistIcons.Outlined.Person,
                contentDescription = null,
                tint = TugtuginColors.Sub,
                modifier = Modifier.size(size * 0.34f),
            )
        }
    }
}

@Composable
private fun GreenPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = TugtuginColors.Green,
                contentColor = TugtuginColors.Black,
                disabledContainerColor = TugtuginColors.Green.copy(alpha = 0.4f),
                disabledContentColor = TugtuginColors.Black.copy(alpha = 0.4f),
            ),
        contentPadding = PaddingValues(horizontal = 22.dp),
        modifier = modifier.height(44.dp),
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
