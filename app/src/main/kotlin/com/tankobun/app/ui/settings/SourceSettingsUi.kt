package com.tankobun.app.ui.settings

import androidx.compose.material3.AlertDialog

import com.tankobun.app.ui.icons.TankobunIcons

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.WindowInsets as AndroidWindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import com.tankobun.app.logic.nextInReadingOrderAfter
import com.tankobun.app.logic.sourceSettingsKey
import com.tankobun.app.state.DownloadStorageItem
import com.tankobun.app.state.ExtensionInstallRequest
import com.tankobun.app.state.LibraryItem
import com.tankobun.app.state.LibrarySection
import com.tankobun.app.state.RecentReadingProgress
import com.tankobun.app.state.TankobunUiState
import com.tankobun.core.extensions.ExtensionIndexEntry
import com.tankobun.core.model.AnilistMedia
import com.tankobun.core.model.AnilistMediaTag
import com.tankobun.core.model.AnilistRecommendation
import com.tankobun.core.model.AnilistScoreFormat
import com.tankobun.core.model.DownloadJob
import com.tankobun.core.model.DownloadState
import com.tankobun.core.model.MediaStatus
import com.tankobun.core.model.ReadingProgress
import com.tankobun.core.model.ReaderPage
import com.tankobun.core.model.ReaderMode
import com.tankobun.core.model.SourceChapter
import com.tankobun.core.model.SourceDescriptor
import com.tankobun.core.model.SourceSearchResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt


import com.tankobun.app.*
import com.tankobun.app.logic.*
import com.tankobun.app.state.*
import com.tankobun.app.ui.browse.*
import com.tankobun.app.ui.components.*
import com.tankobun.app.ui.downloads.*
import com.tankobun.app.ui.library.*
import com.tankobun.app.ui.media.*
import com.tankobun.app.ui.reader.*
import com.tankobun.app.ui.settings.*
import com.tankobun.app.ui.shell.*

