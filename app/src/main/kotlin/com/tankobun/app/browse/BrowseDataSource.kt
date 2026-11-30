package com.tankobun.app.browse

import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import com.tankobun.app.AppContainer
import com.tankobun.app.logic.BROWSE_RESULTS_PAGE_SIZE
import com.tankobun.app.logic.BROWSE_SORT_SEARCH_MATCH
import com.tankobun.app.logic.cachedBrowsePageFromMedia
import com.tankobun.app.logic.effectiveBrowseSort
import com.tankobun.app.logic.hasBrowseFilters
import com.tankobun.app.state.TankobunUiState
import com.tankobun.core.database.CatalogPageEntity
import com.tankobun.core.database.AnilistSearchResultEntity
import com.tankobun.core.database.toEntity
import com.tankobun.core.database.toModel
import com.tankobun.core.model.AnilistMedia
import com.tankobun.core.model.AnilistMediaPage
import com.tankobun.core.model.AnilistTitleLanguage
import com.tankobun.core.model.CachePolicy
import com.tankobun.core.model.withTitleLanguage

internal class BrowseDataSource(
    private val container: AppContainer,
    private val cachePolicy: CachePolicy,
    private val titleLanguage: () -> AnilistTitleLanguage,
) {
    suspend fun cachedAnilistBrowseMedia(
        cacheKey: String,
        fetch: suspend () -> List<AnilistMedia>,
    ): List<AnilistMedia> {
        val now = System.currentTimeMillis()
        val cachedRows = container.database.searchResultDao().cachedSearchRows(cacheKey)
        val cachedIsFresh = cachedRows.isNotEmpty() &&
            cachedRows.all { now - it.fetchedAtEpochMillis <= cachePolicy.anilistSearchTtlMillis }
        if (cachedIsFresh) {
            return cachedBrowseMedia(cacheKey)
        }
        val results = fetch().map { it.withTitleLanguage(titleLanguage()) }
        cacheBrowseMedia(cacheKey, results, now)
        return results
    }

    suspend fun browseCacheFresh(cacheKey: String, ttlMillis: Long): Boolean {
        val now = System.currentTimeMillis()
        val cachedRows = container.database.searchResultDao().cachedSearchRows(cacheKey)
        return cachedRows.isNotEmpty() &&
            cachedRows.all { now - it.fetchedAtEpochMillis <= ttlMillis }
    }

    suspend fun refreshAnilistBrowseMedia(
        cacheKey: String,
        fetch: suspend () -> List<AnilistMedia>,
    ): List<AnilistMedia> {
        val now = System.currentTimeMillis()
        val results = fetch().map { it.withTitleLanguage(titleLanguage()) }
        cacheBrowseMedia(cacheKey, results, now)
        return results
    }

    suspend fun cachedAnilistBrowseMediaPage(
        cacheKey: String,
        ttlMillis: Long = cachePolicy.anilistSearchTtlMillis,
        forceRefresh: Boolean = false,
        fetch: suspend () -> AnilistMediaPage,
    ): AnilistMediaPage {
        val now = System.currentTimeMillis()
        val cachedRows = container.database.searchResultDao().cachedSearchRows(cacheKey)
        val metadata = container.database.catalogDao().page(cacheKey)
        val cachedIsFresh = metadata != null && now - metadata.fetchedAtEpochMillis <= ttlMillis &&
            (cachedRows.isNotEmpty() || !metadata.hasNextPage)
        if (!forceRefresh && cachedIsFresh) {
            val cached = cachedBrowseMedia(cacheKey)
            if (cached.size == cachedRows.size) return AnilistMediaPage(cached, 1, metadata.hasNextPage)
        }
        val page = runCatching {
            fetch()
        }.getOrElse { error ->
            if (error is CancellationException) throw error
            if (cachedRows.isNotEmpty()) {
                return AnilistMediaPage(cachedBrowseMedia(cacheKey), 1, metadata?.hasNextPage ?: false)
            }
            throw error
        }
        cacheBrowseMedia(cacheKey, page.media)
        container.database.catalogDao().upsertPage(CatalogPageEntity(cacheKey, page.hasNextPage, now))
        return page
    }

    suspend fun fetchBrowseResultsPage(snapshot: TankobunUiState, page: Int): AnilistMediaPage {
        val query = snapshot.searchQuery.trim()
        val staffName = snapshot.browseStaffName?.trim().orEmpty()
        val accessToken = container.tokenStore.accessToken()
        val filters = snapshot.catalogTaxonomy.plan(snapshot.browseGenres, snapshot.browseTags)
        // Without the MangaBaka beta, AniList answers every search, as before: staff results ignore
        // filters and filters AniList does not know are dropped instead of leaving no catalog.
        val mangaBakaEnabled = container.settingsStore.betaMangaBakaEnabled()
        val hasStaffFilters = mangaBakaEnabled && staffName.isNotBlank() && (snapshot.browseGenres.isNotEmpty() || snapshot.browseTags.isNotEmpty() ||
            snapshot.browseSelection.isActive)
        val primary: (suspend () -> AnilistMediaPage)? = if ((!filters.canQueryAniList && mangaBakaEnabled) || hasStaffFilters) null else { { when {
            staffName.isNotBlank() -> container.anilistRepository.staffMangaPage(
                staffName = staffName,
                sort = snapshot.effectiveBrowseSort(),
                page = page,
                perPage = BROWSE_RESULTS_PAGE_SIZE,
                accessToken = accessToken,
            ).withoutNsfwIfNeeded(snapshot.showNsfwContent)
            !snapshot.hasBrowseFilters() && snapshot.browseSort == BROWSE_SORT_SEARCH_MATCH -> {
                container.anilistRepository.searchMangaPage(
                    query = query,
                    page = page,
                    perPage = BROWSE_RESULTS_PAGE_SIZE,
                    accessToken = accessToken,
                    includeAdult = snapshot.showNsfwContent,
                )
            }
            else -> container.anilistRepository.browseMangaPage(
                search = query.takeIf { it.isNotBlank() },
                genres = filters.anilistGenres,
                tags = filters.anilistTags,
                selection = snapshot.browseSelection,
                sort = snapshot.effectiveBrowseSort(),
                page = page,
                perPage = BROWSE_RESULTS_PAGE_SIZE,
                accessToken = accessToken,
                includeAdult = snapshot.showNsfwContent,
            )
        } } }
        return container.catalog.search(requestedMode = snapshot.catalogMode, primary = primary, secondary = {
            val mbTaxonomyKnown = snapshot.catalogTaxonomy.tags.any { it.mangaBakaId != null }
            if (!filters.canQueryMangaBaka && mbTaxonomyKnown) return@search AnilistMediaPage(emptyList(), page, false)
            container.mangaBakaRepository.search(query = query, page = page, limit = BROWSE_RESULTS_PAGE_SIZE,
                includeAdult = snapshot.showNsfwContent, staff = staffName,
                tagIds = filters.mangaBakaTagIds, selection = snapshot.browseSelection,
                oneShotTagId = snapshot.catalogTaxonomy.resolve("One Shot")?.mangaBakaId,
                genres = if (mbTaxonomyKnown) emptySet() else snapshot.browseGenres.map(snapshot.catalogTaxonomy::label).toSet(),
                tags = if (mbTaxonomyKnown) emptySet() else snapshot.browseTags.map(snapshot.catalogTaxonomy::label).toSet(),
                sort = when (snapshot.effectiveBrowseSort()) {
                    "POPULARITY_DESC" -> "popularity_asc"; "SCORE_DESC" -> "score_desc"; "START_DATE_DESC" -> "published_start_date_desc"
                    "TRENDING_DESC" -> "trending_7d"; "ID_DESC" -> "latest"; else -> "relevance_desc"
                },
            )
        }, page = page).withTitleLanguage(snapshot.anilistTitleLanguage)
    }

    suspend fun cacheBrowseMedia(cacheKey: String, media: List<AnilistMedia>) {
        cacheBrowseMedia(cacheKey, media, System.currentTimeMillis())
    }

    suspend fun cachedBrowseMedia(cacheKey: String): List<AnilistMedia> =
        container.database.searchResultDao()
            .cachedSearchMedia(cacheKey)
            .map { it.toModel(titleLanguage()) }

    private suspend fun cacheBrowseMedia(cacheKey: String, media: List<AnilistMedia>, now: Long) = container.database.withTransaction {
        container.database.mediaDao().upsertMedia(media.map { it.toEntity(now) })
        container.database.searchResultDao().deleteForQuery(cacheKey)
        container.database.searchResultDao().upsertResults(
            media.mapIndexed { index, item ->
                AnilistSearchResultEntity(
                    query = cacheKey,
                    mediaId = item.id,
                    orderIndex = index,
                    fetchedAtEpochMillis = now,
                )
            },
        )
    }
}

private fun AnilistMediaPage.withoutNsfwIfNeeded(showNsfwContent: Boolean): AnilistMediaPage =
    if (showNsfwContent) this else copy(media = media.filter { !it.isAdult })
