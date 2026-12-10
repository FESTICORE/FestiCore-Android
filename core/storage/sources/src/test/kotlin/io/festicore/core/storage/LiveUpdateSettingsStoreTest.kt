package io.festicore.core.storage

import android.app.Application
import io.festicore.core.storage.shared.DataStoreLiveUpdateSettingsStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class LiveUpdateSettingsStoreTest {
    private val stores = TestDataStores("live_update_test")

    @After
    fun tearDown() = runTest { stores.close() }

    @Test
    fun `저장한 값이 없으면 자동 시작은 꺼져 있다`() = runTest {
        assertFalse(DataStoreLiveUpdateSettingsStore(stores.open()).autoStart.first())
    }

    @Test
    fun `다시 켜면 지운 기록을 지우고 끄면 남긴다`() = runTest {
        val store = DataStoreLiveUpdateSettingsStore(stores.open())
        store.saveDismissedKey("f1@2026-12-10")
        store.saveAutoStart(false)
        assertEquals("f1@2026-12-10", store.dismissedKey())

        store.saveAutoStart(true)

        assertTrue(store.autoStart.first())
        assertNull(store.dismissedKey())
    }
}