@Composable
internal fun SourcesSettingsScreen(state: TankobunUiState, viewModel: MainViewModel, openRepository: Boolean = false) {
    val context = LocalContext.current
    state.repositoryIdentityReview?.let { change ->
        val unsignedIdentity = tankobunString(R.string.sources_repository_identity_none)
        fun identity(value: String) = if (value == "unsigned") unsignedIdentity else value
        AlertDialog(
            onDismissRequest = viewModel::dismissRepositoryIdentityReview,
            title = { Text(tankobunString(R.string.sources_repository_identity_changed)) },
            text = { Text(tankobunString(R.string.sources_repository_identity_review, change.repositoryUrl, identity(change.previousIdentity), identity(change.newIdentity))) },
            confirmButton = { TextButton(enabled = !state.extensionRepositoryLoading, onClick = { viewModel.approveRepositoryIdentity(change) }) {
                Text(tankobunString(R.string.sources_repository_identity_approve))
            } },
            dismissButton = { TextButton(onClick = viewModel::dismissRepositoryIdentityReview) { Text(tankobunString(R.string.common_cancel)) } },
        )
    }
    val chromeInsets = LocalTankobunChromeInsets.current
    var sourceSettingsQuery by rememberSaveable { mutableStateOf("") }
    var editingRepository by rememberSaveable { mutableStateOf<String?>(null) }
    val repositories = remember(state.extensionRepositories, state.availableExtensions, state.extensionRepositoryNames) {
        sourceRepositoryOptions(state.extensionRepositories + state.availableExtensions.map { it.repositoryUrl }, state.extensionRepositoryNames)
    }
    val repositoriesByPackage = remember(state.availableExtensions) {
        sourceRepositoriesByPackage(state.availableExtensions)
    }
    val repositoryNames = remember(repositories) { repositories.associate { it.url to it.name } }
    editingRepository?.takeIf { it in state.extensionRepositories }?.let { url ->
        SourceRepositoryNameDialog(
            currentName = state.extensionRepositoryNames[url].orEmpty(),
            automaticName = sourceRepositoryOptions(listOf(url)).single().name,
            onDismiss = { editingRepository = null },
            onSave = { name -> viewModel.renameExtensionRepository(url, name); editingRepository = null },
        )
    }
    val installLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        viewModel.onExtensionInstallerResult(result.resultCode)
    }
    LaunchedEffect(state.extensionInstallRequest?.apkUri) {
        val installRequest = state.extensionInstallRequest ?: return@LaunchedEffect
        try {
            installLauncher.launch(downloadedExtensionInstallIntent(installRequest))
            viewModel.consumeExtensionInstallRequest()
        } catch (cancel: kotlinx.coroutines.CancellationException) {
            throw cancel
        } catch (_: Exception) {
            viewModel.extensionInstallerLaunchFailed()
        }
    }
    val repositoryByPackage = remember(state.availableExtensions) {
        state.availableExtensions
            .groupBy { it.packageName }
            .mapValues { (_, entries) -> entries.maxBy { it.versionCode } }
    }
    val installedByPackage = remember(state.allInstalledSources, state.untrustedExtensions) {
        (state.allInstalledSources + state.untrustedExtensions.map { it.descriptor }).groupBy { it.packageName }
    }
    val pendingUpdates = remember(state.availableExtensions, installedByPackage) {
        pendingExtensionUpdates(installedByPackage.values.flatten(), state.availableExtensions)
    }
    val normalizedSourceSettingsQuery = remember(sourceSettingsQuery) {
        sourceSettingsQuery.trim().lowercase(Locale.ROOT)
    }
    val searchablePendingReviews = remember(state.untrustedExtensions, repositoryByPackage, normalizedSourceSettingsQuery) {
        state.untrustedExtensions.filter { candidate ->
            candidate.descriptor.matchesSourceSettingsQuery(normalizedSourceSettingsQuery, repositoryByPackage[candidate.descriptor.packageName])
        }.sortedBy { it.descriptor.name.extensionDisplayName().lowercase(Locale.ROOT) }
    }
    val pendingReviews = remember(searchablePendingReviews, state.hiddenExtensionRepositories, repositoriesByPackage) {
        searchablePendingReviews.filter { sourceRepositoryVisible(repositoriesByPackage[it.descriptor.packageName].orEmpty(), state.hiddenExtensionRepositories) }
    }
    val installedSourceSearchIndex = remember(
        state.allInstalledSources,
        repositoryByPackage,
    ) {
        state.allInstalledSources.map { source ->
            source to source.sourceSettingsSearchText(repositoryByPackage[source.packageName])
        }
    }
    val searchableInstalledSources = remember(installedSourceSearchIndex, normalizedSourceSettingsQuery) {
        installedSourceSearchIndex
            .filter { (_, searchText) -> searchText.contains(normalizedSourceSettingsQuery) }
            .map { (source, _) -> source }
    }
    val languageFilteredInstalledSources = remember(
        searchableInstalledSources,
        state.sourceLanguages,
    ) {
        searchableInstalledSources.filter { source ->
            val language = source.lang.normalizedSourceLanguage()
            language in state.sourceLanguages || language == UNIVERSAL_SOURCE_LANGUAGE
        }
    }
    val visibleInstalledSourceList = remember(languageFilteredInstalledSources, state.hiddenExtensionRepositories, repositoriesByPackage) {
        languageFilteredInstalledSources.filter { sourceRepositoryVisible(repositoriesByPackage[it.packageName].orEmpty(), state.hiddenExtensionRepositories) }
    }
    val sourceGroups = remember(visibleInstalledSourceList) {
        visibleInstalledSourceList
            .groupBy { it.lang.normalizedSourceLanguage() }
            .map { (language, sources) ->
                language to sources.sortedWith(
                    compareBy<SourceDescriptor> { it.name.extensionDisplayName().lowercase() }
                        .thenBy { it.id },
                )
            }
            .sortedWith(
                compareBy<Pair<String, List<SourceDescriptor>>> { sourceLanguageSortPriority(it.first) }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { sourceLanguageLabel(it.first) },
            )
    }
    val repositoryEntries = remember(state.availableExtensions) {
        state.availableExtensions.sortedWith(
            compareBy<ExtensionIndexEntry> { sourceLanguageSortPriority(it.lang.normalizedSourceLanguage()) }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name.extensionDisplayName() }
                .thenByDescending { it.versionCode },
        )
    }
    val repositorySearchIndex = remember(repositoryEntries) {
        repositoryEntries.map { extension -> extension to extension.sourceSettingsSearchText() }
    }
    val searchableRepositoryEntries = remember(repositorySearchIndex, normalizedSourceSettingsQuery) {
        repositorySearchIndex
            .filter { (_, searchText) -> searchText.contains(normalizedSourceSettingsQuery) }
            .map { (extension, _) -> extension }
    }
    val activeRepositoryEntries = remember(searchableRepositoryEntries, state.sourceLanguages) {
        searchableRepositoryEntries.filter {
            val language = it.lang.normalizedSourceLanguage()
            language in state.sourceLanguages || language == UNIVERSAL_SOURCE_LANGUAGE
        }
    }
    val visibleRepositoryEntries = remember(activeRepositoryEntries, state.hiddenExtensionRepositories) {
        visibleRepositoryExtensions(activeRepositoryEntries, state.hiddenExtensionRepositories)
    }
    val launchUninstall: (String) -> Unit = { packageName ->
        if (packageName.startsWith(com.tankobun.core.extensions.novel.LNREADER_PACKAGE_PREFIX)) viewModel.uninstallNovelPlugin(packageName)
        else if (installedByPackage[packageName]?.any { it.isPrivateExtension } == true) viewModel.removePrivateExtension(packageName)
        else requestExtensionUninstall(context, packageName)
    }

    val pagerState = rememberPagerState(initialPage = if (openRepository) 1 else 0, pageCount = { 2 })
    LaunchedEffect(openRepository) {
        if (openRepository) pagerState.scrollToPage(1)
    }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var sourceHeaderHeightPx by remember { mutableIntStateOf(0) }
    var tabHeaderHeightPx by remember { mutableIntStateOf(0) }
    var pageScrollOffsets by remember { mutableStateOf(List(2) { 0 }) }
    var pageScrollRequestOffsets by remember { mutableStateOf(List<Int?>(2) { null }) }
    var pageScrollRequestTokens by remember { mutableStateOf(List(2) { 0 }) }
    val currentPage = pagerState.currentPage.coerceIn(0, 1)
    val targetPage = pagerState.targetPage.coerceIn(0, 1)
    val currentScrollOffsetPx = pageScrollOffsets.getOrElse(currentPage) { 0 }
    val targetScrollOffsetPx = pageScrollOffsets.getOrElse(targetPage) { 0 }
    val currentHeaderIsPinned = sourceHeaderHeightPx > 0 && currentScrollOffsetPx >= sourceHeaderHeightPx
    val scrollOffsetForHeader = if (
        pagerState.isScrollInProgress &&
        targetPage != currentPage &&
        currentHeaderIsPinned
    ) {
        maxOf(currentScrollOffsetPx, targetScrollOffsetPx)
    } else {
        currentScrollOffsetPx
    }
    val headerCollapsePx = scrollOffsetForHeader.coerceAtMost(sourceHeaderHeightPx)
    val headerTranslationY = -headerCollapsePx.toFloat()
    val sharedHeaderHeight = with(density) { (sourceHeaderHeightPx + tabHeaderHeightPx).toDp() }
    var lastObservedPage by remember { mutableIntStateOf(currentPage) }

    fun requestPageScrollOffset(index: Int, offsetPx: Int) {
        if (sourceHeaderHeightPx <= 0) return
        val requestedOffsetPx = offsetPx.coerceAtLeast(0)
        pageScrollOffsets = pageScrollOffsets.toMutableList().also { offsets ->
            if (index in offsets.indices) offsets[index] = requestedOffsetPx
        }
        pageScrollRequestOffsets = pageScrollRequestOffsets.toMutableList().also { offsets ->
            if (index in offsets.indices) offsets[index] = requestedOffsetPx
        }
        pageScrollRequestTokens = pageScrollRequestTokens.toMutableList().also { tokens ->
            if (index in tokens.indices) tokens[index] = tokens[index] + 1
        }
    }

    fun pinPageAtContentTop(index: Int) {
        requestPageScrollOffset(index = index, offsetPx = sourceHeaderHeightPx)
    }

    LaunchedEffect(targetPage, sourceHeaderHeightPx) {
        if (targetPage != currentPage) {
            if (currentHeaderIsPinned) {
                pinPageAtContentTop(targetPage)
            } else {
                requestPageScrollOffset(
                    index = targetPage,
                    offsetPx = currentScrollOffsetPx.coerceAtMost(sourceHeaderHeightPx),
                )
            }
        }
    }

    LaunchedEffect(currentPage, sourceHeaderHeightPx) {
        val previousPage = lastObservedPage
        val previousPageWasPinned = sourceHeaderHeightPx > 0 &&
            pageScrollOffsets.getOrElse(previousPage) { 0 } >= sourceHeaderHeightPx
        lastObservedPage = currentPage
        if (previousPage != currentPage && previousPageWasPinned) {
            pinPageAtContentTop(currentPage)
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
    ) {
        val contentPaddingPx = with(density) { SourceSettingsContentPadding.roundToPx() }
        val topChromeInsetPx = with(density) { chromeInsets.top.roundToPx() }
        val bottomChromeInsetPx = with(density) { chromeInsets.bottom.roundToPx() }
        val sourceGroupGapPx = with(density) { 12.dp.roundToPx() }
        val sourceGroupHeaderHeightPx = with(density) { 58.dp.roundToPx() }
        val sourceRowHeightPx = with(density) { 58.dp.roundToPx() }
        val emptyStateHeightPx = with(density) { 160.dp.roundToPx() }
        val pendingReviewHeightPx = if (pendingReviews.isEmpty()) 0 else
            with(density) { (84.dp + 88.dp * pendingReviews.size).roundToPx() } + sourceGroupGapPx
        val installedContentHeightPx = pendingReviewHeightPx + if (sourceGroups.isEmpty()) {
            if (pendingReviews.isEmpty()) emptyStateHeightPx else 0
        } else {
            sourceGroups.sumOf { (_, sources) ->
                sourceGroupHeaderHeightPx + sourceRowHeightPx * sources.size
            } + sourceGroupGapPx * (sourceGroups.size - 1).coerceAtLeast(0)
        }
        val availablePinnedHeightPx = constraints.maxHeight - topChromeInsetPx - bottomChromeInsetPx
        val installedPinnedBottomPaddingPx = availablePinnedHeightPx -
            tabHeaderHeightPx -
            contentPaddingPx -
            installedContentHeightPx
        val installedBottomPadding = with(density) {
            maxOf(contentPaddingPx, installedPinnedBottomPaddingPx).toDp()
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val listState = rememberLazyListState()
            LaunchedEffect(openRepository, page) {
                if (openRepository && page == 1) listState.scrollToItem(0)
            }
            val pageBottomPadding = if (page == 0) installedBottomPadding else SourceSettingsContentPadding
            val pageContentPadding = PaddingValues(
                start = SourceSettingsContentPadding,
                top = chromeInsets.top + sharedHeaderHeight + SourceSettingsContentPadding,
                end = SourceSettingsContentPadding,
                bottom = chromeInsets.bottom + pageBottomPadding,
            )
            LaunchedEffect(listState) {
                snapshotFlow {
                    if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset
                    } else {
                        Int.MAX_VALUE
                    }
                }
                    .distinctUntilChanged()
                    .collect { scrollOffset ->
                        pageScrollOffsets = pageScrollOffsets.toMutableList().also { offsets ->
                            if (page in offsets.indices) offsets[page] = scrollOffset
                        }
                    }
            }
            LaunchedEffect(
                pageScrollRequestTokens.getOrElse(page) { 0 },
                pageScrollRequestOffsets.getOrNull(page),
            ) {
                val targetOffset = pageScrollRequestOffsets.getOrNull(page) ?: return@LaunchedEffect
                if (pageScrollRequestTokens.getOrElse(page) { 0 } > 0) {
                    listState.scrollToItem(0, targetOffset)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = pageContentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (page == 0) {
                    if (pendingReviews.isNotEmpty()) {
                        item(key = "pending-reviews") {
                            TankobunPanel(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(tankobunString(R.string.sources_trust_section), style = LocalTankobunStyle.current.typography.sectionLabel, color = LocalTankobunStyle.current.colors.accent)
                                        Text(tankobunString(R.string.sources_trust_group_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    pendingReviews.forEach { candidate ->
                                        val source = candidate.descriptor
                                        SourceSettingsRow(
                                            source = source,
                                            active = false,
                                            extension = repositoryByPackage[source.packageName],
                                            iconUrl = repositoryByPackage[source.packageName]?.let(viewModel::extensionIconUrl),
                                            installing = state.installingExtensionPackageName == source.packageName,
                                            installEnabled = state.installingExtensionPackageName == null && state.extensionUpdateProgress == null,
                                            onEnabledChange = {},
                                            onInstall = { requestExtensionInstall(context, viewModel, it) },
                                            onUninstall = launchUninstall,
                                            onMigrate = { viewModel.migrateExtension(candidate.descriptor.packageName) },
                                            onReview = { viewModel.reviewExtension(candidate) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (state.betaHiddenSources.isNotEmpty()) {
                        item(key = "beta-hidden-novels") {
                            Text(
                                tankobunString(R.string.beta_novel_sources_hidden),
                                modifier = Modifier.padding(horizontal = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (state.allInstalledSources.isEmpty() && state.untrustedExtensions.isEmpty()) {
                        item(key = "installed-empty") {
                            TankobunEmptyState(title = tankobunString(R.string.sources_empty_installed))
                        }
                    } else if (sourceGroups.isEmpty() && pendingReviews.isEmpty()) {
                        item(key = "installed-filter-empty") {
                            TankobunEmptyState(title = tankobunString(R.string.sources_empty_installed_filter))
                        }
                    } else {
                        items(sourceGroups, key = { it.first }) { (language, sources) ->
                            SourceLanguageGroupSection(
                                language = language,
                                sources = sources,
                                state = state,
                                repositoryByPackage = repositoryByPackage,
                                onSourceEnabledChange = viewModel::setSourceEnabled,
                                onGroupEnabledChange = viewModel::setSourcesEnabled,
                                installingPackageName = state.installingExtensionPackageName,
                                iconUrlFor = viewModel::extensionIconUrl,
                                onInstall = { entry -> requestExtensionInstall(context, viewModel, entry) },
                                onUninstall = launchUninstall,
                                onMigrate = { source -> viewModel.migrateExtension(source.packageName) },
                            )
                        }
                    }
                } else {
                    item(key = "repository-controls") {
                        SourceRepositoryControls(
                            repositoryUrl = state.extensionRepositoryUrl,
                            hasRepositories = state.extensionRepositories.isNotEmpty(),
                            loading = state.extensionRepositoryLoading,
                            onRepositoryUrlChange = viewModel::setExtensionRepositoryUrl,
                            onAddRepository = viewModel::addExtensionRepository,
                        )
                    }
                    if (state.extensionRepositories.isNotEmpty()) {
                        item(key = "repository-list-heading") {
                            SourceRepositoryListHeading(
                                count = state.extensionRepositories.size,
                                loading = state.extensionRepositoryLoading,
                                onRefresh = viewModel::refreshExtensionIndex,
                            )
                        }
                        itemsIndexed(state.extensionRepositories, key = { _, url -> "repo:$url" }) { index, url ->
                            SourceRepositoryRow(index + 1, url, enabled = !state.extensionRepositoryLoading,
                                visible = url !in state.hiddenExtensionRepositories,
                                name = repositoryNames[url],
                                onVisibilityChange = { viewModel.setExtensionRepositoryVisible(url, it) },
                                onRename = { editingRepository = url },
                                onRemove = { viewModel.removeExtensionRepository(url) })
                        }
                    }
                    if (visibleRepositoryEntries.isNotEmpty()) {
                        item(key = "repository-extension-count") {
                            Text(tankobunString(R.string.sources_extensions_shown, visibleRepositoryEntries.size),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (repositoryEntries.isEmpty()) {
                        item(key = "repository-empty") {
                            TankobunEmptyState(title = tankobunString(if (state.extensionRepositories.isEmpty()) R.string.sources_empty_repository else R.string.sources_no_repository_extensions))
                        }
                    } else {
                        if (visibleRepositoryEntries.isEmpty()) {
                            item(key = "repository-filter-empty") {
                                TankobunEmptyState(title = tankobunString(R.string.sources_empty_repository_filter))
                            }
                        }
                        items(visibleRepositoryEntries, key = { "${it.repositoryUrl}:${it.packageName}:${it.versionCode}" }) { extension ->
                            ExtensionRepositoryRow(
                                extension = extension,
                                installedSources = installedByPackage[extension.packageName].orEmpty(),
                                iconUrl = viewModel.extensionIconUrl(extension),
                                installing = state.installingExtensionPackageName == extension.packageName,
                                installEnabled = state.installingExtensionPackageName == null && state.extensionUpdateProgress == null,
                                onInstall = { requestExtensionInstall(context, viewModel, extension) },
                                onUninstall = { launchUninstall(extension.packageName) },
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationY = headerTranslationY }
                .background(LocalTankobunStyle.current.colors.backdrop)
                .padding(top = chromeInsets.top),
        ) {
            Column(
                modifier = Modifier.onSizeChanged { sourceHeaderHeightPx = it.height },
            ) {
                Spacer(Modifier.height(SourceSettingsContentPadding))
                SourceSettingsHeader(
                    activeInstalledCount = visibleInstalledSourceList.count { state.sourceActive(it) },
                    visibleInstalledCount = visibleInstalledSourceList.size + pendingReviews.size,
                    query = sourceSettingsQuery,
                    selectedTab = currentPage,
                    onQueryChange = { sourceSettingsQuery = it },
                    modifier = Modifier.padding(horizontal = SourceSettingsContentPadding),
                )
                ExtensionUpdatesControl(
                    pendingCount = pendingUpdates.size,
                    progress = state.extensionUpdateProgress,
                    enabled = state.installingExtensionPackageName == null,
                    onUpdateAll = { requestAllExtensionUpdates(context, viewModel, pendingUpdates) },
                    onStop = viewModel::stopUpdatingExtensions,
                    modifier = Modifier.padding(horizontal = SourceSettingsContentPadding),
                )
                state.message?.let { message ->
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.padding(horizontal = SourceSettingsContentPadding)) {
                        TankobunMessageBanner(message)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            Column(
                modifier = Modifier.onSizeChanged { tabHeaderHeightPx = it.height },
            ) {
                SourceSettingsTabRow(
                    selectedTab = currentPage,
                    installedCount = visibleInstalledSourceList.size + pendingReviews.size,
                    repositoryCount = visibleRepositoryEntries.size,
                    onSelectTab = { index ->
                        if (currentHeaderIsPinned) {
                            pinPageAtContentTop(index)
                        } else {
                            requestPageScrollOffset(
                                index = index,
                                offsetPx = currentScrollOffsetPx.coerceAtMost(sourceHeaderHeightPx),
                            )
                        }
                        scope.launch { pagerState.animateScrollToPage(index) }
                    },
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.52f)),
                )
            }
        }
    }
}

@Composable
internal fun SourceSettingsHeader(
    activeInstalledCount: Int,
    visibleInstalledCount: Int,
    query: String,
    selectedTab: Int,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editorQuery by remember { mutableStateOf(query) }
    LaunchedEffect(editorQuery) {
        delay(SOURCE_SETTINGS_SEARCH_DEBOUNCE_MILLIS)
        if (editorQuery != query) onQueryChange(editorQuery)
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tankobunString(R.string.sources_header),
                    style = LocalTankobunStyle.current.typography.sectionLabel,
                    color = LocalTankobunStyle.current.colors.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    tankobunString(R.string.sources_active_installed_count, activeInstalledCount, visibleInstalledCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        TankobunSearchField(
            value = editorQuery,
            onValueChange = { editorQuery = it },
            placeholder = if (selectedTab == 0) {
                tankobunString(R.string.sources_search_installed)
            } else {
                tankobunString(R.string.sources_search_extensions)
            },
            showSearchAction = false,
        )
    }
}

@Composable
internal fun SourceSettingsTabRow(
    selectedTab: Int,
    installedCount: Int,
    repositoryCount: Int,
    onSelectTab: (Int) -> Unit,
) {
    PrimaryScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 0.dp,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        listOf(
            tankobunString(R.string.sources_tab_installed) to installedCount,
            tankobunString(R.string.sources_tab_repository) to repositoryCount,
        ).forEachIndexed { index, (label, count) ->
            Tab(
                selected = selectedTab == index,
                onClick = { onSelectTab(index) },
                text = {
                    val tabTextColor = LocalContentColor.current
                    Text(
                        buildAnnotatedString {
                            append(label)
                            append(" ")
                            pushStyle(SpanStyle(color = tabTextColor.copy(alpha = 0.74f)))
                            append(count.toString())
                            pop()
                        },
                        style = LocalTankobunStyle.current.typography.sectionLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

private val SourceSettingsContentPadding = 18.dp
private const val SOURCE_SETTINGS_SEARCH_DEBOUNCE_MILLIS = 150L

@Composable
internal fun SourceLanguageGroupSection(
    language: String,
    sources: List<SourceDescriptor>,
    state: TankobunUiState,
    repositoryByPackage: Map<String, ExtensionIndexEntry>,
    onSourceEnabledChange: (SourceDescriptor, Boolean) -> Unit,
    onGroupEnabledChange: (Collection<SourceDescriptor>, Boolean) -> Unit,
    installingPackageName: String?,
    iconUrlFor: (ExtensionIndexEntry) -> String?,
    onInstall: (ExtensionIndexEntry) -> Unit,
    onUninstall: (String) -> Unit,
    onMigrate: (SourceDescriptor) -> Unit,
) {
    val activeCount = sources.count { source -> state.sourceActive(source) }
    TankobunPanel(
        modifier = Modifier.fillMaxWidth(),
        color = LocalTankobunStyle.current.colors.panel,
        contentColor = LocalTankobunStyle.current.colors.panelContent,
    ) {
        Column(Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        sourceLanguageDisplay(language),
                        style = LocalTankobunStyle.current.typography.sectionLabel,
                        color = LocalTankobunStyle.current.colors.accent,
                    )
                    Text(
                        tankobunString(R.string.sources_active_of_count, activeCount, sources.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { onGroupEnabledChange(sources, true) }) {
                    Text(tankobunString(R.string.sources_all_on))
                }
                TextButton(onClick = { onGroupEnabledChange(sources, false) }) {
                    Text(tankobunString(R.string.sources_all_off))
                }
            }
            sources.forEach { source ->
                SourceSettingsRow(
                    source = source,
                    active = state.sourceActive(source),
                    extension = repositoryByPackage[source.packageName],
                    iconUrl = repositoryByPackage[source.packageName]?.let(iconUrlFor),
                    installing = installingPackageName == source.packageName,
                    installEnabled = installingPackageName == null && state.extensionUpdateProgress == null,
                    onEnabledChange = { enabled -> onSourceEnabledChange(source, enabled) },
                    onInstall = onInstall,
                    onUninstall = onUninstall,
                    onMigrate = { onMigrate(source) },
                )
            }
        }
    }
}

@Composable
internal fun SourceSettingsRow(
    source: SourceDescriptor,
    active: Boolean,
    extension: ExtensionIndexEntry?,
    iconUrl: String?,
    installing: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onInstall: (ExtensionIndexEntry) -> Unit,
    onUninstall: (String) -> Unit,
    onReview: (() -> Unit)? = null,
    installEnabled: Boolean = true,
    onMigrate: (() -> Unit)? = null,
) {
    val displayName = source.name.extensionDisplayName()
    ExtensionRowLayout(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        identity = { modifier ->
            ExtensionRowIdentity(
                packageName = source.packageName, name = displayName, language = source.lang,
                iconUrl = iconUrl, metadata = sourceMetadata(source), modifier = modifier,
                reviewRequired = onReview != null,
            )
        },
    ) {
        val updateAvailable = extension?.let { entry ->
            source.versionCode?.let { installedVersion -> entry.versionCode > installedVersion } == true
        } == true
        if (extension != null && updateAvailable) {
            SourceSettingsIconActionButton(
                icon = TankobunIcons.Download,
                contentDescription = tankobunString(R.string.sources_update_cd, displayName),
                enabled = !installing && installEnabled,
                onClick = { onInstall(extension) },
            )
        }
        if (source.packageName.startsWith(com.tankobun.core.extensions.novel.LNREADER_PACKAGE_PREFIX)) {
            NovelSourceSettingsButton(source.packageName, displayName)
        } else if (onReview == null) {
            ApkSourceSettingsButton(source, displayName)
        }
        if (onMigrate != null && source.hasSystemCopy) {
            SourceMigrationButton(source, enabled = !installing && installEnabled, onMigrate = onMigrate)
        }
        SourceSettingsIconActionButton(
            icon = TankobunIcons.Delete,
            contentDescription = tankobunString(if (source.isPrivateExtension) R.string.sources_remove_private_cd else R.string.sources_uninstall_cd, displayName),
            onClick = { onUninstall(source.packageName) },
        )
        if (onReview != null) {
            OutlinedButton(onClick = onReview, shape = LocalTankobunStyle.current.themeShapes.control, contentPadding = PaddingValues(horizontal = 10.dp)) {
                Text(tankobunString(R.string.sources_trust_action), maxLines = 1)
            }
        } else {
            Switch(checked = active, onCheckedChange = onEnabledChange)
        }
    }
}

@Composable
internal fun SourceSettingsIconActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = LocalTankobunStyle.current.themeShapes.control
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(LocalTankobunStyle.current.sizes.iconAction)
            .clip(shape),
        shape = shape,
        contentPadding = PaddingValues(0.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
internal fun ExtensionRepositoryRow(
    extension: ExtensionIndexEntry,
    installedSources: List<SourceDescriptor>,
    iconUrl: String?,
    installing: Boolean,
    onInstall: () -> Unit,
    onUninstall: () -> Unit,
    installEnabled: Boolean = true,
) {
    val displayName = extension.name.extensionDisplayName()
    val installed = installedSources.isNotEmpty()
    val actionLabel = tankobunString(R.string.common_install)
    TankobunPanel(
        modifier = Modifier.fillMaxWidth(),
        color = LocalTankobunStyle.current.colors.panel,
        contentColor = LocalTankobunStyle.current.colors.panelContent,
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compact = maxWidth < 520.dp
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                ExtensionRowIdentity(
                    packageName = installedSources.firstOrNull()?.packageName,
                    name = displayName, language = extension.lang, iconUrl = iconUrl, modifier = Modifier.weight(1f),
                    metadata = listOfNotNull(
                        "v${extension.versionName}",
                        if (extension.lnReaderPlugin != null) tankobunString(R.string.source_novel_beta) else null,
                        if (extension.isNsfw) tankobunString(R.string.sources_nsfw) else null,
                        if (installed) tankobunString(R.string.sources_installed_sources_count, installedSources.size) else null,
                    ).joinToString(" / "),
                )
                if (!installed) {
                    Button(
                        enabled = !installing && installEnabled,
                        onClick = onInstall,
                        modifier = if (compact) Modifier.size(LocalTankobunStyle.current.sizes.iconAction) else Modifier,
                        shape = LocalTankobunStyle.current.themeShapes.control,
                        contentPadding = if (compact) PaddingValues(0.dp) else ButtonDefaults.ContentPadding,
                    ) {
                        if (installing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(
                                TankobunIcons.Download,
                                contentDescription = if (compact) actionLabel else null,
                                modifier = Modifier.size(18.dp),
                            )
                            if (!compact) {
                                Spacer(Modifier.width(6.dp))
                                Text(actionLabel)
                            }
                        }
                    }
                }
                if (installed) {
                    SourceSettingsIconActionButton(
                        icon = TankobunIcons.Delete,
                        contentDescription = tankobunString(if (installedSources.any { it.isPrivateExtension }) R.string.sources_remove_private_cd else R.string.sources_uninstall_cd, displayName),
                        onClick = onUninstall,
                    )
                }
            }
        }
    }
}

internal fun TankobunUiState.sourceActive(source: SourceDescriptor): Boolean =
    installedSources.any { it.sourceSettingsKey() == source.sourceSettingsKey() }

internal fun SourceDescriptor.sourceSettingsSearchText(
    extension: ExtensionIndexEntry?,
): String = buildList<String> {
    addAll(
        listOf(
            name,
            name.extensionDisplayName(),
            packageName,
            packageName.substringAfterLast('.'),
            lang,
            sourceLanguageLabel(lang),
        ),
    )
    extension?.let { entry ->
        add(entry.name)
        add(entry.name.extensionDisplayName())
        add(entry.packageName)
        entry.sources.forEach { source ->
            add(source.name)
            add(source.name.extensionDisplayName())
            source.lang?.let { language ->
                add(language)
                add(sourceLanguageLabel(language))
            }
        }
    }
}.sourceSettingsSearchText()

internal fun ExtensionIndexEntry.sourceSettingsSearchText(): String = buildList<String> {
    addAll(
        listOf(
            name,
            name.extensionDisplayName(),
            packageName,
            packageName.substringAfterLast('.'),
            lang,
            sourceLanguageLabel(lang),
        ),
    )
    add(versionName)
    sources.forEach { source ->
        add(source.name)
        add(source.name.extensionDisplayName())
        source.lang?.let { language ->
            add(language)
            add(sourceLanguageLabel(language))
        }
    }
}.sourceSettingsSearchText()

private fun Iterable<String>.sourceSettingsSearchText(): String =
    joinToString(separator = "\u0000") { value -> value.lowercase(Locale.ROOT) }

internal fun SourceDescriptor.matchesSourceSettingsQuery(
    query: String,
    extension: ExtensionIndexEntry?,
): Boolean = sourceSettingsSearchText(extension).contains(query.lowercase(Locale.ROOT))

internal fun ExtensionIndexEntry.matchesSourceSettingsQuery(query: String): Boolean =
    sourceSettingsSearchText().contains(query.lowercase(Locale.ROOT))

@Composable
internal fun sourceMetadata(source: SourceDescriptor): String =
    listOfNotNull(
        source.versionName?.let { "v$it" },
        if (source.contentKind == com.tankobun.core.model.ReadingContentKind.NOVEL) tankobunString(R.string.source_novel_beta) else null,
        if (source.isNsfw) tankobunString(R.string.sources_nsfw) else null,
        if (source.isPrivateExtension && !source.packageName.startsWith(com.tankobun.core.extensions.novel.LNREADER_PACKAGE_PREFIX)) tankobunString(R.string.sources_private_location) else null,
    ).joinToString(" / ")

@Composable
internal fun ExtensionIcon(
    packageName: String?,
    name: String,
    iconUrl: String?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val packageIcon = remember(packageName) {
        packageName
            ?.let { pkg ->
                runCatching {
                    com.tankobun.core.extensions.ExtensionPackageStore(context).icon(pkg)?.toImageBitmap()
                }.getOrNull()
            }
    }
    Box(
        modifier = modifier.clip(LocalTankobunStyle.current.themeShapes.control),
        contentAlignment = Alignment.Center,
    ) {
        when {
            packageIcon != null -> {
                Image(
                    bitmap = packageIcon,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            iconUrl != null -> {
                AsyncImage(
                    model = iconUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            else -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = LocalTankobunStyle.current.themeShapes.control,
                    color = LocalTankobunStyle.current.colors.accent.copy(alpha = 0.16f),
                    contentColor = LocalTankobunStyle.current.colors.accent,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            extensionInitials(name),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

internal fun Drawable.toImageBitmap(): ImageBitmap {
    val drawable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && this is AdaptiveIconDrawable) {
        foreground ?: this
    } else {
        this
    }
    val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 192
    val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 192
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    val visibleBounds = bitmap.visibleAlphaBounds()
    val trimmed = if (visibleBounds != null && visibleBounds.width() > 0 && visibleBounds.height() > 0) {
        Bitmap.createBitmap(bitmap, visibleBounds.left, visibleBounds.top, visibleBounds.width(), visibleBounds.height())
    } else {
        bitmap
    }
    return trimmed.asImageBitmap()
}

private fun Bitmap.visibleAlphaBounds(alphaThreshold: Int = 8): Rect? {
    val pixels = IntArray(width * height)
    getPixels(pixels, 0, width, 0, 0, width, height)
    var left = width
    var top = height
    var right = -1
    var bottom = -1
    for (y in 0 until height) {
        val rowOffset = y * width
        for (x in 0 until width) {
            val alpha = pixels[rowOffset + x] ushr 24
            if (alpha > alphaThreshold) {
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
        }
    }
    if (right < left || bottom < top) return null
    return Rect(left, top, right + 1, bottom + 1)
}

internal fun extensionInitials(name: String): String =
    name.extensionDisplayName()
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }

internal val TachiyomiNamePrefix = Regex("^\\s*tachiyomi\\s*:?\\s*", RegexOption.IGNORE_CASE)

internal fun String.extensionDisplayName(): String {
    val cleaned = replace(TachiyomiNamePrefix, "").trim()
    return cleaned.ifBlank { trim() }
}

internal fun requestExtensionInstall(
    context: Context,
    viewModel: MainViewModel,
    extension: ExtensionIndexEntry,
) {
    if (viewModel.requiresAndroidInstaller(extension.packageName) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
        viewModel.requireExtensionInstallPermission()
        context.startActivity(
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ),
        )
        return
    }
    viewModel.installExtension(extension)
}

internal fun requestExtensionUninstall(context: Context, packageName: String) {
    if (packageName.isBlank()) {
        Log.w("TankobunSources", "Extension uninstall requested with a blank package name")
        return
    }
    val intent = extensionUninstallIntent(packageName)
    runCatching {
        context.startActivity(intent)
    }.onFailure { error ->
        Log.w("TankobunSources", "Failed to launch extension uninstall for $packageName", error)
    }
}

internal fun downloadedExtensionInstallIntent(installRequest: ExtensionInstallRequest): Intent =
    Intent(Intent.ACTION_VIEW)
        .setDataAndType(Uri.parse(installRequest.apkUri), "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        .putExtra(Intent.EXTRA_RETURN_RESULT, true)

internal fun extensionUninstallIntent(packageName: String): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

internal fun sourceLanguageSortPriority(language: String): Int =
    when (language.normalizedSourceLanguage()) {
        "en" -> 0
        "all" -> 1
        else -> 2
    }

@Composable
internal fun cacheAgeLabel(syncedAtEpochMillis: Long): String {
    val ageMillis = (System.currentTimeMillis() - syncedAtEpochMillis).coerceAtLeast(0L)
    val minutes = ageMillis / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1 -> tankobunString(R.string.cache_just_now)
        hours < 1 -> tankobunString(R.string.cache_minutes_ago, minutes)
        days < 1 -> tankobunString(R.string.cache_hours_ago, hours)
        else -> tankobunString(R.string.cache_days_ago, days)
    }
}

internal fun String.normalizedSourceLanguage(): String =
    trim().lowercase().replace('_', '-')

internal fun sourceLanguageLabel(language: String): String =
    when (language.normalizedSourceLanguage()) {
        "all" -> "Multilingual"
        "af" -> "Afrikaans"
        "ar" -> "Arabic"
        "az" -> "Azerbaijani"
        "be" -> "Belarusian"
        "bg" -> "Bulgarian"
        "bn" -> "Bengali"
        "ca" -> "Catalan"
        "cs" -> "Czech"
        "da" -> "Danish"
        "de" -> "German"
        "el" -> "Greek"
        "en" -> "English"
        "eo" -> "Esperanto"
        "pt" -> "Portuguese"
        "pt-br" -> "Portuguese (BR)"
        "es" -> "Spanish"
        "eu" -> "Basque"
        "fa" -> "Persian"
        "fi" -> "Finnish"
        "fr" -> "French"
        "ga" -> "Irish"
        "gl" -> "Galician"
        "he" -> "Hebrew"
        "hi" -> "Hindi"
        "hr" -> "Croatian"
        "hu" -> "Hungarian"
        "id" -> "Indonesian"
        "it" -> "Italian"
        "ja" -> "Japanese"
        "ka" -> "Georgian"
        "kk" -> "Kazakh"
        "ko" -> "Korean"
        "la" -> "Latin"
        "lt" -> "Lithuanian"
        "ms" -> "Malay"
        "mn" -> "Mongolian"
        "my" -> "Burmese"
        "ne" -> "Nepali"
        "nl" -> "Dutch"
        "no" -> "Norwegian"
        "pl" -> "Polish"
        "ro" -> "Romanian"
        "ru" -> "Russian"
        "sr" -> "Serbian"
        "sv" -> "Swedish"
        "ta" -> "Tamil"
        "te" -> "Telugu"
        "th" -> "Thai"
        "tr" -> "Turkish"
        "uk" -> "Ukrainian"
        "ur" -> "Urdu"
        "vi" -> "Vietnamese"
        "zh" -> "Chinese"
        "zh-hans" -> "Chinese (Simplified)"
        "zh-hant" -> "Chinese (Traditional)"
        else -> language.uppercase()
    }

private fun sourceLanguageLabelRes(language: String): Int? =
    when (language.normalizedSourceLanguage()) {
        "all" -> R.string.language_all
        "af" -> R.string.language_af
        "ar" -> R.string.language_ar
        "az" -> R.string.language_az
        "be" -> R.string.language_be
        "bg" -> R.string.language_bg
        "bn" -> R.string.language_bn
        "ca" -> R.string.language_ca
        "cs" -> R.string.language_cs
        "da" -> R.string.language_da
        "de" -> R.string.language_de
        "el" -> R.string.language_el
        "en" -> R.string.language_en
        "eo" -> R.string.language_eo
        "pt" -> R.string.language_pt
        "pt-br" -> R.string.language_pt_br
        "es" -> R.string.language_es
        "eu" -> R.string.language_eu
        "fa" -> R.string.language_fa
        "fi" -> R.string.language_fi
        "fr" -> R.string.language_fr
        "ga" -> R.string.language_ga
        "gl" -> R.string.language_gl
        "he" -> R.string.language_he
        "hi" -> R.string.language_hi
        "hr" -> R.string.language_hr
        "hu" -> R.string.language_hu
        "id" -> R.string.language_id
        "it" -> R.string.language_it
        "ja" -> R.string.language_ja
        "ka" -> R.string.language_ka
        "kk" -> R.string.language_kk
        "ko" -> R.string.language_ko
        "la" -> R.string.language_la
        "lt" -> R.string.language_lt
        "ms" -> R.string.language_ms
        "mn" -> R.string.language_mn
        "my" -> R.string.language_my
        "ne" -> R.string.language_ne
        "nl" -> R.string.language_nl
        "no" -> R.string.language_no
        "pl" -> R.string.language_pl
        "ro" -> R.string.language_ro
        "ru" -> R.string.language_ru
        "sr" -> R.string.language_sr
        "sv" -> R.string.language_sv
        "ta" -> R.string.language_ta
        "te" -> R.string.language_te
        "th" -> R.string.language_th
        "tr" -> R.string.language_tr
        "uk" -> R.string.language_uk
        "ur" -> R.string.language_ur
        "vi" -> R.string.language_vi
        "zh" -> R.string.language_zh
        "zh-hans" -> R.string.language_zh_hans
        "zh-hant" -> R.string.language_zh_hant
        else -> null
    }

@Composable
internal fun sourceLanguageLocalizedLabel(language: String): String =
    sourceLanguageLabelRes(language)?.let { tankobunString(it) } ?: language.uppercase()

@Composable
internal fun sourceLanguageDisplay(language: String): String =
    sourceLanguageFlag(language)?.let { flag -> "$flag ${sourceLanguageLocalizedLabel(language)}" }
        ?: sourceLanguageLocalizedLabel(language)

internal fun sourceLanguageFlag(language: String): String? {
    val normalized = language.normalizedSourceLanguage()
    if (normalized == UNIVERSAL_SOURCE_LANGUAGE) {
        return String(Character.toChars(0x1F310))
    }
    val region = normalized.substringAfter('-', "")
        .takeIf { it.length == 2 && it.all { char -> char in 'a'..'z' } }
    val countryCode = region ?: when (normalized.substringBefore('-')) {
        "af" -> "za"
        "ar" -> "sa"
        "az" -> "az"
        "be" -> "by"
        "bn" -> "bd"
        "bg" -> "bg"
        "ca" -> "es"
        "cs" -> "cz"
        "da" -> "dk"
        "de" -> "de"
        "el" -> "gr"
        "en" -> "gb"
        "es" -> "es"
        "eu" -> "es"
        "fa" -> "ir"
        "fi" -> "fi"
        "fr" -> "fr"
        "ga" -> "ie"
        "gl" -> "es"
        "he" -> "il"
        "hi" -> "in"
        "hr" -> "hr"
        "hu" -> "hu"
        "id" -> "id"
        "it" -> "it"
        "ja" -> "jp"
        "ka" -> "ge"
        "kk" -> "kz"
        "ko" -> "kr"
        "la" -> "va"
        "lt" -> "lt"
        "ms" -> "my"
        "mn" -> "mn"
        "my" -> "mm"
        "ne" -> "np"
        "nl" -> "nl"
        "no" -> "no"
        "pl" -> "pl"
        "pt" -> "pt"
        "ro" -> "ro"
        "ru" -> "ru"
        "sr" -> "rs"
        "sv" -> "se"
        "ta" -> "in"
        "te" -> "in"
        "th" -> "th"
        "tr" -> "tr"
        "uk" -> "ua"
        "ur" -> "pk"
        "vi" -> "vn"
        "zh" -> "cn"
        else -> null
    }
    return countryCode?.let(::countryFlagEmoji)
}

internal fun countryFlagEmoji(countryCode: String): String? {
    val normalized = countryCode.uppercase()
        .takeIf { it.length == 2 && it.all { char -> char in 'A'..'Z' } }
        ?: return null
    val codePoints = normalized.map { char -> 0x1F1E6 + (char - 'A') }.toIntArray()
    return String(codePoints, 0, codePoints.size)
}
