package com.xxd.compose.mvi.usercase

/**
 *    author : xxd
 *    date   : 2026/10/7
 *    desc   : View界面如何使用
 */

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xxd.compose.mvi.CollectEffect

@Composable
fun LoginScreen(
    onNavigateHome: (String) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // 1. 监听单次副作用
    CollectEffect(viewModel.effectFlow) { effect ->
        when (effect) {
            is LoginEffect.ShowToast -> {
                snackbarHostState.showSnackbar(effect.message)
            }
            is LoginEffect.NavigateToHome -> {
                onNavigateHome(effect.token)
            }
        }
    }

    // 2. 界面渲染
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LoginContent(
            modifier = Modifier.padding(padding),
            state = state,
            // 3. View -> ViewModel 派发事件：无需 launch 协程，同步纯函数调用
            // 直接传递函数引用，无需任何转发样板代码
            onIntent = viewModel::sendIntent,
        )
    }
}


/** 子组件：只关心接收数据和抛出对应的 Intent, 消除多点击事件
 作用1: 消除参数爆炸：当一个复杂卡片或表单有 5~10 个点击事件时，不需要在 Composable 参数里写一长串
    onAvatarClick: () -> Unit, onLikeClick: () -> Unit, onShareClick: () -> Unit...，只有一个 onIntent: (UiIntent) -> Unit。
 作用2: 状态提升（State Hoisting）更纯粹：子 View 只需要感知“我发生了什么事（发出具体 Intent）”，至于这事怎么处理全部交由上层，方便 Preview 模拟和单元测试注入。
 */
@Composable
private fun LoginContent(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit, // 统一派发函数
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            value = state.username,
            onValueChange = { onIntent(LoginIntent.InputUsername(it)) },
            label = { Text("用户名") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onIntent(LoginIntent.SubmitLogin) },
            enabled = state.canSubmit && !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("立即登录")
            }
        }
    }
}


@Preview
@Composable
fun LoginContentPreview() {
    val recordedIntents = mutableListOf<LoginIntent>()

    // 点击事件状态提升后，测试非常容易
    LoginContent(
        state = LoginState(username = "test", canSubmit = true),
        onIntent = { recordedIntents.add(it) } // 极其容易断言和验证
    )
}