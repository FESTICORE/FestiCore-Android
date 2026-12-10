package io.festicore.ui.sharedui.navigation

/**
 * 한 스택에서 뒤로 가기를 한 번만 처리한다. 전환 중에 들어온 요청은 하나로 모아 맨 위 화면이 도착한 뒤([settle]) 처리한다.
 * 스택이 바뀌면 [FCNavDisplay]가 새 게이트를 만든다.
 */
internal class NavBackGate {
    private var settled = false
    private var pending = false
    private var dispatched = false

    fun request(onBack: () -> Unit) {
        if (dispatched) return
        if (settled) {
            dispatched = true
            onBack()
        } else {
            pending = true
        }
    }

    fun settle(onBack: () -> Unit) {
        settled = true
        if (pending) {
            pending = false
            request(onBack)
        }
    }
}
