package io.festicore.feature.bearer.profile

import androidx.lifecycle.ViewModel
import io.festicore.domain.bearer.bearer.BearerUseCase
import io.festicore.domain.bearer.entity.BearerBoard
import io.festicore.domain.bearer.entity.BearerError
import io.festicore.domain.bearer.entity.BearerFestival
import io.festicore.domain.bearer.entity.BearerFlagFestival
import io.festicore.domain.bearer.entity.BearerFlagProfile
import io.festicore.domain.bearer.entity.BearerFlagTag
import io.festicore.domain.bearer.entity.BearerOwnedFlag
import io.festicore.domain.bearer.entity.BearerPhotoUploadEvent
import io.festicore.domain.bearer.entity.BearerProfileChange
import io.festicore.domain.festival.catalog.FestivalCatalogUseCase
import io.festicore.domain.festival.receivedpack.FestivalReceivedPackUseCase
import io.festicore.feature.bearer.register.BearerRegisterViewModel
import io.festicore.feature.bearer.register.loadBearerFestivalOptions
import io.festicore.service.analytics.event.AnalyticsButton
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.service.analytics.usecase.action
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/**
 * iOS `BearerProfileFeature`(Figma S10 A~F 깃발 프로필). 프로필을 고치고 사진을 올리고 공동 기수를 초대한다.
 * 읽기 · 사진 업로드 · 저장 · 초대는 각각 하나만 돈다(iOS `cancelInFlight`). 뒤로 가면 업로드를 취소한다.
 *
 * @param profile 코드 등록 응답의 프로필. 없으면 서버에서 읽는다.
 */
