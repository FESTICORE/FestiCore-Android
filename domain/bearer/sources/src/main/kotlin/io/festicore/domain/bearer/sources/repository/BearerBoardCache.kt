package io.festicore.domain.bearer.sources.repository

import io.festicore.core.network.FestiCoreJson
import io.festicore.domain.bearer.sources.model.dto.BearerBoardDataDto
import io.festicore.domain.bearer.sources.model.dto.BearerFlagStatusDto
import io.festicore.domain.bearer.sources.model.dto.BearerLastPlaceDto
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * 깃발별 마지막 기수 보드 응답(상태 대기열처럼 `filesDir` 파일). 오프라인에서 처음 열 때만 읽는다.
 * 계정마다 구분하고, 로그아웃 · 계정 전환 · 깃발 삭제 때 지운다. 읽기 · 쓰기 실패는 저장본 없음과 같다.
 */
internal class BearerBoardCache(
    private val directory: File,
    private val currentUserId: () -> String?,
    private val clock: Clock = Clock.systemUTC(),
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    @Serializable
    private data class Entry(
        val ownerUserId: String,
        val savedAt: Long,
        val board: BearerBoardDataDto,
    )

    data class Saved(
        val board: BearerBoardDataDto,
        val savedAt: Instant,
    )

    /** 쓰기 · 지우기를 한 줄로 세운다. 늦게 온 응답이 지운 파일을 되살리지 않게 한다. */
    private val mutex = Mutex()

    /** 지운 깃발. 삭제 전에 시작한 조회가 늦게 끝나도 다시 만들지 않는다. 깃발 ID는 다시 쓰이지 않는다. */
    private val removed = mutableSetOf<String>()

    /** 요청을 시작할 때의 사용자. [save]에 그대로 넘긴다. */
    fun requester(): String? = currentUserId()

    /** [ownerUserId]가 지금도 로그인한 사용자일 때만 남긴다. */
    suspend fun save(
        flagId: String,
        ownerUserId: String?,
        board: BearerBoardDataDto,
    ) {
        if (ownerUserId == null) return
        locked {
            if (ownerUserId == currentUserId() && flagId !in removed) write(flagId, Entry(ownerUserId, clock.millis(), board))
        }
    }

    /** 보낸 상태가 반영되면 저장본도 그 상태로 바꾼다. 내렸으면 직전 위치를 마지막 위치로 남긴다. */
    suspend fun updateStatus(flagId: String, status: BearerFlagStatusDto) {
        locked {
            val entry = read(flagId)?.takeIf { it.ownerUserId == currentUserId() } ?: return@locked
            val old = entry.board.status
            val isEnded = status.status == ENDED
            val lastPlace = if (isEnded && old.status != ENDED) BearerLastPlaceDto(old.zoneId, old.zoneLabel) else null
            // 내린 상태에서 다시 올라갔으면 오늘의 다시 시작을 쓴 것이다.
            val restarted = old.status == ENDED && !isEnded
            val board =
                entry.board.copy(
                    status = status,
                    lastPlace = lastPlace ?: entry.board.lastPlace.takeIf { isEnded },
                    restartUsedToday = if (restarted) true else entry.board.restartUsedToday,
                )
            write(flagId, entry.copy(savedAt = clock.millis(), board = board))
        }
    }

    /** 오늘(서울) 이 계정이 저장한 것만 돌려준다. 날이 바뀐 상태는 지금 상태가 아니다. */
    suspend fun load(flagId: String): Saved? = withContext(io) {
        val entry = read(flagId) ?: return@withContext null
        val savedAt = Instant.ofEpochMilli(entry.savedAt)
        val isToday = savedAt.atZone(SEOUL).toLocalDate() == clock.instant().atZone(SEOUL).toLocalDate()
        if (entry.ownerUserId == currentUserId() && isToday) Saved(entry.board, savedAt) else null
    }

    suspend fun remove(flagId: String) {
        locked {
            removed += flagId
            file(flagId).delete()
        }
    }

    /** 로그인한 계정에서 벗어나면(로그아웃 · 전환) 모두 지우고, 로그인하면 다른 계정의 파일을 지운다. */
    suspend fun clearOnUserChange(userIds: Flow<String?>) {
        var previous: String? = null
        userIds.collect { userId ->
            if (previous != null && previous != userId) locked { directory.deleteRecursively() }
            // 앱이 꺼진 사이 계정이 바뀌면 이전 값이 없어 로그인 때 소유자를 본다.
            if (userId != null) {
                locked {
                    directory.listFiles().orEmpty().filter { decode(it)?.ownerUserId != userId }.forEach { it.delete() }
                }
            }
            previous = userId
        }
    }

    private suspend fun locked(block: () -> Unit) {
        mutex.withLock { withContext(io) { runCatching { block() } } }
    }

    private fun write(flagId: String, entry: Entry) {
        directory.mkdirs()
        file(flagId).writeText(FestiCoreJson.encodeToString(Entry.serializer(), entry))
    }

    private fun read(flagId: String): Entry? = decode(file(flagId))

    private fun decode(file: File): Entry? = runCatching { FestiCoreJson.decodeFromString(Entry.serializer(), file.readText()) }.getOrNull()

    // 경로 문자가 섞인 ID가 디렉터리를 벗어나지 않게 한다.
    private fun file(flagId: String) = File(directory, flagId.filter { it.isLetterOrDigit() || it == '_' || it == '-' } + ".json")

    companion object {
        const val DIRECTORY = "bearer/boards"
        private const val ENDED = "ended"
        private val SEOUL: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
