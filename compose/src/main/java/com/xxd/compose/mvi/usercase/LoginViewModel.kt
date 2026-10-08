package com.xxd.compose.mvi.usercase

import androidx.lifecycle.viewModelScope
import com.xxd.compose.mvi.BaseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/10/7
 *    desc   : 使用MVICore 中模板的 ViewModel
 */
class LoginViewModel : BaseViewModel<LoginState, LoginIntent, LoginEffect>(
    initialState = LoginState()
) {

    override fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.InputUsername -> {
                setState {
                    copy(
                        username = intent.name,
                        canSubmit = intent.name.isNotBlank()
                    )
                }
            }
            LoginIntent.SubmitLogin -> performLogin()
        }
    }

    private fun performLogin() {
        // 主线程同步防御检查，防止连续穿透
        if (currentState.isLoading || !currentState.canSubmit) return
        // 注意：这个检测要放在协程外面！
        setState { copy(isLoading = true) }

        viewModelScope.launch {
            try {
                // 模拟网络请求
                delay(1200L)

                if (currentState.username == "admin") {
                    // 派发成功副作用
                    sendEffect(LoginEffect.NavigateToHome(token = "auth_token_999"))
                } else {
                    sendEffect(LoginEffect.ShowToast("用户名不存在"))
                }
            } catch (e: Exception) {
                sendEffect(LoginEffect.ShowToast("网络异常，请重试"))
            } finally {
                setState { copy(isLoading = false) }
            }
        }
    }
}