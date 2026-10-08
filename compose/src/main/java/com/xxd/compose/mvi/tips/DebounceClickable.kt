package com.xxd.compose.mvi.tips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role

/**
 *    author : xxd
 *    date   : 2026/10/7
 *    desc   : 
 */

/**
 * 最简练、无 Bug 的防抖实现：
 * 1. 移除全部业务架构依赖（去除了 <I : UiIntent>），纯粹通用
 * 2. 完美支持所有原生 clickable 特性（水波纹、键盘回车、屏幕阅读器）
 */
@Composable
fun Modifier.debounceClickable(
    debounceInterval: Long = 500L,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit
): Modifier {
    // 内存地址稳定的时间戳容器，避免 Long 包装类拆箱/装箱
    val lastClickTime = remember { longArrayOf(0L) }

    return this.clickable(
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple() // 自动使用 Material Design 水波纹
    ) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime[0] >= debounceInterval) {
            lastClickTime[0] = currentTime
            onClick()
        }
    }
}