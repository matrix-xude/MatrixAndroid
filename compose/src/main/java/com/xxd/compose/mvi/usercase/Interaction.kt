package com.xxd.compose.mvi.usercase

import com.xxd.compose.mvi.UiEffect
import com.xxd.compose.mvi.UiIntent
import com.xxd.compose.mvi.UiState

/**
 *    author : xxd
 *    date   : 2026/10/7
 *    desc   : 与页面交互数据、事件的定义，全在此处
 */

// 先定义3种页面交互状态：ViewModel -> View
data class LoginState(
    val username: String = "",
    val isLoading: Boolean = false,
    val canSubmit: Boolean = false
) : UiState

// 先定义3种页面交互状态：View -> ViewModel
sealed interface LoginIntent : UiIntent {
    data class InputUsername(val name: String) : LoginIntent
    data object SubmitLogin : LoginIntent
}

// 先定义3种页面交互状态：ViewModel -> View（单次消费事件）
sealed interface LoginEffect : UiEffect {
    data class ShowToast(val message: String) : LoginEffect
    data class NavigateToHome(val token: String) : LoginEffect
}
