package io.festicore.feature.bearer.profile

import io.festicore.domain.bearer.entity.BearerBoard
import io.festicore.domain.bearer.entity.BearerCoBearer
import io.festicore.domain.bearer.entity.BearerError
import io.festicore.domain.bearer.entity.BearerFestival
import io.festicore.domain.bearer.entity.BearerFlagFestival
import io.festicore.domain.bearer.entity.BearerFlagLifecycle
import io.festicore.domain.bearer.entity.BearerFlagPhoto
import io.festicore.domain.bearer.entity.BearerFlagProfile
import io.festicore.domain.bearer.entity.BearerFlagStatus
import io.festicore.domain.bearer.entity.BearerFlagTag
import io.festicore.domain.bearer.entity.BearerInvite
import io.festicore.domain.bearer.entity.BearerOwnedFlag
import io.festicore.domain.bearer.entity.BearerPhotoUploadEvent
import io.festicore.domain.bearer.entity.BearerProfileChange
import io.festicore.domain.bearer.entity.BearerZone
import io.festicore.domain.festival.entity.FestivalCatalogItem
import io.festicore.feature.bearer.claim.FakeBearerUseCase
import io.festicore.feature.bearer.claim.SampleProfile
import io.festicore.feature.bearer.register.FakeCatalogUseCase
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.orbitmvi.orbit.test.test

/** iOS `BearerProfileFeatureTests` 13건(함수 이름을 iOS와 같게 둔다) + Android 추가 `photoLoadFailed` · `sampleSize`. */
class BearerProfileViewModelTest {
    private fun newState(): BearerProfileState =
        BearerProfileState.initial(festivalId = "fst_1", flagId = "flg_1", profile = SampleProfile, isNewBearer = true)

    private fun viewModel(
        useCase: FakeBearerUseCase = FakeBearerUseCase(),
        profile: BearerFlagProfile? = SampleProfile,
        isNewBearer: Boolean = true,
        isEditMode: Boolean = false,
        catalog: FakeCatalogUseCase = FakeCatalogUseCase(),
    ) = BearerProfileViewModel(
        festivalId = "fst_1",
        flagId = "flg_1",
        profile = profile,
        isNewBearer = isNewBearer,
        bearerUseCase = useCase,
        catalogUseCase = catalog,
        isEditMode = isEditMode,
    )

    @Test
    fun `페스티벌 추가 저장 중에는 시트를 닫지 않는다`() = runTest {
        val saving = newState().copy(addSheet = BearerAddFestivalSheet(selectedIds = listOf("fst_2"), isSaving = true))
        viewModel().test(this, initialState = saving) { containerHost.onAddSheetDismissed() }
    }

    @Test
    fun `편집 저장은 완료 화면 없이 닫고 닫힘 전 재요청을 막는다`() = runTest {
        val saved = SampleProfile.copy(name = "호락호락")
        val response = CompletableDeferred<BearerFlagProfile>()
        var saves = 0
        var invites = 0
        val fake = FakeBearerUseCase(
            onUpdateProfile = { _, _ ->
                saves++
                response.await()
            },
            onInviteCoBearer = {
                invites++
                error("저장 중 초대 금지")
            },
        )
        val initial = BearerProfileState.initial("fst_1", "flg_1", saved, isEditMode = true).copy(isPlanEdited = true)
        viewModel(fake).test(this, initialState = initial) {
            containerHost.onSaveTapped()
            expectState { copy(isSaving = true) }
            containerHost.onPlanTapped()
            containerHost.onInviteTapped()
            containerHost.onSaveTapped()
            testScheduler.runCurrent()
            assertEquals(1, saves)
            assertEquals(0, invites)
            response.complete(saved)
            expectState { copy(isPlanEdited = false) }
            expectSideEffect(BearerProfileSideEffect.CloseRequested)
            containerHost.onSaveTapped()
            containerHost.onPlanTapped()
            containerHost.onInviteTapped()
            testScheduler.runCurrent()
            assertEquals(1, saves)
            assertEquals(0, invites)
            assertNull(containerHost.container.stateFlow.value.savedProfile)
            assertTrue(containerHost.container.stateFlow.value.isSaving)
        }
    }

