package io.festicore.domain.appupdate.sources

import com.google.android.play.core.install.model.UpdateAvailability
import io.festicore.domain.appupdate.appupdate.AppUpdateRepository
import io.festicore.domain.appupdate.entity.AppUpdateInfo
import io.festicore.domain.appupdate.sources.appupdate.AppUpdateUseCaseImpl
import io.festicore.domain.appupdate.sources.repository.appUpdateInfo
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppUpdateDomainTest {
    @Test
    fun `Play에 새 버전이 있을 때만 스토어 주소로 안내한다`() {
        assertEquals(
            AppUpdateInfo(displayVersion = null, storeUrl = "https://play.google.com/store/apps/details?id=io.festicore.co"),
            appUpdateInfo(UpdateAvailability.UPDATE_AVAILABLE, "io.festicore.co"),
        )
        assertNull(appUpdateInfo(UpdateAvailability.UPDATE_NOT_AVAILABLE, "io.festicore.co"))
        assertNull(appUpdateInfo(UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS, "io.festicore.co"))
        assertNull(appUpdateInfo(UpdateAvailability.UNKNOWN, "io.festicore.co"))
    }

    @Test
    fun `확인에 실패하면 앱 사용을 막지 않도록 안내하지 않는다`() = runTest {
        val failing = object : AppUpdateRepository {
            override suspend fun latestUpdate(): AppUpdateInfo? = error("Play 서비스 없음")
        }
        assertNull(AppUpdateUseCaseImpl(failing).checkForUpdate())
    }
}
