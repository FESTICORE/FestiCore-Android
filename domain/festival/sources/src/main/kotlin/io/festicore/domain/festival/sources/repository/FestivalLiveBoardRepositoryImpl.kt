package io.festicore.domain.festival.sources.repository

import io.festicore.domain.festival.entity.FestivalLiveBoardSnapshot
import io.festicore.domain.festival.entity.FestivalOfficialNews
import io.festicore.domain.festival.entity.FestivalPackDocument
import io.festicore.domain.festival.liveboard.FestivalLiveBoardRepository
import io.festicore.domain.festival.sources.model.mapper.mapLiveBoardErrors
import io.festicore.domain.festival.sources.model.mapper.toDomain
import io.festicore.domain.festival.sources.service.FestivalCatalogService
import io.festicore.domain.festival.sources.service.FestivalLiveBoardService
import io.festicore.domain.festival.sources.service.FestivalOfficialNewsService
import io.festicore.domain.festival.sources.widget.FestivalWidgetRepository
import io.festicore.domain.festival.sources.widget.widgetAttempt

/** DTO를 엔티티로 바꾸고 오류를 [io.festicore.domain.festival.entity.FestivalLiveBoardError]로 바꾼다. */
internal class FestivalLiveBoardRepositoryImpl(
    private val liveBoardService: FestivalLiveBoardService,
    private val officialNewsService: FestivalOfficialNewsService,
    private val catalogService: FestivalCatalogService,
    private val widget: FestivalWidgetRepository? = null,
    private val blocks: FlagBlockStore? = null,
) : FestivalLiveBoardRepository {
    override suspend fun liveBoard(festivalId: String): FestivalLiveBoardSnapshot = mapLiveBoardErrors {
        val request = widgetAttempt { widget?.capture(festivalId) }.value
        val fetch = liveBoardService.refresh(festivalId)
        fetch.board.toDomain(fetch.flags, catalogService::imageUrl, fetch.receivedAt).withoutBlocked(refresh = true).also { board ->
            if (request != null) widgetAttempt { widget?.board(request, board) }
        }
    }

    override suspend fun cachedLiveBoard(festivalId: String): FestivalLiveBoardSnapshot? = mapLiveBoardErrors {
        liveBoardService.cachedFetch(festivalId)?.let { fetch ->
            fetch.board.toDomain(fetch.flags, catalogService::imageUrl, fetch.receivedAt).withoutBlocked(refresh = false)
        }
    }

    override suspend fun knownBlockedFlagIds(): Set<String> = blocks?.flagIds(refresh = false).orEmpty()

    override suspend fun knownBlockedCrewIds(): Set<String> = blocks?.knownCrewIds().orEmpty()

    private suspend fun FestivalLiveBoardSnapshot.withoutBlocked(refresh: Boolean): FestivalLiveBoardSnapshot {
        val blockedFlags = blocks?.flagIds(refresh).orEmpty()
        val blockedCrew = blocks?.knownCrewIds().orEmpty()
        return hidingBlockedFlags(blockedFlags).let { board ->
            if (blockedCrew.isEmpty()) board else board.copy(crew = board.crew?.hidingBlockedMembers(blockedCrew))
        }
    }

    override suspend fun officialNews(festivalId: String): FestivalOfficialNews = mapLiveBoardErrors {
        officialNewsService.officialNews(festivalId).toDomain()
    }

    override suspend fun festivalDetail(festivalId: String): FestivalPackDocument = mapLiveBoardErrors {
        catalogService.festivalDetail(festivalId).toDomain()
    }
}