    @Test
    fun `모든 모드에서 저장 중 계획과 초대를 막고 실패하면 다시 허용한다`() = runTest {
        for (editMode in listOf(false, true)) {
            val response = CompletableDeferred<BearerFlagProfile>()
            val saved = SampleProfile.copy(name = "호락호락")
            var invites = 0
            val fake = FakeBearerUseCase(
                onUpdateProfile = { _, _ -> response.await() },
                onInviteCoBearer = {
                    invites++
                    BearerInvite("ABCDEF", Instant.EPOCH)
                },
            )
            val initial = BearerProfileState.initial("fst_1", "flg_1", saved, isEditMode = editMode)
            viewModel(fake).test(this, initialState = initial) {
                containerHost.onSaveTapped()
                expectState { copy(isSaving = true) }
                containerHost.onPlanTapped()
                containerHost.onInviteTapped()
                testScheduler.runCurrent()
                assertEquals(0, invites)
                response.completeExceptionally(BearerError.NameTaken())
                expectState { copy(isSaving = false, nameError = BearerProfileViewModel.NAME_TAKEN_MESSAGE) }
                containerHost.onPlanTapped()
                expectSideEffect(BearerProfileSideEffect.PlanRequested("fst_1"))
                containerHost.onInviteTapped()
                expectState { copy(isInviting = true) }
                expectState { copy(isInviting = false, alert = BearerProfileAlert.Invite("ABCDEF")) }
                assertEquals(1, invites)
            }
        }
    }

    @Test
    fun `편집 이름 충돌 후 수정하여 재저장하면 한 번 닫는다`() = runTest {
        var calls = 0
        val saved = SampleProfile.copy(name = "호락호락")
        val fake = FakeBearerUseCase(onUpdateProfile = { _, _ ->
            calls++
            if (calls == 1) throw BearerError.NameTaken()
            saved
        })
        val initial = BearerProfileState.initial("fst_1", "flg_1", saved, isEditMode = true)
        viewModel(fake).test(this, initialState = initial) {
            containerHost.onSaveTapped()
            expectState { copy(isSaving = true) }
            expectState { copy(isSaving = false, nameError = BearerProfileViewModel.NAME_TAKEN_MESSAGE) }
            containerHost.onNameChanged("다른 이름")
            expectState { copy(name = "다른 이름", nameError = null) }
            containerHost.onSaveTapped()
            expectState { copy(isSaving = true) }
            expectSideEffect(BearerProfileSideEffect.CloseRequested)
            assertEquals(2, calls)
        }
    }

    // 코드 등록 직후에는 서버 임시 이름과 기본 태그를 비워 둔다
    @Test
    fun placeholderCleared() {
        val state = newState()
        assertTrue(state.name.isEmpty())
        assertTrue(state.tags.isEmpty())
        assertFalse(state.isLoading)
        assertFalse(state.canSave)
    }

    // 오늘 계획은 프로필의 고른 공연을 들고 누르면 부모에게 내 일정을 요청한다
    @Test
    fun planOpensMySchedule() = runTest {
        val profile = BearerFlagProfile(id = "flg_1", name = "호락호락", plan = listOf("set_1", "set_2"))
        viewModel(profile = profile, isNewBearer = false).test(this) {
            assertEquals(listOf("set_1", "set_2"), containerHost.container.stateFlow.value.plan)
            containerHost.onPlanTapped()
            expectSideEffect(BearerProfileSideEffect.PlanRequested(festivalId = "fst_1"))
        }
    }

    // 공동 기수는 나를 빼고 세어 3명까지 보인다
    @Test
    fun coBearerText() {
        val state = newState()
        assertEquals("0 / 3명", state.coBearerText)
        assertEquals("3 / 3명", state.copy(bearerCount = 4).coBearerText)
    }

