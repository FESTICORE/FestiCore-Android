package io.festicore.ui.sharedui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class NavBackGateTest {
    @Test
    fun `전환 중 연속 뒤로 가기는 전환이 끝난 뒤 한 번만 처리한다`() {
        val gate = NavBackGate()
        var count = 0
        repeat(3) { gate.request { count++ } }
        assertEquals(0, count)

        gate.settle { count++ }
        gate.settle { count++ }
        assertEquals(1, count)

        gate.request { count++ }
        assertEquals(1, count)
    }

    @Test
    fun `도착한 스택에서도 연속 요청은 한 번만 처리한다`() {
        val gate = NavBackGate()
        var count = 0
        gate.settle { count++ }
        assertEquals(0, count)

        repeat(3) { gate.request { count++ } }
        assertEquals(1, count)
    }

    @Test
    fun `다시 열면 다음 요청을 한 번 더 처리한다`() {
        var dispatched = 0
        val gate = NavBackGate(onDispatched = { dispatched++ })
        var count = 0
        gate.settle { count++ }
        gate.request { count++ }
        gate.request { count++ }
        assertEquals(1, count)

        gate.reopen()
        gate.request { count++ }
        gate.request { count++ }
        assertEquals(2, count)
        assertEquals(2, dispatched)
    }
}
