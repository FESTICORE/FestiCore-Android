package io.festicore.ui.sharedui.navigation

/**
 * 한 스택에서 뒤로 가기를 한 번만 처리한다. 전환 중에 들어온 요청은 하나로 모아 맨 위 화면이 도착한 뒤([settle]) 처리한다.
 * 스택이 바뀌면 [FCNavDisplay]가 새 게이트를 만든다. 보낸 뒤로 가기가 스택을 바꾸지 않으면(이동 차단 등) [reopen]으로 다시 받는다.
 * [onDispatched]는 실제로 [onBack]을 부를 때마다 불린다.
 */
internal class NavBackGate(private val onDispatched: () -> Unit = {}) {
    private var settled = false
    private var pending = false
    private var dispatched = false

    fun request(onBack: () -> Unit) {
        if (dispatched) return
        if (settled) {
            dispatched = true
            onBack()
            onDispatched()
        } else {
            pending = true
        }
    }

    /** 보낸 뒤로 가기가 스택을 바꾸지 않았다. 다음 요청을 다시 받는다. */
    fun reopen() {
        dispatched = false
    }

    fun settle(onBack: () -> Unit) {
        settled = true
        if (pending) {
            pending = false
            request(onBack)
        }
    }
}