    // 팩의 존·축제 이름과 기수 수를 채운다
    @Test
    fun loads() = runTest {
        val festival = BearerFestival(id = "fst_1", name = "원더리벳 2026", zones = listOf(BearerZone(id = "zone_a", name = "리벳 스테이지 앞 왼쪽")))
        val board =
            BearerBoard(
                profile = SampleProfile,
                status =
                    BearerFlagStatus(
                        flagId = "flg_1",
                        lifecycle = BearerFlagLifecycle.Scheduled,
                        zoneId = null,
                        activity = null,
                        updatedAt = Instant.EPOCH,
                    ),
                followerCount = 0,
                coBearers = listOf(BearerCoBearer(userId = "usr_1", nickname = "로이"), BearerCoBearer(userId = "usr_2", nickname = "민지")),
            )
        val useCase = FakeBearerUseCase(onFetchFestival = { festival }, onFetchBoard = { board })
        viewModel(useCase).test(this) {
            containerHost.onAppear()
            expectState {
                copy(
                    festivalName = "원더리벳 2026",
                    zones = festival.zones,
                    bearerCount = 2,
                    // 서버가 묶음을 주지 않으면 지금 페스티벌 하나로 본다.
                    festivals = listOf(BearerFlagFestival("fst_1", "flg_1", "원더리벳 2026")),
                )
            }
        }
    }

    // 수정 모드의 참여 페스티벌 칸은 이름 뒤에 날짜를 붙이고 "-"를 "–"로 바꾼다(iOS `festivalDisplayTitle`)
    @Test
    fun editModeShowsFestivalDateInDisplayTitle() = runTest {
        val festival = BearerFestival(id = "fst_1", name = "원더리벳 2026", zones = emptyList())
        val catalog =
            FakeCatalogUseCase(
                cached = {
                    listOf(
                        FestivalCatalogItem(
                            id = "fst_1",
                            name = "원더리벳 2026",
                            firstDate = "2026-11-20",
                            lastDate = "2026-11-22",
                            packVersion = 1,
                        ),
                    )
                },
            )
        viewModel(
            FakeBearerUseCase(onFetchFestival = {
                festival
            }, onFetchBoard = { throw BearerError.Unavailable() }),
            isEditMode = true,
            catalog = catalog,
        )
            .test(this, initialState = newState().copy(isEditMode = true, isLoading = false)) {
                containerHost.onAppear()
                expectState {
                    copy(
                        festivalName = "원더리벳 2026",
                        festivalDateText = "11/20–22",
                        festivals = listOf(BearerFlagFestival("fst_1", "flg_1", "원더리벳 2026")),
                    )
                }
                assertEquals("원더리벳 2026 · 11/20–22", containerHost.container.stateFlow.value.festivalDisplayTitle)
            }
    }

    // 수정 모드가 아니면 날짜 없이 이름만 보인다
    @Test
    fun displayTitleOmitsDateOutsideEditMode() {
        val state = newState().copy(festivalName = "원더리벳 2026", festivalDateText = "11/20–22")
        assertEquals("원더리벳 2026", state.festivalDisplayTitle)
        assertEquals("참여 페스티벌", newState().festivalDisplayTitle)
    }

    // 소개는 서버처럼 코드포인트 60개까지 받는다
    @Test
    fun bioCountsScalars() = runTest {
        val flag = "🏳️‍🌈"
        val text = flag.repeat(20)
        viewModel().test(this) {
            containerHost.onBioChanged(text)
            expectState { copy(bio = BearerProfileViewModel.prefix(text, 60)) }
            val bio = containerHost.container.stateFlow.value.bio
            assertEquals(60, bio.codePointCount(0, bio.length))
            assertTrue(bio.length < text.length)
            assertEquals(15, bio.split(flag).size - 1)
        }
    }

    // 태그는 3개까지 고르고 다시 누르면 뺀다
    @Test
    fun tags() = runTest {
        viewModel().test(this) {
            containerHost.onTagTapped(BearerFlagTag.Slam)
            expectState { copy(tags = listOf(BearerFlagTag.Slam)) }
            containerHost.onTagTapped(BearerFlagTag.Sing)
            expectState { copy(tags = listOf(BearerFlagTag.Slam, BearerFlagTag.Sing)) }
            containerHost.onTagTapped(BearerFlagTag.Newbie)
            expectState { copy(tags = listOf(BearerFlagTag.Slam, BearerFlagTag.Sing, BearerFlagTag.Newbie)) }
            containerHost.onTagTapped(BearerFlagTag.Calm)
            containerHost.onTagTapped(BearerFlagTag.Sing)
            expectState { copy(tags = listOf(BearerFlagTag.Slam, BearerFlagTag.Newbie)) }
        }
    }