class BearerProfileViewModel(
    festivalId: String,
    flagId: String,
    profile: BearerFlagProfile?,
    isNewBearer: Boolean,
    private val bearerUseCase: BearerUseCase,
    private val catalogUseCase: FestivalCatalogUseCase,
    isEditMode: Boolean = false,
    private val analyticsUseCase: AnalyticsUseCase = PreviewAnalyticsUseCase,
    private val receivedPackUseCase: FestivalReceivedPackUseCase? = null,
) : ViewModel(),
    OrbitContainerHost<BearerProfileState, BearerProfileState, BearerProfileSideEffect> {
    override val container =
        orbitContainer<BearerProfileState, BearerProfileSideEffect>(
            BearerProfileState.initial(
                festivalId = festivalId,
                flagId = flagId,
                profile = profile,
                isNewBearer = isNewBearer,
                isEditMode = isEditMode,
            ),
        )

    private val loadJob = AtomicReference<Job?>(null)
    private val uploadJob = AtomicReference<Job?>(null)
    private val saveJob = AtomicReference<Job?>(null)
    private val inviteJob = AtomicReference<Job?>(null)
    private val deleteJob = AtomicReference<Job?>(null)

    // MARK: - View

    fun onAppear() = intent {
        reduce { state.copy(loadFailed = false) }
        load()
    }

    fun onRetryTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Retry, AnalyticsScreen.BearerProfile)
        onAppear()
    }

    fun onNameChanged(text: String) = intent {
        reduce { state.copy(name = prefix(text, BearerProfileState.NAME_MAX), nameError = null, saveError = null) }
    }

    fun onBioChanged(text: String) = intent {
        reduce { state.copy(bio = prefix(text, BearerProfileState.BIO_LIMIT)) }
    }

    fun onTagTapped(tag: BearerFlagTag) = intent {
        analyticsUseCase.action(AnalyticsButton.SelectTag, AnalyticsScreen.BearerProfile)
        val tags = state.tags
        when {
            tag in tags -> reduce { state.copy(tags = tags - tag) }
            tags.size < BearerProfileState.TAG_LIMIT -> reduce { state.copy(tags = tags + tag) }
        }
    }

    fun onZoneTapped(zoneId: String) = intent {
        analyticsUseCase.action(AnalyticsButton.SelectZone, AnalyticsScreen.BearerProfile)
        reduce { state.copy(homeZoneId = if (state.homeZoneId == zoneId) null else zoneId) }
    }

    fun onPlanVisibleChanged(isVisible: Boolean) = intent {
        analyticsUseCase.action(AnalyticsButton.ChangePreference, AnalyticsScreen.BearerProfile)
        reduce { state.copy(planVisible = isVisible) }
    }

    fun onPlanTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.OpenPlan, AnalyticsScreen.BearerProfile)
        if (state.isSaving) return@intent
        postSideEffect(BearerProfileSideEffect.PlanRequested(festivalId = state.festivalId))
    }

    /** 오늘 계획 고르기에서 고른 공연(시작 순) */
    fun onPlanChanged(setIds: List<String>) = intent {
        reduce { state.copy(plan = setIds, isPlanEdited = true) }
    }

    fun onPhotoPicked(data: ByteArray) = intent {
        analyticsUseCase.action(AnalyticsButton.Add, AnalyticsScreen.BearerProfile)
        if (state.isSaving) return@intent
        reduce { state.copy(photoUpload = BearerPhotoUpload.Uploading(data = data, progress = 0.0)) }
        uploadPhoto(data)
    }

    /** 고른 사진을 기기에서 읽지 못했다(URI 열기 · 읽기 실패). 저장 중이면 무시한다. Android 추가(iOS는 조용히 넘어감 `BPV:41`). */
    fun onPhotoLoadFailed() = intent {
        if (state.isSaving) return@intent
        uploadJob.getAndSet(null)?.cancel()
        reduce { state.copy(photoUpload = BearerPhotoUpload.Failed(photoMessage(BearerError.Unavailable()))) }
    }

    fun onPhotoCancelTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.CancelPhoto, AnalyticsScreen.BearerProfile)
        if (!state.isUploadingPhoto) return@intent
        uploadJob.getAndSet(null)?.cancel()
        reduce { state.copy(photoUpload = BearerPhotoUpload.Idle) }
    }

    fun onInviteTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Invite, AnalyticsScreen.BearerProfile)
        if (state.isInviting || state.isSaving) return@intent
        reduce { state.copy(isInviting = true) }
        invite()
    }

    fun onSaveTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Save, AnalyticsScreen.BearerProfile)
        if (!state.canSave || state.isDeletePending) return@intent
        reduce { state.copy(isSaving = true, saveError = null) }
        save(state.change)
    }

    fun onDoneTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Finish, AnalyticsScreen.BearerProfile)
        postSideEffect(BearerProfileSideEffect.Finished(flagId = state.flagId))
    }

    fun onBackTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Back, AnalyticsScreen.BearerProfile)
        uploadJob.getAndSet(null)?.cancel()
        postSideEffect(BearerProfileSideEffect.CloseRequested)
    }

    /** 마이 편집 맨 아래 '깃발 삭제하기'. 원래 기수만 확인 팝업을 연다(깃발 상세 `onDeleteFlagTapped`와 같다). */
    fun onDeleteFlagTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Delete, AnalyticsScreen.BearerProfile)
        if (!state.canDeleteFlag || state.isDeletePending || state.isSaving) return@intent
        reduce { state.copy(alert = BearerProfileAlert.ConfirmDeleteFlag) }
    }

    fun onDeleteFlagConfirmed() = intent {
        analyticsUseCase.action(AnalyticsButton.Confirm, AnalyticsScreen.BearerProfile)
        if (state.alert != BearerProfileAlert.ConfirmDeleteFlag || state.isDeletePending) return@intent
        reduce { state.copy(alert = null, isDeletePending = true) }
        deleteFlag()
    }

    /** "+ 페스티벌 추가". 예매함(받은 팩)의 페스티벌 중 아직 참여하지 않은 곳을 보인다. */
    fun onAddFestivalTapped() = intent {
        analyticsUseCase.action(AnalyticsButton.Add, AnalyticsScreen.BearerProfile)
        if (!state.isOwner || state.addSheet != null) return@intent
        reduce { state.copy(addSheet = BearerAddFestivalSheet()) }
        val joined = state.festivals.map { it.festivalId }.toSet()
        val options =
            receivedPackUseCase?.let { packs ->
                val today = LocalDate.now().toString()
                val received = loadBearerFestivalOptions(packs, catalogUseCase, today).options.received
                val ended = endedFestivalIds(today)
                received.filterNot { it.id in joined || it.id in ended }
            }.orEmpty()
        if (state.addSheet == null) return@intent
        reduce { state.copy(addSheet = state.addSheet?.copy(options = options)) }
    }

    /** 저장한 페스티벌 목록으로 본 끝난 페스티벌. 목록에 없으면 끝난 것으로 보지 않는다. */
    private suspend fun endedFestivalIds(today: String): Set<String> = try {
        catalogUseCase.cachedFestivals()
            .filter { item -> (item.lastDate ?: item.firstDate)?.take(DATE_LENGTH)?.let { it < today } == true }
            .map { it.id }
            .toSet()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        emptySet()
    }

    fun onAddOptionTapped(festivalId: String) = intent {
        val sheet = state.addSheet ?: return@intent
        if (sheet.isSaving) return@intent
        val selected = if (festivalId in sheet.selectedIds) sheet.selectedIds - festivalId else sheet.selectedIds + festivalId
        reduce { state.copy(addSheet = sheet.copy(selectedIds = selected.take(ADD_LIMIT), errorMessage = null)) }
    }

    fun onAddSheetDismissed() = intent {
        // 저장 결과(실패 안내)를 잃지 않게 저장 중에는 닫지 않는다.
        if (state.addSheet?.isSaving == true) return@intent
        analyticsUseCase.action(AnalyticsButton.Cancel, AnalyticsScreen.BearerProfile)
        reduce { state.copy(addSheet = null) }
    }

    fun onAddConfirmed() = intent {
        analyticsUseCase.action(AnalyticsButton.Confirm, AnalyticsScreen.BearerProfile)
        val sheet = state.addSheet ?: return@intent
        if (sheet.isSaving || sheet.selectedIds.isEmpty()) return@intent
        val pending =
            state.pendingAdd?.takeIf { it.festivalIds == sheet.selectedIds }
                ?: BearerPendingAdd(sheet.selectedIds, bearerUseCase.makeFestivalsKey())
        reduce { state.copy(addSheet = sheet.copy(isSaving = true, errorMessage = null), pendingAdd = pending) }
        try {
            val festivals =
                bearerUseCase.addFestivals(
                    flagId = state.flagId,
                    festivalIds = pending.festivalIds,
                    idempotencyKey = pending.idempotencyKey,
                )
            reduce { state.copy(addSheet = null, festivals = festivals, pendingAdd = null) }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            val name = (error as? BearerError.FestivalRejected)?.let { rejected ->
                state.addSheet?.options?.firstOrNull { it.id == rejected.festivalId }?.name
            }
            val reason = (error as? BearerError.FestivalRejected)?.reason ?: error
            reduce {
                state.copy(
                    addSheet =
                        state.addSheet?.copy(
                            isSaving = false,
                            errorMessage = listOfNotNull(name, festivalMessage(reason)).joinToString(": "),
                        ),
                    // 응답을 못 받았을 때만 같은 키를 남긴다.
                    pendingAdd = if (error is BearerError.Offline) state.pendingAdd else null,
                )
            }
        }
    }

    /** 참여 페스티벌 칩. 원래 기수이고 둘 이상일 때만 빼기를 묻는다. */
    fun onFestivalChipTapped(festivalId: String) = intent {
        if (!state.isOwner || state.festivals.size < 2 || state.isRemovingFestival) return@intent
        val festival = state.festivals.firstOrNull { it.festivalId == festivalId } ?: return@intent
        reduce { state.copy(alert = BearerProfileAlert.ConfirmRemoveFestival(festival)) }
    }

    fun onRemoveFestivalConfirmed() = intent {
        analyticsUseCase.action(AnalyticsButton.Delete, AnalyticsScreen.BearerProfile)
        val festival = (state.alert as? BearerProfileAlert.ConfirmRemoveFestival)?.festival ?: return@intent
        reduce { state.copy(alert = null, isRemovingFestival = true) }
        try {
            bearerUseCase.removeFestival(flagId = state.flagId, festivalId = festival.festivalId)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            reduce {
                state.copy(isRemovingFestival = false, alert = BearerProfileAlert.FestivalChangeFailed(festivalMessage(error)))
            }
            return@intent
        }
        reduce { state.copy(isRemovingFestival = false, festivals = state.festivals - festival) }
        // 지금 보는 깃발 행을 뺐으면 이 화면에서 더 고칠 것이 없다.
        if (festival.flagId == state.flagId) postSideEffect(BearerProfileSideEffect.FlagDeleted)
    }

    /** 팝업의 확인 · 닫기(iOS `.destination(.presented(.alert(...)))`). */
    fun onAlertDismissed() = intent {
        analyticsUseCase.action(AnalyticsButton.Close, AnalyticsScreen.BearerProfile)
        reduce { state.copy(alert = null) }
    }

    // MARK: - Async

    private suspend fun load() = subIntent {
        val festivalId = state.festivalId
        val flagId = state.flagId
        val needsProfile = state.isLoading
        val isEditMode = state.isEditMode
        val job =
            intent {
                coroutineScope {
                    val festival = async { fetchFestivalOrNull(festivalId) }
                    // 삭제는 마이 편집의 원래 기수만 쓴다. 깃발 상세처럼 내 기수 목록의 isOwner로 정한다.
                    val owned = async { ownedFlag(flagId) }
                    val dateText = if (isEditMode) fetchDateText(festivalId) else null
                    val board =
                        try {
                            bearerUseCase.fetchBoard(flagId = flagId)
                        } catch (cancellation: CancellationException) {
                            throw cancellation
                        } catch (_: Exception) {
                            // 프로필을 이미 받았으면 공동 기수 수만 못 채운 채로 입력을 계속한다.
                            if (needsProfile) {
                                festival.await()
                                reduce { state.copy(loadFailed = true) }
                                return@coroutineScope
                            }
                            null
                        }
                    loaded(board, festival.await(), dateText, owned.await())
                }
            }
        loadJob.getAndSet(job)?.cancel()
    }

    /** 수정 모드의 참여 페스티벌 날짜(iOS `cachedFestivals` → `dateText`). 기기에 저장된 목록에 없거나 읽지 못하면 null이다. */
    private suspend fun fetchDateText(festivalId: String): String? = try {
        catalogUseCase.cachedFestivals().firstOrNull { it.id == festivalId }?.let(BearerRegisterViewModel::dateText)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }

    private suspend fun fetchFestivalOrNull(festivalId: String): BearerFestival? = try {
        bearerUseCase.fetchFestival(festivalId = festivalId)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }

    /** 이 페스티벌의 내 깃발. 읽지 못하면 null이라 원래 기수 동작을 두지 않는다. */
    private suspend fun ownedFlag(flagId: String): BearerOwnedFlag? = try {
        bearerUseCase.fetchBearerFlags(festivalId = null).firstOrNull { it.id == flagId }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }

    private suspend fun uploadPhoto(data: ByteArray) = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                try {
                    bearerUseCase.uploadPhoto(flagId = flagId, imageData = data).collect { event ->
                        when (event) {
                            is BearerPhotoUploadEvent.Progress -> photoProgress(event.fraction)
                            is BearerPhotoUploadEvent.Completed -> photoUploaded(event.photo.thumbnailUrl ?: event.photo.photoUrl)
                        }
                    }
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (error: BearerError) {
                    photoFailed(error)
                } catch (_: Exception) {
                    photoFailed(BearerError.Unavailable())
                }
            }
        uploadJob.getAndSet(job)?.cancel()
    }

    private suspend fun save(change: BearerProfileChange) = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                val profile =
                    try {
                        bearerUseCase.updateProfile(flagId = flagId, change = change)
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: BearerError) {
                        saveFailed(error)
                        return@intent
                    } catch (_: Exception) {
                        saveFailed(BearerError.Unavailable())
                        return@intent
                    }
                if (state.isEditMode) {
                    // 닫힘 효과를 처리하기 전에도 재저장과 새 계획 선택을 막는다.
                    reduce { state.copy(isPlanEdited = false) }
                    postSideEffect(BearerProfileSideEffect.CloseRequested)
                } else {
                    reduce { state.copy(isSaving = false, isPlanEdited = false, savedProfile = profile) }
                }
            }
        saveJob.getAndSet(job)?.cancel()
    }

    private suspend fun invite() = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                val alert =
                    try {
                        BearerProfileAlert.Invite(code = bearerUseCase.inviteCoBearer(flagId = flagId).code)
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: BearerError) {
                        BearerProfileAlert.InviteFailed(message = inviteMessage(error))
                    } catch (_: Exception) {
                        BearerProfileAlert.InviteFailed(message = inviteMessage(BearerError.Unavailable()))
                    }
                reduce { state.copy(isInviting = false, alert = alert) }
            }
        inviteJob.getAndSet(job)?.cancel()
    }

    private suspend fun deleteFlag() = subIntent {
        val flagId = state.flagId
        val job =
            intent {
                val failure =
                    try {
                        bearerUseCase.deleteFlag(flagId)
                        null
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (error: Exception) {
                        error
                    }
                if (failure == null) {
                    uploadJob.getAndSet(null)?.cancel()
                    // 닫힘 효과를 처리하기 전에도 다시 삭제 · 저장하지 못하게 isDeletePending을 둔다.
                    postSideEffect(BearerProfileSideEffect.FlagDeleted)
                } else {
                    reduce { state.copy(isDeletePending = false, alert = BearerProfileAlert.DeleteFailed(deleteMessage(failure))) }
                }
            }
        deleteJob.getAndSet(job)?.cancel()
    }

    // MARK: - Inner

    private suspend fun loaded(
        board: BearerBoard?,
        festival: BearerFestival?,
        dateText: String?,
        owned: BearerOwnedFlag?,
    ) = subIntent {
        reduce {
            var next = state
            if (festival != null) {
                next = next.copy(festivalName = festival.name, festivalDateText = dateText, zones = festival.zones, sets = festival.sets)
            }
            if (board != null) {
                if (next.isLoading) next = next.applying(board.profile)
                next =
                    next.copy(
                        photoUrl = board.profile.thumbnailUrl ?: board.profile.photoUrl,
                        bearerCount = maxOf(1, board.coBearers.size),
                        followerCount = board.followerCount,
                    )
            }
            val festivals = board?.profile?.festivals?.takeIf { it.isNotEmpty() } ?: owned?.profile?.festivals.orEmpty()
            val isOwner = owned?.isOwner == true
            next.copy(
                isLoading = false,
                isOwner = isOwner,
                canDeleteFlag = next.isEditMode && isOwner,
                // 배포 전 서버는 목록을 주지 않는다. 지금 페스티벌 하나로 본다.
                festivals =
                    festivals.ifEmpty {
                        listOf(BearerFlagFestival(next.festivalId, next.flagId, next.festivalName.orEmpty()))
                    },
                followerCount = board?.profile?.groupFollowerCount ?: next.followerCount,
            )
        }
    }

    private suspend fun photoProgress(fraction: Double) = subIntent {
        val upload = state.photoUpload as? BearerPhotoUpload.Uploading ?: return@subIntent
        reduce { state.copy(photoUpload = upload.copy(progress = fraction)) }
    }

    private suspend fun photoUploaded(url: String?) = subIntent {
        val upload = state.photoUpload as? BearerPhotoUpload.Uploading ?: return@subIntent
        reduce { state.copy(uploadedPhotoData = upload.data, photoUrl = url, photoUpload = BearerPhotoUpload.Idle) }
    }

    /** 테스트가 서버 응답 없이 실패를 바로 넣을 때도 쓴다(iOS `.inner(.photoFailed)`). */
    internal fun onPhotoFailed(error: BearerError) = intent { photoFailed(error) }

    private suspend fun photoFailed(error: BearerError) = subIntent {
        if (!state.isUploadingPhoto) return@subIntent
        reduce { state.copy(photoUpload = BearerPhotoUpload.Failed(photoMessage(error))) }
    }

    /** 테스트가 서버 응답 없이 실패를 바로 넣을 때도 쓴다(iOS `.inner(.saveFailed)`). */
    internal fun onSaveFailed(error: BearerError) = intent { saveFailed(error) }

    private suspend fun saveFailed(error: BearerError) = subIntent {
        if (error is BearerError.NameTaken) {
            reduce { state.copy(isSaving = false, nameError = NAME_TAKEN_MESSAGE) }
        } else {
            reduce { state.copy(isSaving = false, saveError = saveMessage(error)) }
        }
    }

    internal companion object {
        private const val ADD_LIMIT = 10
        private const val DATE_LENGTH = 10

        fun festivalMessage(error: Exception): String = when (error) {
            is BearerError.Offline -> "인터넷에 연결되지 않았어요. 연결한 뒤 다시 시도해 주세요"
            is BearerError.NotOwner -> "원래 기수만 참여 페스티벌을 바꿀 수 있어요"
            is BearerError.NameTaken -> "그 페스티벌에 같은 이름의 깃발이 있어요"
            is BearerError.BearerLimit -> "이미 그 페스티벌에서 기수예요"
            is BearerError.FestivalEnded -> "끝난 페스티벌은 추가할 수 없어요"
            is BearerError.NotFound -> "깃발을 올릴 수 없는 페스티벌이에요"
            is BearerError.BearerModeOff -> "기수 모드를 켠 뒤에 추가할 수 있어요"
            is BearerError.LastFestival -> "마지막 페스티벌은 뺄 수 없어요. 깃발 삭제를 써 주세요"
            is BearerError.FlagHidden -> "숨김 처리된 페스티벌은 뺄 수 없어요"
            else -> "참여 페스티벌을 바꾸지 못했어요. 잠시 후 다시 시도해 주세요"
        }

        const val NAME_TAKEN_MESSAGE = "이미 있는 깃발 이름이에요. 다른 이름을 지어 주세요."

        /** 서버처럼 코드포인트 수로 길이를 자른다. 이모지 하나가 글자 여러 개로 세어질 수 있다. iOS `prefix(_:scalars:)`. */
        fun prefix(text: String, limit: Int): String {
            if (text.codePointCount(0, text.length) <= limit) return text
            return text.substring(0, text.offsetByCodePoints(0, limit))
        }

        fun photoMessage(error: BearerError): String = when (error) {
            is BearerError.PhotoTooSmall -> "256×256보다 큰 사진을 골라 주세요"
            is BearerError.PhotoTooLarge -> "사진이 너무 커요. 다른 사진을 골라 주세요"
            is BearerError.UnsupportedPhoto, is BearerError.InvalidRequest -> "이 사진은 올릴 수 없어요. JPEG·PNG·HEIC 사진을 골라 주세요"
            is BearerError.Offline -> "인터넷에 연결되지 않아 사진을 올리지 못했어요"
            else -> "사진을 올리지 못했어요. 다시 골라 주세요"
        }

        fun saveMessage(error: BearerError): String = when (error) {
            is BearerError.Offline -> "인터넷에 연결되지 않았어요. 연결 후 다시 눌러 주세요"
            is BearerError.NotBearer -> "이 깃발의 기수가 아니에요"
            is BearerError.ZoneNotFound -> "고른 존을 찾을 수 없어요. 다른 존을 골라 주세요"
            is BearerError.TermsRequired -> "새 약관에 동의한 뒤에 저장해 주세요"
            is BearerError.NotAuthenticated -> "로그인한 뒤에 저장해 주세요"
            else -> "저장하지 못했어요. 잠시 후 다시 시도해 주세요"
        }

        fun inviteMessage(error: BearerError): String = when (error) {
            is BearerError.NotOwner -> "처음 깃발을 만든 기수만 초대할 수 있어요."
            is BearerError.CoBearerFull -> "공동 기수는 깃발마다 3명까지예요."
            is BearerError.Offline -> "인터넷에 연결되지 않았어요."
            else -> "초대 코드를 만들지 못했어요. 잠시 후 다시 시도해 주세요."
        }

        /** 깃발 상세 삭제 실패 토스트와 같은 문구. */
        fun deleteMessage(error: Exception): String = when (error) {
            is BearerError.NotOwner -> "원래 기수만 깃발을 지울 수 있어요"
            else -> "깃발을 삭제하지 못했어요. 잠시 후 다시 시도해 주세요"
        }
    }
}