    // 저장하면 완료 화면으로 바뀌고 이름 중복이면 이름 칸에 오류를 보인다
    @Test
    fun save() = runTest {
        val saved = BearerFlagProfile(id = "flg_1", name = "호락호락", tags = listOf(BearerFlagTag.Slam))
        val state = newState().copy(name = " 호락호락 ", tags = listOf(BearerFlagTag.Slam), homeZoneId = "zone_a")
        val useCase =
            FakeBearerUseCase(onUpdateProfile = { flagId, change ->
                assertEquals("flg_1", flagId)
                assertEquals(
                    BearerProfileChange(
                        name = "호락호락",
                        bio = "",
                        tags = listOf(BearerFlagTag.Slam),
                        planVisible = true,
                        homeZoneId = "zone_a",
                    ),
                    change,
                )
                saved
            })
        viewModel(useCase).test(this, initialState = state) {
            containerHost.onSaveTapped()
            expectState { copy(isSaving = true) }
            expectState { copy(isSaving = false, savedProfile = saved) }
            containerHost.onDoneTapped()
            expectSideEffect(BearerProfileSideEffect.Finished(flagId = "flg_1"))
        }
    }

    // 오늘 계획을 다시 고르면 저장할 때 plan을 함께 보내고, 고르지 않았으면 보내지 않는다
    @Test
    fun savesEditedPlan() = runTest {
        val saved = BearerFlagProfile(id = "flg_1", name = "호락호락", tags = listOf(BearerFlagTag.Slam))
        val state = newState().copy(name = "호락호락", tags = listOf(BearerFlagTag.Slam))
        assertNull(state.change.plan)
        val useCase =
            FakeBearerUseCase(onUpdateProfile = { _, change ->
                assertEquals(listOf("set_2", "set_1"), change.plan)
                saved
            })
        viewModel(useCase).test(this, initialState = state) {
            containerHost.onPlanChanged(listOf("set_2", "set_1"))
            expectState { copy(plan = listOf("set_2", "set_1"), isPlanEdited = true) }
            containerHost.onSaveTapped()
            expectState { copy(isSaving = true) }
            expectState { copy(isSaving = false, isPlanEdited = false, savedProfile = saved) }
        }
    }

    // 이름이 겹치면 이름 칸에 오류를 보이고 고치면 지운다
    @Test
    fun nameTaken() = runTest {
        val state = newState().copy(name = "호락호락", tags = listOf(BearerFlagTag.Slam))
        viewModel().test(this, initialState = state) {
            containerHost.onSaveFailed(BearerError.NameTaken())
            expectState { copy(nameError = "이미 있는 깃발 이름이에요. 다른 이름을 지어 주세요.") }
            assertFalse(containerHost.container.stateFlow.value.canSave)
            containerHost.onNameChanged("호락호락2")
            expectState { copy(name = "호락호락2", nameError = null) }
        }
    }

    // 사진은 고르는 즉시 올리며 진행률을 보이고 끝나면 채운다
    @Test
    fun uploadsPhoto() = runTest {
        val data = byteArrayOf(1, 2, 3)
        val photo = BearerFlagPhoto(photoUrl = "https://festicore.test/p", thumbnailUrl = "https://festicore.test/t")
        val useCase =
            FakeBearerUseCase(onUploadPhoto = { _, imageData ->
                assertTrue(imageData.contentEquals(data))
                flowOf(BearerPhotoUploadEvent.Progress(0.64), BearerPhotoUploadEvent.Completed(photo))
            })
        viewModel(useCase).test(this) {
            containerHost.onPhotoPicked(data)
            expectState { copy(photoUpload = BearerPhotoUpload.Uploading(data = data, progress = 0.0)) }
            assertFalse(containerHost.container.stateFlow.value.canSave)
            expectState { copy(photoUpload = BearerPhotoUpload.Uploading(data = data, progress = 0.64)) }
            expectState { copy(photoUpload = BearerPhotoUpload.Idle, uploadedPhotoData = data, photoUrl = photo.thumbnailUrl) }
        }
    }

    // 업로드를 취소하면 전송을 멈추고 이전 사진을 둔다
    @Test
    fun cancelsUpload() = runTest {
        val data = byteArrayOf(1)
        var cancelled = false
        val useCase =
            FakeBearerUseCase(onUploadPhoto = { _, _ ->
                flow {
                    try {
                        awaitCancellation()
                    } finally {
                        cancelled = true
                    }
                }
            })
        viewModel(useCase).test(this) {
            containerHost.onPhotoPicked(data)
            expectState { copy(photoUpload = BearerPhotoUpload.Uploading(data = data, progress = 0.0)) }
            containerHost.onPhotoCancelTapped()
            expectState { copy(photoUpload = BearerPhotoUpload.Idle) }
        }
        assertTrue(cancelled)
    }

    // 작은 사진은 이유를 보인다
    @Test
    fun photoTooSmall() = runTest {
        val state = newState().copy(photoUpload = BearerPhotoUpload.Uploading(data = byteArrayOf(1), progress = 0.0))
        viewModel().test(this, initialState = state) {
            containerHost.onPhotoFailed(BearerError.PhotoTooSmall())
            expectState { copy(photoUpload = BearerPhotoUpload.Failed("256×256보다 큰 사진을 골라 주세요")) }
        }
    }

    // 공동 기수 초대 코드를 팝업으로 보인다
    @Test
    fun invites() = runTest {
        val invite = BearerInvite(code = "ABC234", expiresAt = Instant.EPOCH)
        viewModel(FakeBearerUseCase(onInviteCoBearer = { invite })).test(this) {
            containerHost.onInviteTapped()
            expectState { copy(isInviting = true) }
            expectState { copy(isInviting = false, alert = BearerProfileAlert.Invite(code = "ABC234")) }
            containerHost.onAlertDismissed()
            expectState { copy(alert = null) }
        }
    }

    // Android 추가: 고른 사진을 기기에서 읽지 못하면 다시 고르라는 문구를 보이고, 저장 중이면 무시한다
    @Test
    fun photoLoadFailed() = runTest {
        viewModel().test(this) {
            containerHost.onPhotoLoadFailed()
            expectState { copy(photoUpload = BearerPhotoUpload.Failed("사진을 올리지 못했어요. 다시 골라 주세요")) }
        }
        viewModel().test(this, initialState = newState().copy(isSaving = true)) {
            containerHost.onPhotoLoadFailed()
        }
    }

    // Android 추가: 미리보기는 짧은 변이 표시 크기 아래로 내려가지 않게 2의 거듭제곱으로 줄여 디코딩한다
    @Test
    fun sampleSize() {
        assertEquals(1, sampleSize(width = 200, height = 300, sidePx = 264))
        assertEquals(8, sampleSize(width = 4032, height = 3024, sidePx = 264))
        assertEquals(2, sampleSize(width = 600, height = 8000, sidePx = 264))
    }

    private fun ownedFlag(isOwner: Boolean) = BearerOwnedFlag(
        festivalId = "fst_1",
        isOwner = isOwner,
        joinedAt = null,
        profile = SampleProfile,
        lifecycle = null,
        isHidden = false,
    )

    private fun loadingUseCase(isOwner: Boolean, onDeleteFlag: (suspend (String) -> Unit)? = null) = FakeBearerUseCase(
        onFetchFestival = { throw BearerError.Unavailable() },
        onFetchBoard = { throw BearerError.Unavailable() },
        onFetchBearerFlags = { listOf(ownedFlag(isOwner)) },
        onDeleteFlag = onDeleteFlag,
    )

    private val editState get() = newState().copy(isEditMode = true, isNewBearer = false)

    // 마이 편집의 원래 기수에게만 '깃발 삭제하기'를 보인다(깃발 상세와 같다)
    @Test
    fun deleteShownOnlyToOwnerInEditMode() = runTest {
        viewModel(loadingUseCase(isOwner = true), isEditMode = true).test(this, initialState = editState) {
            containerHost.onAppear()
            expectState {
                copy(canDeleteFlag = true, isOwner = true, festivals = listOf(BearerFlagFestival("fst_1", "flg_1", "")))
            }
        }
        viewModel(loadingUseCase(isOwner = false), isEditMode = true).test(this, initialState = editState) {
            containerHost.onAppear()
            testScheduler.runCurrent()
            assertFalse(containerHost.container.stateFlow.value.canDeleteFlag)
            cancelAndIgnoreRemainingItems()
        }
        viewModel(loadingUseCase(isOwner = true)).test(this, initialState = newState()) {
            containerHost.onAppear()
            testScheduler.runCurrent()
            assertFalse(containerHost.container.stateFlow.value.canDeleteFlag)
            cancelAndIgnoreRemainingItems()
        }
    }

    // 확인 팝업에서 삭제를 누르면 삭제를 부르고 화면을 닫는다
    @Test
    fun deleteConfirmedDeletesAndCloses() = runTest {
        val deleted = mutableListOf<String>()
        val initial = editState.copy(canDeleteFlag = true)
        viewModel(loadingUseCase(isOwner = true) { deleted += it }, isEditMode = true).test(this, initialState = initial) {
            containerHost.onDeleteFlagTapped()
            expectState { copy(alert = BearerProfileAlert.ConfirmDeleteFlag) }
            containerHost.onDeleteFlagConfirmed()
            expectState { copy(alert = null, isDeletePending = true) }
            expectSideEffect(BearerProfileSideEffect.FlagDeleted)
            assertEquals(listOf("flg_1"), deleted)
        }
    }

    // 원래 기수가 아니면 확인 팝업을 열지 않는다
    @Test
    fun deleteIgnoredForNonOwner() = runTest {
        viewModel(isEditMode = true).test(this, initialState = editState) {
            containerHost.onDeleteFlagTapped()
            testScheduler.runCurrent()
            assertNull(containerHost.container.stateFlow.value.alert)
        }
    }

    // 삭제에 실패하면 깃발 상세와 같은 문구로 알린다
    @Test
    fun deleteFailureShowsNotice() = runTest {
        val initial = editState.copy(canDeleteFlag = true, alert = BearerProfileAlert.ConfirmDeleteFlag)
        viewModel(
            loadingUseCase(isOwner = true) {
                throw BearerError.Unavailable()
            },
            isEditMode = true,
        ).test(this, initialState = initial) {
            containerHost.onDeleteFlagConfirmed()
            expectState { copy(alert = null, isDeletePending = true) }
            expectState { copy(isDeletePending = false, alert = BearerProfileAlert.DeleteFailed("깃발을 삭제하지 못했어요. 잠시 후 다시 시도해 주세요")) }
        }
        viewModel(loadingUseCase(isOwner = true) { throw BearerError.NotOwner() }, isEditMode = true).test(this, initialState = initial) {
            containerHost.onDeleteFlagConfirmed()
            expectState { copy(alert = null, isDeletePending = true) }
            expectState { copy(isDeletePending = false, alert = BearerProfileAlert.DeleteFailed("원래 기수만 깃발을 지울 수 있어요")) }
        }
    }

    // 참여 페스티벌이 둘 이상이면 공동 기수는 이름 · 소개 · 태그를 고치지 못하고 요청에도 넣지 않는다
    @Test
    fun coBearerCannotEditIdentityOfMultiFestivalFlag() {
        val two = listOf(BearerFlagFestival("fst_1", "flg_1", "원더리벳"), BearerFlagFestival("fst_2", "flg_2", "펜타포트"))
        val state = newState().copy(festivals = two, isOwner = false)

        assertFalse(state.canEditIdentity)
        assertFalse(state.change.includesIdentity)
        assertTrue(state.canSave)
        assertTrue(state.copy(isOwner = true).canEditIdentity)
        assertTrue(state.copy(festivals = two.take(1)).canEditIdentity)
    }

    // 원래 기수만, 둘 이상일 때만 페스티벌을 뺀다
    @Test
    fun ownerRemovesFestivalOnlyWhenTwoOrMore() = runTest {
        val two = listOf(BearerFlagFestival("fst_1", "flg_1", "원더리벳"), BearerFlagFestival("fst_2", "flg_2", "펜타포트"))
        val removed = mutableListOf<String>()
        val useCase = FakeBearerUseCase(onRemoveFestival = { _, festivalId -> removed += festivalId })
        val initial = editState.copy(festivals = two, isOwner = true)
        viewModel(useCase, isEditMode = true).test(this, initialState = initial) {
            containerHost.onFestivalChipTapped("fst_2")
            expectState { copy(alert = BearerProfileAlert.ConfirmRemoveFestival(two[1])) }
            containerHost.onRemoveFestivalConfirmed()
            expectState { copy(alert = null, isRemovingFestival = true) }
            expectState { copy(isRemovingFestival = false, festivals = two.take(1)) }
            containerHost.onFestivalChipTapped("fst_1")
            testScheduler.runCurrent()
        }
        assertEquals(listOf("fst_2"), removed)
    }
}
